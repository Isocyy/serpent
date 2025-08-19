package com.nanik.etl.model.nodes;

import com.nanik.etl.model.GraphNode;

import java.util.HashMap;
import java.util.Map;

/**
 * Represents an exception type in the graph
 */
public class ExceptionNode extends GraphNode {
    private String exceptionType;
    private String message;
    private String declaringMethod;
    private Integer lineNo;
    
    public ExceptionNode(String exceptionType, String declaringMethod) {
        this.exceptionType = exceptionType;
        this.declaringMethod = declaringMethod;
    }
    
    @Override
    public String getNodeType() {
        return "Exception";
    }
    
    @Override
    public Map<String, Object> getUniqueProperties() {
        Map<String, Object> props = new HashMap<>();
        props.put("exceptionType", exceptionType);
        props.put("declaringMethod", declaringMethod);
        return props;
    }
    
    @Override
    public Map<String, Object> getProperties() {
        Map<String, Object> props = new HashMap<>();
        props.put("exceptionType", exceptionType);
        props.put("declaringMethod", declaringMethod);
        if (message != null) props.put("message", message);
        if (lineNo != null) props.put("lineNo", lineNo);
        return props;
    }
    
    // Getters and setters
    public String getExceptionType() {
        return exceptionType;
    }
    
    public void setExceptionType(String exceptionType) {
        this.exceptionType = exceptionType;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
    
    public String getDeclaringMethod() {
        return declaringMethod;
    }
    
    public void setDeclaringMethod(String declaringMethod) {
        this.declaringMethod = declaringMethod;
    }
    
    public Integer getLineNo() {
        return lineNo;
    }
    
    public void setLineNo(Integer lineNo) {
        this.lineNo = lineNo;
    }
}
