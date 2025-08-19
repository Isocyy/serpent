package com.nanik.etl.model.nodes;

import com.nanik.etl.model.GraphNode;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Represents a class, interface, or enum in the graph
 */
public class ClassNode extends GraphNode {
    
    public ClassNode(String fqn, String artifactRef) {
        setProperty("fqn", fqn);
        setProperty("artifactRef", artifactRef);
    }
    
    @Override
    public String getNodeType() {
        return "Class";
    }
    
    @Override
    public Map<String, Object> getUniqueProperties() {
        Map<String, Object> unique = new HashMap<>();
        unique.put("fqn", getProperty("fqn"));
        unique.put("artifactRef", getProperty("artifactRef"));
        return unique;
    }
    
    // Getters and setters for specific properties
    public String getFqn() {
        return getProperty("fqn");
    }
    
    public String getArtifactRef() {
        return getProperty("artifactRef");
    }
    
    public void setModifiers(List<String> modifiers) {
        setProperty("modifiers", modifiers);
    }
    
    @SuppressWarnings("unchecked")
    public List<String> getModifiers() {
        return getProperty("modifiers");
    }
    
    public void setType(String type) {
        setProperty("type", type);
    }
    
    public String getType() {
        return getProperty("type");
    }
    
    public void setSha(String sha) {
        setProperty("sha", sha);
    }
    
    public String getSha() {
        return getProperty("sha");
    }
    
    public void setPackageName(String packageName) {
        setProperty("package", packageName);
    }
    
    public String getPackageName() {
        return getProperty("package");
    }
    
    public void setShaded(boolean isShaded) {
        setProperty("isShaded", isShaded);
    }
    
    public Boolean isShaded() {
        return getProperty("isShaded");
    }
    
    public void setSynthetic(boolean isSynthetic) {
        setProperty("isSynthetic", isSynthetic);
    }
    
    public Boolean isSynthetic() {
        return getProperty("isSynthetic");
    }
    
    public void setSuperClass(String superClass) {
        setProperty("superClass", superClass);
    }
    
    public String getSuperClass() {
        return getProperty("superClass");
    }
    
    public void setInterfaces(List<String> interfaces) {
        setProperty("interfaces", interfaces);
    }
    
    @SuppressWarnings("unchecked")
    public List<String> getInterfaces() {
        return getProperty("interfaces");
    }
    
    public void setDeclLine(Integer declLine) {
        setProperty("declLine", declLine);
    }
    
    public Integer getDeclLine() {
        return getProperty("declLine");
    }
    
    public void setAnnotations(List<String> annotations) {
        setProperty("annotations", annotations);
    }
    
    @SuppressWarnings("unchecked")
    public List<String> getAnnotations() {
        return getProperty("annotations");
    }
}
