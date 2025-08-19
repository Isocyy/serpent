package com.nanik.etl.loading;

import com.nanik.etl.model.GraphEdge;
import com.nanik.etl.model.GraphNode;
import com.nanik.etl.transformation.GraphModel;
import org.neo4j.driver.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Loads graph data into Neo4j database
 */
public class Neo4jLoader implements AutoCloseable {
    private static final Logger logger = LoggerFactory.getLogger(Neo4jLoader.class);
    
    private final Driver driver;
    
    public Neo4jLoader(String uri, String username, String password) {
        this.driver = GraphDatabase.driver(uri, AuthTokens.basic(username, password));
        logger.info("Connected to Neo4j at {}", uri);
    }
    
    /**
     * Initialize database with constraints and indexes
     */
    public void initializeDatabase() {
        try (Session session = driver.session()) {
            logger.info("Initializing database constraints and indexes");
            
            // Create uniqueness constraints for each node type
            createConstraints(session);
            
            // Create indexes for performance
            createIndexes(session);
            
            logger.info("Database initialization completed");
        }
    }
    
    private void createConstraints(Session session) {
        String[] constraints = {
            "CREATE CONSTRAINT artifact_unique IF NOT EXISTS FOR (a:Artifact) REQUIRE (a.gav, a.version) IS UNIQUE",
            "CREATE CONSTRAINT class_unique IF NOT EXISTS FOR (c:Class) REQUIRE (c.fqn, c.artifactRef) IS UNIQUE",
            "CREATE CONSTRAINT method_unique IF NOT EXISTS FOR (m:Method) REQUIRE (m.signature, m.declaringClass) IS UNIQUE",
            "CREATE CONSTRAINT field_unique IF NOT EXISTS FOR (f:Field) REQUIRE (f.name, f.declaringClass) IS UNIQUE",
            "CREATE CONSTRAINT branchpoint_unique IF NOT EXISTS FOR (b:BranchPoint) REQUIRE (b.declaringMethod, b.bytecodeOffset) IS UNIQUE",
            "CREATE CONSTRAINT callsite_unique IF NOT EXISTS FOR (c:CallSite) REQUIRE (c.callingMethod, c.callLine, c.targetMethod) IS UNIQUE",
            "CREATE CONSTRAINT annotation_unique IF NOT EXISTS FOR (a:Annotation) REQUIRE a.name IS UNIQUE",
            "CREATE CONSTRAINT resource_unique IF NOT EXISTS FOR (r:Resource) REQUIRE (r.name, r.type) IS UNIQUE",
            "CREATE CONSTRAINT statement_unique IF NOT EXISTS FOR (s:Statement) REQUIRE (s.declaringMethod, s.bytecodeOffset) IS UNIQUE",
            "CREATE CONSTRAINT exception_unique IF NOT EXISTS FOR (e:Exception) REQUIRE (e.exceptionType, e.declaringMethod) IS UNIQUE",
            "CREATE CONSTRAINT constant_unique IF NOT EXISTS FOR (c:Constant) REQUIRE (c.value, c.type, c.declaringMethod) IS UNIQUE"
        };
        
        for (String constraint : constraints) {
            try {
                session.run(constraint);
                logger.debug("Created constraint: {}", constraint);
            } catch (Exception e) {
                logger.warn("Failed to create constraint (may already exist): {}", constraint);
            }
        }
    }
    
    private void createIndexes(Session session) {
        String[] indexes = {
            "CREATE INDEX class_fqn_index IF NOT EXISTS FOR (c:Class) ON (c.fqn)",
            "CREATE INDEX method_name_index IF NOT EXISTS FOR (m:Method) ON (m.name)",
            "CREATE INDEX method_signature_index IF NOT EXISTS FOR (m:Method) ON (m.signature)",
            "CREATE INDEX field_name_index IF NOT EXISTS FOR (f:Field) ON (f.name)"
        };
        
        for (String index : indexes) {
            try {
                session.run(index);
                logger.debug("Created index: {}", index);
            } catch (Exception e) {
                logger.warn("Failed to create index (may already exist): {}", index);
            }
        }
    }
    
    /**
     * Load graph model into Neo4j
     */
    public void loadGraph(GraphModel graphModel) {
        logger.info("Loading graph with {} nodes and {} edges", 
                   graphModel.getNodeCount(), graphModel.getEdgeCount());
        
        try (Session session = driver.session()) {
            // Load nodes in batches
            loadNodes(session, graphModel.getNodes());
            
            // Load edges in batches
            loadEdges(session, graphModel.getEdges());
        }
        
        logger.info("Graph loading completed");
    }
    
    private void loadNodes(Session session, List<GraphNode> nodes) {
        logger.info("Loading {} nodes", nodes.size());
        
        int batchSize = 1000;
        int processed = 0;
        
        for (int i = 0; i < nodes.size(); i += batchSize) {
            int endIndex = Math.min(i + batchSize, nodes.size());
            List<GraphNode> batch = nodes.subList(i, endIndex);
            
            try (Transaction tx = session.beginTransaction()) {
                for (GraphNode node : batch) {
                    upsertNode(tx, node);
                }
                tx.commit();
                processed += batch.size();
                
                if (processed % 5000 == 0) {
                    logger.info("Processed {} nodes", processed);
                }
            }
        }
        
        logger.info("Loaded {} nodes", processed);
    }
    
