package com.nanik.etl.extraction;

import java.util.List;

/**
 * Represents extracted class information from Soot analysis
 */
public class ExtractedClass {
    private String fqn;
    private String artifactRef;
    private String packageName;
    private List<String> modifiers;
    private String type;
    private String sha;
    private boolean isShaded;
    private boolean isSynthetic;
    private String superClass;
    private List<String> interfaces;
    private Integer declLine;
    private List<String> annotations;
    private List<ExtractedMethod> methods;
    private List<ExtractedField> fields;
    
    // Getters and setters
    public String getFqn() {
        return fqn;
    }
    
    public void setFqn(String fqn) {
        this.fqn = fqn;
    }
    
    public String getArtifactRef() {
        return artifactRef;
    }
    
    public void setArtifactRef(String artifactRef) {
        this.artifactRef = artifactRef;
    }
    
    public String getPackageName() {
        return packageName;
    }
    
    public void setPackageName(String packageName) {
        this.packageName = packageName;
    }
    
    public List<String> getModifiers() {
        return modifiers;
    }
    
    public void setModifiers(List<String> modifiers) {
        this.modifiers = modifiers;
    }
    
    public String getType() {
        return type;
    }
    
    public void setType(String type) {
        this.type = type;
    }
    
    public String getSha() {
        return sha;
    }
    
    public void setSha(String sha) {
        this.sha = sha;
    }
    
    public boolean isShaded() {
        return isShaded;
    }
    
    public void setShaded(boolean shaded) {
        isShaded = shaded;
    }
    
    public boolean isSynthetic() {
        return isSynthetic;
    }
    
    public void setSynthetic(boolean synthetic) {
        isSynthetic = synthetic;
    }
    
    public String getSuperClass() {
        return superClass;
    }
    
    public void setSuperClass(String superClass) {
        this.superClass = superClass;
    }
    
    public List<String> getInterfaces() {
        return interfaces;
    }
    
    public void setInterfaces(List<String> interfaces) {
        this.interfaces = interfaces;
    }
    
    public Integer getDeclLine() {
        return declLine;
    }
    
    public void setDeclLine(Integer declLine) {
        this.declLine = declLine;
    }
    
    public List<String> getAnnotations() {
        return annotations;
    }
    
    public void setAnnotations(List<String> annotations) {
        this.annotations = annotations;
    }
    
    public List<ExtractedMethod> getMethods() {
        return methods;
    }
    
    public void setMethods(List<ExtractedMethod> methods) {
        this.methods = methods;
    }
    
    public List<ExtractedField> getFields() {
        return fields;
    }
    
    public void setFields(List<ExtractedField> fields) {
        this.fields = fields;
    }
}
