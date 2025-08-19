package com.nanik.etl.extraction;

/**
 * Represents extracted branch point information from Soot analysis
 */
public class ExtractedBranchPoint {
    private String type; // if, switch, loop, return, throw
    private String condition;
    private String declaringMethod;
    private Integer bytecodeOffset;
    private Integer lineNo;
    private String truePathLabel;
    private String falsePathLabel;
    private String caseLabels; // for switch statements
    private String returnValue; // for return statements
    private String exceptionType; // for throw statements
    
    // Getters and setters
    public String getType() {
        return type;
    }
    
    public void setType(String type) {
        this.type = type;
    }
    
    public String getCondition() {
        return condition;
    }
    
    public void setCondition(String condition) {
        this.condition = condition;
    }
    
    public String getDeclaringMethod() {
        return declaringMethod;
    }
    
    public void setDeclaringMethod(String declaringMethod) {
        this.declaringMethod = declaringMethod;
    }
    
    public Integer getBytecodeOffset() {
        return bytecodeOffset;
    }
    
    public void setBytecodeOffset(Integer bytecodeOffset) {
        this.bytecodeOffset = bytecodeOffset;
    }
    
    public Integer getLineNo() {
        return lineNo;
    }
    
    public void setLineNo(Integer lineNo) {
        this.lineNo = lineNo;
    }
    
    public String getTruePathLabel() {
        return truePathLabel;
    }
    
    public void setTruePathLabel(String truePathLabel) {
        this.truePathLabel = truePathLabel;
    }
    
    public String getFalsePathLabel() {
        return falsePathLabel;
    }
    
    public void setFalsePathLabel(String falsePathLabel) {
        this.falsePathLabel = falsePathLabel;
    }

    public String getCaseLabels() {
        return caseLabels;
    }

    public void setCaseLabels(String caseLabels) {
        this.caseLabels = caseLabels;
    }

    public String getReturnValue() {
        return returnValue;
    }

    public void setReturnValue(String returnValue) {
        this.returnValue = returnValue;
    }

    public String getExceptionType() {
        return exceptionType;
    }

    public void setExceptionType(String exceptionType) {
        this.exceptionType = exceptionType;
    }
}
