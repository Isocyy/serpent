package com.nanik.etl.model;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Represents an edge/relationship in the graph
 */
public class GraphEdge {
    private final GraphNode fromNode;
    private final GraphNode toNode;
    private final EdgeType edgeType;
    private final Map<String, Object> properties = new HashMap<>();
    
    public GraphEdge(GraphNode fromNode, GraphNode toNode, EdgeType edgeType) {
        this.fromNode = Objects.requireNonNull(fromNode, "fromNode cannot be null");
        this.toNode = Objects.requireNonNull(toNode, "toNode cannot be null");
        this.edgeType = Objects.requireNonNull(edgeType, "edgeType cannot be null");
    }
    
    public GraphNode getFromNode() {
        return fromNode;
    }
    
    public GraphNode getToNode() {
        return toNode;
    }
    
    public EdgeType getEdgeType() {
        return edgeType;
    }
    
    public Map<String, Object> getProperties() {
        return new HashMap<>(properties);
    }
    
    public void setProperty(String key, Object value) {
        if (value != null) {
            properties.put(key, value);
        }
    }
    
    @SuppressWarnings("unchecked")
    public <T> T getProperty(String key) {
        return (T) properties.get(key);
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        GraphEdge graphEdge = (GraphEdge) o;
        return Objects.equals(fromNode, graphEdge.fromNode) &&
               Objects.equals(toNode, graphEdge.toNode) &&
               edgeType == graphEdge.edgeType;
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(fromNode, toNode, edgeType);
    }
    
    @Override
    public String toString() {
        return "(" + fromNode + ")-[" + edgeType + "]->(" + toNode + ")";
    }
}
