package com.nanik.etl.model;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Base class for all graph nodes in the ETL pipeline.
 * Provides common functionality for node identification and properties.
 */
public abstract class GraphNode {
    protected final Map<String, Object> properties = new HashMap<>();
    
    /**
     * Get the node type for Neo4j labels
     */
    public abstract String getNodeType();
    
    /**
     * Get unique identifier properties for this node
     */
    public abstract Map<String, Object> getUniqueProperties();
    
    /**
     * Get all properties for this node
     */
    public Map<String, Object> getProperties() {
        return new HashMap<>(properties);
    }
    
    /**
     * Set a property value
     */
    public void setProperty(String key, Object value) {
        if (value != null) {
            properties.put(key, value);
        }
    }
    
    /**
     * Get a property value
     */
    @SuppressWarnings("unchecked")
    public <T> T getProperty(String key) {
        return (T) properties.get(key);
    }
    
    /**
     * Check if property exists
     */
    public boolean hasProperty(String key) {
        return properties.containsKey(key);
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        GraphNode graphNode = (GraphNode) o;
        return Objects.equals(getUniqueProperties(), graphNode.getUniqueProperties());
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(getUniqueProperties());
    }
    
    @Override
    public String toString() {
        return getNodeType() + "{" + getUniqueProperties() + "}";
    }
}
