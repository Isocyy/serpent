package com.nanik.etl.model.nodes;

import com.nanik.etl.model.GraphNode;

import java.util.HashMap;
import java.util.Map;

/**
 * Represents a constant value in the graph
 */
public class ConstantNode extends GraphNode {
    private String value;
    private String type;
    private String declaringMethod;
    private Integer lineNo;
    
    public ConstantNode(String value, String type, String declaringMethod) {
        this.value = value;
        this.type = type;
        this.declaringMethod = declaringMethod;
    }
    
    @Override
    public String getNodeType() {
        return "Constant";
    }
    
    @Override
    public Map<String, Object> getUniqueProperties() {
        Map<String, Object> props = new HashMap<>();
        props.put("value", value);
        props.put("type", type);
        props.put("declaringMethod", declaringMethod);
        return props;
    }
    
    @Override
    public Map<String, Object> getProperties() {
        Map<String, Object> props = new HashMap<>();
        props.put("value", value);
        props.put("type", type);
        props.put("declaringMethod", declaringMethod);
        if (lineNo != null) props.put("lineNo", lineNo);
        return props;
    }
    
    // Getters and setters
    public String getValue() {
        return value;
    }
    
    public void setValue(String value) {
        this.value = value;
    }
    
    public String getType() {
        return type;
    }
    
    public void setType(String type) {
        this.type = type;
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
