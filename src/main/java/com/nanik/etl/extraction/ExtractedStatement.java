package com.nanik.etl.extraction;

/**
 * Represents an extracted statement from bytecode analysis
 */
public class ExtractedStatement {
    private String statementType; // assignment, call, return, throw, if, switch, loop
    private String expression;
    private String declaringMethod;
    private Integer lineNo;
    private Integer bytecodeOffset;
    private String sourceCode;
    
    // Control flow specific properties
    private String condition; // for if/while/for statements
    private String loopType; // for, while, do-while
    private String[] caseValues; // for switch statements
    private String exceptionType; // for throw statements
    private String returnValue; // for return statements
    
    public ExtractedStatement(String statementType, String expression, String declaringMethod) {
        this.statementType = statementType;
        this.expression = expression;
        this.declaringMethod = declaringMethod;
    }
    
    // Getters and setters
    public String getStatementType() {
        return statementType;
    }
    
    public void setStatementType(String statementType) {
        this.statementType = statementType;
    }
    
    public String getExpression() {
        return expression;
    }
    
    public void setExpression(String expression) {
        this.expression = expression;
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
    
    public Integer getBytecodeOffset() {
        return bytecodeOffset;
    }
    
    public void setBytecodeOffset(Integer bytecodeOffset) {
        this.bytecodeOffset = bytecodeOffset;
    }
    
    public String getSourceCode() {
        return sourceCode;
    }
    
    public void setSourceCode(String sourceCode) {
        this.sourceCode = sourceCode;
    }
    
    public String getCondition() {
        return condition;
    }
    
    public void setCondition(String condition) {
        this.condition = condition;
    }
    
    public String getLoopType() {
        return loopType;
    }
    
    public void setLoopType(String loopType) {
        this.loopType = loopType;
    }
    
    public String[] getCaseValues() {
        return caseValues;
    }
    
    public void setCaseValues(String[] caseValues) {
        this.caseValues = caseValues;
    }
    
    public String getExceptionType() {
        return exceptionType;
    }
    
    public void setExceptionType(String exceptionType) {
        this.exceptionType = exceptionType;
    }
    
    public String getReturnValue() {
        return returnValue;
    }
    
    public void setReturnValue(String returnValue) {
        this.returnValue = returnValue;
    }
    
    @Override
    public String toString() {
        return String.format("ExtractedStatement{type='%s', expression='%s', method='%s', line=%d}", 
                           statementType, expression, declaringMethod, lineNo);
    }
}
