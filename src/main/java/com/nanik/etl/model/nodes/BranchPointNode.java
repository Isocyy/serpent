package com.nanik.etl.model.nodes;

import com.nanik.etl.model.GraphNode;

import java.util.HashMap;
import java.util.Map;

/**
 * Represents a branch point (if/else/switch/loop/return/throw) in the graph
 */
public class BranchPointNode extends GraphNode {
    
    public BranchPointNode(String type, String condition, String declaringMethod) {
        setProperty("type", type);
        setProperty("condition", condition);
        setProperty("declaringMethod", declaringMethod);
    }
    
    @Override
    public String getNodeType() {
        return "BranchPoint";
    }
    
    @Override
    public Map<String, Object> getUniqueProperties() {
        Map<String, Object> unique = new HashMap<>();
        unique.put("declaringMethod", getProperty("declaringMethod"));
        unique.put("bytecodeOffset", getProperty("bytecodeOffset"));
        return unique;
    }
    
    // Getters and setters for specific properties
    public String getType() {
        return getProperty("type");
    }
    
    public String getCondition() {
        return getProperty("condition");
    }
    
    public String getDeclaringMethod() {
        return getProperty("declaringMethod");
    }
    
    public void setBytecodeOffset(Integer bytecodeOffset) {
        setProperty("bytecodeOffset", bytecodeOffset);
    }
    
    public Integer getBytecodeOffset() {
        return getProperty("bytecodeOffset");
    }
    
    public void setLineNo(Integer lineNo) {
        setProperty("lineNo", lineNo);
    }
    
    public Integer getLineNo() {
        return getProperty("lineNo");
    }
    
    public void setTruePathLabel(String truePathLabel) {
        setProperty("truePathLabel", truePathLabel);
    }
    
    public String getTruePathLabel() {
        return getProperty("truePathLabel");
    }
    
    public void setFalsePathLabel(String falsePathLabel) {
        setProperty("falsePathLabel", falsePathLabel);
    }
    
    public String getFalsePathLabel() {
        return getProperty("falsePathLabel");
    }

    // Additional properties for different branch types
    public void setLoopType(String loopType) {
        setProperty("loopType", loopType);
    }

    public String getLoopType() {
        return getProperty("loopType");
    }

    public void setLoopCondition(String loopCondition) {
        setProperty("loopCondition", loopCondition);
    }

    public String getLoopCondition() {
        return getProperty("loopCondition");
    }

    public void setCaseLabels(String caseLabels) {
        setProperty("caseLabels", caseLabels);
    }

    public String getCaseLabels() {
        return getProperty("caseLabels");
    }

    public void setDefaultLabel(String defaultLabel) {
        setProperty("defaultLabel", defaultLabel);
    }

    public String getDefaultLabel() {
        return getProperty("defaultLabel");
    }

    public void setExceptionType(String exceptionType) {
        setProperty("exceptionType", exceptionType);
    }

    public String getExceptionType() {
        return getProperty("exceptionType");
    }

    public void setReturnValue(String returnValue) {
        setProperty("returnValue", returnValue);
    }

    public String getReturnValue() {
        return getProperty("returnValue");
    }
}
