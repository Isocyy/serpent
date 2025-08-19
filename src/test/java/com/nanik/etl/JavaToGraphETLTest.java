package com.nanik.etl;

import com.nanik.etl.loading.Neo4jLoader;
import org.junit.jupiter.api.*;
import org.neo4j.driver.Driver;
import org.neo4j.driver.GraphDatabase;
import org.neo4j.driver.Result;
import org.neo4j.driver.Session;
import org.testcontainers.containers.Neo4jContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for the Java-to-Graph ETL pipeline
 */
@Testcontainers
public class JavaToGraphETLTest {
    
    @Container
    static Neo4jContainer<?> neo4jContainer = new Neo4jContainer<>("neo4j:5.15")
            .withAdminPassword("testpassword")
            .withReuse(true);
    
    private Driver driver;
    private String neo4jUri;
    private String neo4jPassword;
    
    @BeforeEach
    void setUp() {
        neo4jUri = neo4jContainer.getBoltUrl();
        neo4jPassword = "testpassword";
        driver = GraphDatabase.driver(neo4jUri, org.neo4j.driver.AuthTokens.basic("neo4j", neo4jPassword));
        
        // Clear database before each test
        try (Session session = driver.session()) {
            session.run("MATCH (n) DETACH DELETE n");
        }
    }
    
    @AfterEach
    void tearDown() {
        if (driver != null) {
            driver.close();
        }
    }
    
    @Test
    @DisplayName("Test 1: Ingest minimal JAR with 1 class, fields, and method")
    void testMinimalJarIngestion() throws Exception {
        // Create a simple test JAR from our Main class
        String testJarPath = createTestJar();
        
        // Run ETL pipeline
        String[] args = {
            "--artifact", testJarPath,
            "--gav", "com.nanik:test:1.0",
            "--neo4j-uri", neo4jUri,
            "--neo4j-username", "neo4j",
            "--neo4j-password", neo4jPassword,
            "--clear"
        };
        
        JavaToGraphETL.main(args);
        
        // Verify results
        try (Session session = driver.session()) {
            // Check artifact node
            Result artifactResult = session.run("MATCH (a:Artifact) RETURN count(a) as count");
            assertEquals(1, artifactResult.single().get("count").asInt());
            
            // Check class node
            Result classResult = session.run("MATCH (c:Class) RETURN count(c) as count");
            assertTrue(classResult.single().get("count").asInt() >= 1);
            
            // Check method nodes
            Result methodResult = session.run("MATCH (m:Method) RETURN count(m) as count");
            assertTrue(methodResult.single().get("count").asInt() >= 1);
            
            // Check CONTAINS relationship
            Result containsResult = session.run("MATCH ()-[r:CONTAINS]->() RETURN count(r) as count");
            assertTrue(containsResult.single().get("count").asInt() >= 1);
            
            // Check DECLARES relationship
            Result declaresResult = session.run("MATCH ()-[r:DECLARES]->() RETURN count(r) as count");
            assertTrue(declaresResult.single().get("count").asInt() >= 1);
        }
    }
    
    @Test
    @DisplayName("Test 2: Verify node properties are correctly set")
    void testNodeProperties() throws Exception {
        String testJarPath = createTestJar();
        
        String[] args = {
            "--artifact", testJarPath,
            "--gav", "com.nanik:test:1.0",
            "--neo4j-uri", neo4jUri,
            "--neo4j-username", "neo4j",
            "--neo4j-password", neo4jPassword,
            "--clear"
        };
        
        JavaToGraphETL.main(args);
        
        try (Session session = driver.session()) {
            // Check artifact properties
            Result artifactResult = session.run(
                "MATCH (a:Artifact) RETURN a.gav as gav, a.version as version"
            );
            var artifactRecord = artifactResult.single();
            assertEquals("com.nanik:test", artifactRecord.get("gav").asString());
            assertEquals("1.0", artifactRecord.get("version").asString());
            
            // Check class properties
            Result classResult = session.run(
                "MATCH (c:Class {fqn: 'com.nanik.Main'}) RETURN c.fqn as fqn, c.type as type, c.package as package"
            );
            if (classResult.hasNext()) {
                var classRecord = classResult.single();
                assertEquals("com.nanik.Main", classRecord.get("fqn").asString());
                assertEquals("class", classRecord.get("type").asString());
                assertEquals("com.nanik", classRecord.get("package").asString());
            }
        }
    }
    
    @Test
    @DisplayName("Test 3: Verify database statistics")
    void testDatabaseStatistics() throws Exception {
        String testJarPath = createTestJar();
        
        try (Neo4jLoader loader = new Neo4jLoader(neo4jUri, "neo4j", neo4jPassword)) {
            loader.initializeDatabase();
            loader.clearDatabase();
            
            // Initial stats should be zero
            Neo4jLoader.DatabaseStats initialStats = loader.getStats();
            assertEquals(0, initialStats.getNodeCount());
            assertEquals(0, initialStats.getEdgeCount());
        }
        
        // Run ETL
        String[] args = {
            "--artifact", testJarPath,
            "--gav", "com.nanik:test:1.0",
            "--neo4j-uri", neo4jUri,
            "--neo4j-username", "neo4j",
            "--neo4j-password", neo4jPassword
        };
        
        JavaToGraphETL.main(args);
        
        // Check final stats
        try (Neo4jLoader loader = new Neo4jLoader(neo4jUri, "neo4j", neo4jPassword)) {
            Neo4jLoader.DatabaseStats finalStats = loader.getStats();
            assertTrue(finalStats.getNodeCount() > 0);
            assertTrue(finalStats.getEdgeCount() > 0);
        }
    }
    
    @Test
    @DisplayName("Test 4: Verify constraints are created")
    void testConstraintsCreation() throws Exception {
        try (Neo4jLoader loader = new Neo4jLoader(neo4jUri, "neo4j", neo4jPassword)) {
            loader.initializeDatabase();
            
            // Verify constraints exist by trying to create duplicate nodes
            try (Session session = driver.session()) {
                // This should work
                session.run("CREATE (a:Artifact {gav: 'test:test', version: '1.0'})");
                
                // This should fail due to constraint
                assertThrows(Exception.class, () -> {
                    session.run("CREATE (a:Artifact {gav: 'test:test', version: '1.0'})");
                });
            }
        }
    }
    
    private String createTestJar() throws IOException {
        // For this test, we'll use the compiled classes from our project
        // In a real scenario, you might want to create a dedicated test JAR
        Path classesDir = Paths.get("build/classes/java/main");
        
        if (!Files.exists(classesDir)) {
            // If classes don't exist, compile them first
            throw new RuntimeException("Classes not found. Please run 'gradle compileJava' first.");
        }
        
        return classesDir.toString();
    }
}
