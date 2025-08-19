package com.nanik.etl.model.nodes;

import com.nanik.etl.model.GraphNode;

import java.util.HashMap;
import java.util.Map;

/**
 * Represents a call site in the graph
 */
public class CallSiteNode extends GraphNode {
    
    public CallSiteNode(String type, String targetMethod, String callingMethod) {
        setProperty("type", type);
        setProperty("targetMethod", targetMethod);
        setProperty("callingMethod", callingMethod);
    }
    
    @Override
    public String getNodeType() {
        return "CallSite";
    }
    
    @Override
    public Map<String, Object> getUniqueProperties() {
        Map<String, Object> unique = new HashMap<>();
        unique.put("callingMethod", getProperty("callingMethod"));
        unique.put("callLine", getProperty("callLine"));
        unique.put("targetMethod", getProperty("targetMethod"));
        return unique;
    }
    
    // Getters and setters for specific properties
    public String getType() {
        return getProperty("type");
    }
    
    public String getTargetMethod() {
        return getProperty("targetMethod");
    }
    
    public String getCallingMethod() {
        return getProperty("callingMethod");
    }
    
    public void setCallLine(Integer callLine) {
        setProperty("callLine", callLine);
    }
    
    public Integer getCallLine() {
        return getProperty("callLine");
    }
    
    public void setDispatchType(String dispatchType) {
        setProperty("dispatchType", dispatchType);
    }
    
    public String getDispatchType() {
        return getProperty("dispatchType");
    }
    
    public void setAnnotation(String annotation) {
        setProperty("annotation", annotation);
    }
    
    public String getAnnotation() {
        return getProperty("annotation");
    }
}
