package com.nanik.etl.model.nodes;

import com.nanik.etl.model.GraphNode;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Represents a field in the graph
 */
public class FieldNode extends GraphNode {
    
    public FieldNode(String name, String type, String declaringClass) {
        setProperty("name", name);
        setProperty("type", type);
        setProperty("declaringClass", declaringClass);
    }
    
    @Override
    public String getNodeType() {
        return "Field";
    }
    
    @Override
    public Map<String, Object> getUniqueProperties() {
        Map<String, Object> unique = new HashMap<>();
        unique.put("name", getProperty("name"));
        unique.put("declaringClass", getProperty("declaringClass"));
        return unique;
    }
    
    // Getters and setters for specific properties
    public String getName() {
        return getProperty("name");
    }
    
    public String getType() {
        return getProperty("type");
    }
    
    public String getDeclaringClass() {
        return getProperty("declaringClass");
    }
    
    public void setModifiers(List<String> modifiers) {
        setProperty("modifiers", modifiers);
    }
    
    @SuppressWarnings("unchecked")
    public List<String> getModifiers() {
        return getProperty("modifiers");
    }
    
    public void setDeclLine(Integer declLine) {
        setProperty("declLine", declLine);
    }
    
    public Integer getDeclLine() {
        return getProperty("declLine");
    }
    
    public void setSynthetic(boolean isSynthetic) {
        setProperty("isSynthetic", isSynthetic);
    }
    
    public Boolean isSynthetic() {
        return getProperty("isSynthetic");
    }
    
    public void setAnnotations(List<String> annotations) {
        setProperty("annotations", annotations);
    }
    
    @SuppressWarnings("unchecked")
    public List<String> getAnnotations() {
        return getProperty("annotations");
    }
}
