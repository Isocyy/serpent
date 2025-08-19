package com.nanik.etl.extraction;

import java.util.List;

/**
 * Represents extracted field information from Soot analysis
 */
public class ExtractedField {
    private String name;
    private String type;
    private String declaringClass;
    private List<String> modifiers;
    private Integer declLine;
    private boolean isSynthetic;
    private List<String> annotations;
    
    // Getters and setters
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getType() {
        return type;
    }
    
    public void setType(String type) {
        this.type = type;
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
    
    public Integer getDeclLine() {
        return declLine;
    }
    
    public void setDeclLine(Integer declLine) {
        this.declLine = declLine;
    }
    
    public boolean isSynthetic() {
        return isSynthetic;
    }
    
    public void setSynthetic(boolean synthetic) {
        isSynthetic = synthetic;
    }
    
    public List<String> getAnnotations() {
        return annotations;
    }
    
    public void setAnnotations(List<String> annotations) {
        this.annotations = annotations;
    }
}
