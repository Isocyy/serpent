package com.nanik.etl.extraction;

/**
 * Represents extracted call information from Soot analysis
 */
public class ExtractedCall {
    private String type; // STATIC, INSTANCE, CONSTRUCTOR, INTERFACE, SPECIAL
    private String callType; // static, virtual, constructor, interface, special
    private String targetMethod;
    private String targetClass;
    private String methodName;
    private String callSite;
    private Integer lineNumber;
    private Integer callLine; // backward compatibility
    private String dispatchType;
    private String annotation;
    private String returnType;
    private Integer argumentCount;
    private Integer bytecodeOffset;
    
    // Getters and setters
    public String getType() {
        return type;
    }
    
    public void setType(String type) {
        this.type = type;
    }
    
    public String getTargetMethod() {
        return targetMethod;
    }
    
    public void setTargetMethod(String targetMethod) {
        this.targetMethod = targetMethod;
    }
    
    public Integer getCallLine() {
        return callLine;
    }
    
    public void setCallLine(Integer callLine) {
        this.callLine = callLine;
    }
    
    public String getDispatchType() {
        return dispatchType;
    }
    
    public void setDispatchType(String dispatchType) {
        this.dispatchType = dispatchType;
    }
    
    public String getAnnotation() {
        return annotation;
    }
    
    public void setAnnotation(String annotation) {
        this.annotation = annotation;
    }

    // New getters and setters
    public String getCallType() {
        return callType;
    }

    public void setCallType(String callType) {
        this.callType = callType;
    }

    public String getTargetClass() {
        return targetClass;
    }

    public void setTargetClass(String targetClass) {
        this.targetClass = targetClass;
    }

    public String getMethodName() {
        return methodName;
    }

    public void setMethodName(String methodName) {
        this.methodName = methodName;
    }

    public String getCallSite() {
        return callSite;
    }

    public void setCallSite(String callSite) {
        this.callSite = callSite;
    }

    public Integer getLineNumber() {
        return lineNumber;
    }

    public void setLineNumber(Integer lineNumber) {
        this.lineNumber = lineNumber;
    }

    public String getReturnType() {
        return returnType;
    }

    public void setReturnType(String returnType) {
        this.returnType = returnType;
    }

    public Integer getArgumentCount() {
        return argumentCount;
    }

    public void setArgumentCount(Integer argumentCount) {
        this.argumentCount = argumentCount;
    }

    public Integer getBytecodeOffset() {
        return bytecodeOffset;
    }

    public void setBytecodeOffset(Integer bytecodeOffset) {
        this.bytecodeOffset = bytecodeOffset;
    }
}
