package com.nanik.etl.model.nodes;

import com.nanik.etl.model.GraphNode;

import java.util.HashMap;
import java.util.Map;

/**
 * Represents a resource in the graph
 */
public class ResourceNode extends GraphNode {
    
    public ResourceNode(String name, String type) {
        setProperty("name", name);
        setProperty("type", type);
    }
    
    @Override
    public String getNodeType() {
        return "Resource";
    }
    
    @Override
    public Map<String, Object> getUniqueProperties() {
        Map<String, Object> unique = new HashMap<>();
        unique.put("name", getProperty("name"));
        unique.put("type", getProperty("type"));
        return unique;
    }
    
    // Getters and setters for specific properties
    public String getName() {
        return getProperty("name");
    }
    
    public String getType() {
        return getProperty("type");
    }
    
    public void setEmbedded(boolean isEmbedded) {
        setProperty("isEmbedded", isEmbedded);
    }
    
    public Boolean isEmbedded() {
        return getProperty("isEmbedded");
    }
    
    public void setResourceLine(Integer resourceLine) {
        setProperty("resourceLine", resourceLine);
    }
    
    public Integer getResourceLine() {
        return getProperty("resourceLine");
    }
    
    public void setReferencingMethod(String referencingMethod) {
        setProperty("referencingMethod", referencingMethod);
    }
    
    public String getReferencingMethod() {
        return getProperty("referencingMethod");
    }
    
    public void setSize(Long size) {
        setProperty("size", size);
    }
    
    public Long getSize() {
        return getProperty("size");
    }
    
    public void setSha(String sha) {
        setProperty("sha", sha);
    }
    
    public String getSha() {
        return getProperty("sha");
    }
}
