package com.nanik.etl.model.nodes;

import com.nanik.etl.model.GraphNode;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Represents a method in the graph
 */
public class MethodNode extends GraphNode {
    
    public MethodNode(String name, String signature, String declaringClass) {
        setProperty("name", name);
        setProperty("signature", signature);
        setProperty("declaringClass", declaringClass);
    }
    
    @Override
    public String getNodeType() {
        return "Method";
    }
    
    @Override
    public Map<String, Object> getUniqueProperties() {
        Map<String, Object> unique = new HashMap<>();
        unique.put("signature", getProperty("signature"));
        unique.put("declaringClass", getProperty("declaringClass"));
        return unique;
    }
    
    // Getters and setters for specific properties
    public String getName() {
        return getProperty("name");
    }
    
    public String getSignature() {
        return getProperty("signature");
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
    
    public void setReturnType(String returnType) {
        setProperty("returnType", returnType);
    }
    
    public String getReturnType() {
        return getProperty("returnType");
    }
    
    public void setParamTypes(List<String> paramTypes) {
        setProperty("paramTypes", paramTypes);
    }
    
    @SuppressWarnings("unchecked")
    public List<String> getParamTypes() {
        return getProperty("paramTypes");
    }
    
    public void setBytecodeOffset(Integer bytecodeOffset) {
        setProperty("bytecodeOffset", bytecodeOffset);
    }
    
    public Integer getBytecodeOffset() {
        return getProperty("bytecodeOffset");
    }
    
    public void setStatic(boolean isStatic) {
        setProperty("isStatic", isStatic);
    }
    
    public Boolean isStatic() {
        return getProperty("isStatic");
    }
    
    public void setSynthetic(boolean isSynthetic) {
        setProperty("isSynthetic", isSynthetic);
    }
    
    public Boolean isSynthetic() {
        return getProperty("isSynthetic");
    }
    
    public void setConstructor(boolean isConstructor) {
        setProperty("isConstructor", isConstructor);
    }
    
    public Boolean isConstructor() {
        return getProperty("isConstructor");
    }
    
    public void setLineRange(String lineRange) {
        setProperty("lineRange", lineRange);
    }
    
    public String getLineRange() {
        return getProperty("lineRange");
    }
    
    public void setThrows(List<String> throwsExceptions) {
        setProperty("throws", throwsExceptions);
    }
    
    @SuppressWarnings("unchecked")
    public List<String> getThrows() {
        return getProperty("throws");
    }
    
    public void setEntryPoint(boolean isEntryPoint) {
        setProperty("isEntryPoint", isEntryPoint);
    }
    
    public Boolean isEntryPoint() {
        return getProperty("isEntryPoint");
    }
    
    public void setOverrides(String overrides) {
        setProperty("overrides", overrides);
    }
    
    public String getOverrides() {
        return getProperty("overrides");
    }
    
    public void setAnnotations(List<String> annotations) {
        setProperty("annotations", annotations);
    }
    
    @SuppressWarnings("unchecked")
    public List<String> getAnnotations() {
        return getProperty("annotations");
    }
}