    private void upsertNode(Transaction tx, GraphNode node) {
        Map<String, Object> uniqueProps = node.getUniqueProperties();
        Map<String, Object> allProps = node.getProperties();
        
        // Build MERGE query
        StringBuilder query = new StringBuilder();
        query.append("MERGE (n:").append(node.getNodeType()).append(" {");
        
        // Add unique properties for MERGE
        boolean first = true;
        for (Map.Entry<String, Object> entry : uniqueProps.entrySet()) {
            if (!first) query.append(", ");
            query.append(entry.getKey()).append(": $").append(entry.getKey());
            first = false;
        }
        query.append("}) ");
        
        // Add SET clause for all properties
        if (!allProps.isEmpty()) {
            query.append("SET ");
            first = true;
            for (String key : allProps.keySet()) {
                if (!first) query.append(", ");
                query.append("n.").append(key).append(" = $").append(key);
                first = false;
            }
        }
        
        tx.run(query.toString(), allProps);
    }
    
    private void loadEdges(Session session, List<GraphEdge> edges) {
        logger.info("Loading {} edges", edges.size());
        
        int batchSize = 1000;
        int processed = 0;
        
        for (int i = 0; i < edges.size(); i += batchSize) {
            int endIndex = Math.min(i + batchSize, edges.size());
            List<GraphEdge> batch = edges.subList(i, endIndex);
            
            try (Transaction tx = session.beginTransaction()) {
                for (GraphEdge edge : batch) {
                    upsertEdge(tx, edge);
                }
                tx.commit();
                processed += batch.size();
                
                if (processed % 5000 == 0) {
                    logger.info("Processed {} edges", processed);
                }
            }
        }
        
        logger.info("Loaded {} edges", processed);
    }
    
    private void upsertEdge(Transaction tx, GraphEdge edge) {
        GraphNode fromNode = edge.getFromNode();
        GraphNode toNode = edge.getToNode();
        
        // Build parameters
        Map<String, Object> params = new HashMap<>();
        
        // Add from node unique properties with prefix
        Map<String, Object> fromProps = fromNode.getUniqueProperties();
        for (Map.Entry<String, Object> entry : fromProps.entrySet()) {
            params.put("from_" + entry.getKey(), entry.getValue());
        }
        
        // Add to node unique properties with prefix
        Map<String, Object> toProps = toNode.getUniqueProperties();
        for (Map.Entry<String, Object> entry : toProps.entrySet()) {
            params.put("to_" + entry.getKey(), entry.getValue());
        }
        
        // Add edge properties
        Map<String, Object> edgeProps = edge.getProperties();
        for (Map.Entry<String, Object> entry : edgeProps.entrySet()) {
            params.put("edge_" + entry.getKey(), entry.getValue());
        }
        
        // Build query
        StringBuilder query = new StringBuilder();
        query.append("MATCH (from:").append(fromNode.getNodeType()).append(" {");
        
        // Add from node matching
        boolean first = true;
        for (String key : fromProps.keySet()) {
            if (!first) query.append(", ");
            query.append(key).append(": $from_").append(key);
            first = false;
        }
        query.append("}) ");
        
        query.append("MATCH (to:").append(toNode.getNodeType()).append(" {");
        
        // Add to node matching
        first = true;
        for (String key : toProps.keySet()) {
            if (!first) query.append(", ");
            query.append(key).append(": $to_").append(key);
            first = false;
        }
        query.append("}) ");
        
        // Create relationship
        query.append("MERGE (from)-[r:").append(edge.getEdgeType().getRelationshipType()).append("]->(to)");
        
        // Set edge properties if any
        if (!edgeProps.isEmpty()) {
            query.append(" SET ");
            first = true;
            for (String key : edgeProps.keySet()) {
                if (!first) query.append(", ");
                query.append("r.").append(key).append(" = $edge_").append(key);
                first = false;
            }
        }
        
        tx.run(query.toString(), params);
    }
    
    /**
     * Clear all data from the database
     */
    public void clearDatabase() {
        try (Session session = driver.session()) {
            logger.info("Clearing database");
            session.run("MATCH (n) DETACH DELETE n");
            logger.info("Database cleared");
        }
    }
    
    /**
     * Get database statistics
     */
    public DatabaseStats getStats() {
        try (Session session = driver.session()) {
            Result nodeResult = session.run("MATCH (n) RETURN count(n) as nodeCount");
            Result edgeResult = session.run("MATCH ()-[r]->() RETURN count(r) as edgeCount");
            
            long nodeCount = nodeResult.single().get("nodeCount").asLong();
            long edgeCount = edgeResult.single().get("edgeCount").asLong();
            
            return new DatabaseStats(nodeCount, edgeCount);
        }
    }
    
    @Override
    public void close() {
        if (driver != null) {
            driver.close();
            logger.info("Neo4j driver closed");
        }
    }
    
    public static class DatabaseStats {
        private final long nodeCount;
        private final long edgeCount;
        
        public DatabaseStats(long nodeCount, long edgeCount) {
            this.nodeCount = nodeCount;
            this.edgeCount = edgeCount;
        }
        
        public long getNodeCount() {
            return nodeCount;
        }
        
        public long getEdgeCount() {
            return edgeCount;
        }
        
        @Override
        public String toString() {
            return String.format("DatabaseStats{nodes=%d, edges=%d}", nodeCount, edgeCount);
        }
    }
}
