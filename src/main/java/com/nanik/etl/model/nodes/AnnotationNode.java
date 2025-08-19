package com.nanik.etl.model.nodes;

import com.nanik.etl.model.GraphNode;

import java.util.HashMap;
import java.util.Map;

/**
 * Represents an annotation in the graph
 */
public class AnnotationNode extends GraphNode {
    
    public AnnotationNode(String name) {
        setProperty("name", name);
    }
    
    @Override
    public String getNodeType() {
        return "Annotation";
    }
    
    @Override
    public Map<String, Object> getUniqueProperties() {
        Map<String, Object> unique = new HashMap<>();
        unique.put("name", getProperty("name"));
        return unique;
    }
    
    // Getters and setters for specific properties
    public String getName() {
        return getProperty("name");
    }
    
    public void setAttributes(Map<String, Object> attributes) {
        setProperty("attributes", attributes);
    }
    
    @SuppressWarnings("unchecked")
    public Map<String, Object> getAttributes() {
        return getProperty("attributes");
    }
    
    public void setVisibleTo(String visibleTo) {
        setProperty("visibleTo", visibleTo);
    }
    
    public String getVisibleTo() {
        return getProperty("visibleTo");
    }
}
