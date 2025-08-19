package com.nanik.etl.model;

import com.nanik.etl.model.nodes.ArtifactNode;
import com.nanik.etl.model.nodes.ClassNode;
import com.nanik.etl.model.nodes.MethodNode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for graph model classes
 */
public class GraphModelTest {
    
    @Test
    @DisplayName("Test ArtifactNode creation and properties")
    void testArtifactNode() {
        ArtifactNode artifact = new ArtifactNode("com.example:myapp", "1.0.0");
        
        assertEquals("Artifact", artifact.getNodeType());
        assertEquals("com.example:myapp", artifact.getGav());
        assertEquals("1.0.0", artifact.getVersion());
        
        // Test unique properties
        var uniqueProps = artifact.getUniqueProperties();
        assertEquals(2, uniqueProps.size());
        assertEquals("com.example:myapp", uniqueProps.get("gav"));
        assertEquals("1.0.0", uniqueProps.get("version"));
        
        // Test additional properties
        artifact.setBuildHash("abc123");
        artifact.setScmRef("main");
        
        assertEquals("abc123", artifact.getBuildHash());
        assertEquals("main", artifact.getScmRef());
    }
    
    @Test
    @DisplayName("Test ClassNode creation and properties")
    void testClassNode() {
        ClassNode classNode = new ClassNode("com.example.MyClass", "com.example:myapp:1.0");
        
        assertEquals("Class", classNode.getNodeType());
        assertEquals("com.example.MyClass", classNode.getFqn());
        assertEquals("com.example:myapp:1.0", classNode.getArtifactRef());
        
        // Test unique properties
        var uniqueProps = classNode.getUniqueProperties();
        assertEquals(2, uniqueProps.size());
        assertEquals("com.example.MyClass", uniqueProps.get("fqn"));
        assertEquals("com.example:myapp:1.0", uniqueProps.get("artifactRef"));
        
        // Test additional properties
        classNode.setType("class");
        classNode.setPackageName("com.example");
        classNode.setSynthetic(false);
        
        assertEquals("class", classNode.getType());
        assertEquals("com.example", classNode.getPackageName());
        assertFalse(classNode.isSynthetic());
    }
    
    @Test
    @DisplayName("Test MethodNode creation and properties")
    void testMethodNode() {
        MethodNode methodNode = new MethodNode("myMethod", "<com.example.MyClass: void myMethod()>", "com.example.MyClass");
        
        assertEquals("Method", methodNode.getNodeType());
        assertEquals("myMethod", methodNode.getName());
        assertEquals("<com.example.MyClass: void myMethod()>", methodNode.getSignature());
        assertEquals("com.example.MyClass", methodNode.getDeclaringClass());
        
        // Test unique properties
        var uniqueProps = methodNode.getUniqueProperties();
        assertEquals(2, uniqueProps.size());
        assertEquals("<com.example.MyClass: void myMethod()>", uniqueProps.get("signature"));
        assertEquals("com.example.MyClass", uniqueProps.get("declaringClass"));
        
        // Test additional properties
        methodNode.setStatic(true);
        methodNode.setConstructor(false);
        methodNode.setReturnType("void");
        
        assertTrue(methodNode.isStatic());
        assertFalse(methodNode.isConstructor());
        assertEquals("void", methodNode.getReturnType());
    }
    
    @Test
    @DisplayName("Test GraphEdge creation and properties")
    void testGraphEdge() {
        ArtifactNode artifact = new ArtifactNode("com.example:myapp", "1.0.0");
        ClassNode classNode = new ClassNode("com.example.MyClass", "com.example:myapp:1.0");
        
        GraphEdge edge = new GraphEdge(artifact, classNode, EdgeType.CONTAINS);
        
        assertEquals(artifact, edge.getFromNode());
        assertEquals(classNode, edge.getToNode());
        assertEquals(EdgeType.CONTAINS, edge.getEdgeType());
        
        // Test edge properties
        edge.setProperty("timestamp", "2023-01-01");
        assertEquals("2023-01-01", edge.getProperty("timestamp"));
        
        // Test edge equality
        GraphEdge edge2 = new GraphEdge(artifact, classNode, EdgeType.CONTAINS);
        assertEquals(edge, edge2);
        assertEquals(edge.hashCode(), edge2.hashCode());
    }
    
    @Test
    @DisplayName("Test node equality and hashing")
    void testNodeEquality() {
        ArtifactNode artifact1 = new ArtifactNode("com.example:myapp", "1.0.0");
        ArtifactNode artifact2 = new ArtifactNode("com.example:myapp", "1.0.0");
        ArtifactNode artifact3 = new ArtifactNode("com.example:myapp", "2.0.0");
        
        // Same GAV and version should be equal
        assertEquals(artifact1, artifact2);
        assertEquals(artifact1.hashCode(), artifact2.hashCode());
        
        // Different version should not be equal
        assertNotEquals(artifact1, artifact3);
        assertNotEquals(artifact1.hashCode(), artifact3.hashCode());
    }
    
    @Test
    @DisplayName("Test EdgeType enum")
    void testEdgeType() {
        assertEquals("CONTAINS", EdgeType.CONTAINS.getRelationshipType());
        assertEquals("CALLS_STATIC", EdgeType.CALLS_STATIC.getRelationshipType());
        assertEquals("CALLS_INSTANCE", EdgeType.CALLS_INSTANCE.getRelationshipType());
        assertEquals("HAS_BRANCHPOINT", EdgeType.HAS_BRANCHPOINT.getRelationshipType());
        
        // Test toString
        assertEquals("CONTAINS", EdgeType.CONTAINS.toString());
    }
}
