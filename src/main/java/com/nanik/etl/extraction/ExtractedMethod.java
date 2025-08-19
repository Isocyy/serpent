package com.nanik.etl.extraction;

import java.util.List;

/**
 * Represents extracted method information from Soot analysis
 */
public class ExtractedMethod {
    private String name;
    private String signature;
    private String declaringClass;
    private List<String> modifiers;
    private String returnType;
    private List<String> paramTypes;
    private Integer bytecodeOffset;
    private boolean isStatic;
    private boolean isSynthetic;
    private boolean isConstructor;
    private String lineRange;
    private List<String> throwsExceptions;
    private boolean isEntryPoint;
    private String overrides;
    private List<String> annotations;
    private List<ExtractedCall> calls;
    private List<ExtractedBranchPoint> branchPoints;
    private List<ExtractedStatement> statements;
    
    // Getters and setters
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getSignature() {
        return signature;
    }
    
    public void setSignature(String signature) {
        this.signature = signature;
    }
    
    public String getDeclaringClass() {
        return declaringClass;
    }
    
    public void setDeclaringClass(String declaringClass) {
        this.declaringClass = declaringClass;
    }
    
    public List<String> getModifiers() {
        return modifiers;
    }
    
    public void setModifiers(List<String> modifiers) {
        this.modifiers = modifiers;
    }
    
    public String getReturnType() {
        return returnType;
    }
    
    public void setReturnType(String returnType) {
        this.returnType = returnType;
    }
    
    public List<String> getParamTypes() {
        return paramTypes;
    }
    
    public void setParamTypes(List<String> paramTypes) {
        this.paramTypes = paramTypes;
    }
    
    public Integer getBytecodeOffset() {
        return bytecodeOffset;
    }
    
    public void setBytecodeOffset(Integer bytecodeOffset) {
        this.bytecodeOffset = bytecodeOffset;
    }
    
    public boolean isStatic() {
        return isStatic;
    }
    
    public void setStatic(boolean aStatic) {
        isStatic = aStatic;
    }
    
    public boolean isSynthetic() {
        return isSynthetic;
    }
    
    public void setSynthetic(boolean synthetic) {
        isSynthetic = synthetic;
    }
    
    public boolean isConstructor() {
        return isConstructor;
    }
    
    public void setConstructor(boolean constructor) {
        isConstructor = constructor;
    }
    
    public String getLineRange() {
        return lineRange;
    }
    
    public void setLineRange(String lineRange) {
        this.lineRange = lineRange;
    }
    
    public List<String> getThrows() {
        return throwsExceptions;
    }
    
    public void setThrows(List<String> throwsExceptions) {
        this.throwsExceptions = throwsExceptions;
    }
    
    public boolean isEntryPoint() {
        return isEntryPoint;
    }
    
    public void setEntryPoint(boolean entryPoint) {
        isEntryPoint = entryPoint;
    }
    
    public String getOverrides() {
        return overrides;
    }
    
    public void setOverrides(String overrides) {
        this.overrides = overrides;
    }
    
    public List<String> getAnnotations() {
        return annotations;
    }
    
    public void setAnnotations(List<String> annotations) {
        this.annotations = annotations;
    }
    
    public List<ExtractedCall> getCalls() {
        return calls;
    }
    
    public void setCalls(List<ExtractedCall> calls) {
        this.calls = calls;
    }
    
    public List<ExtractedBranchPoint> getBranchPoints() {
        return branchPoints;
    }
    
    public void setBranchPoints(List<ExtractedBranchPoint> branchPoints) {
        this.branchPoints = branchPoints;
    }

    public List<ExtractedStatement> getStatements() {
        return statements;
    }

    public void setStatements(List<ExtractedStatement> statements) {
        this.statements = statements;
    }
}
