package com.nanik.etl.model.nodes;

import com.nanik.etl.model.GraphNode;

import java.util.HashMap;
import java.util.Map;

/**
 * Represents a statement in method body for detailed control flow analysis
 */
public class StatementNode extends GraphNode {
    private String statementType; // assignment, call, return, throw, etc.
    private String expression;
    private String declaringMethod;
    private Integer lineNo;
    private Integer bytecodeOffset;
    private String sourceCode;
    
    public StatementNode(String statementType, String expression, String declaringMethod) {
        this.statementType = statementType;
        this.expression = expression;
        this.declaringMethod = declaringMethod;
    }
    
    @Override
    public String getNodeType() {
        return "Statement";
    }
    
    @Override
    public Map<String, Object> getUniqueProperties() {
        Map<String, Object> props = new HashMap<>();
        props.put("declaringMethod", declaringMethod);
        props.put("bytecodeOffset", bytecodeOffset);
        return props;
    }
    
    @Override
    public Map<String, Object> getProperties() {
        Map<String, Object> props = new HashMap<>();
        props.put("statementType", statementType);
        props.put("expression", expression);
        props.put("declaringMethod", declaringMethod);
        if (lineNo != null) props.put("lineNo", lineNo);
        if (bytecodeOffset != null) props.put("bytecodeOffset", bytecodeOffset);
        if (sourceCode != null) props.put("sourceCode", sourceCode);
        return props;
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
}
