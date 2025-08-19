package com.nanik.etl.extraction;

import java.util.HashMap;
import java.util.Map;

/**
 * Represents an extracted annotation from bytecode analysis
 */
public class ExtractedAnnotation {
    private String name;           // @Override, @Service, @Autowired, etc.
    private String targetType;     // class, method, field, parameter
    private String targetName;     // Name of the annotated element
    private Map<String, String> attributes; // annotation attributes
    private String visibleTo;      // runtime, compile-time, etc.
    
    public ExtractedAnnotation(String name, String targetType, String targetName) {
        this.name = name;
        this.targetType = targetType;
        this.targetName = targetName;
        this.attributes = new HashMap<>();
    }
    
    // Getters and setters
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getTargetType() {
        return targetType;
    }
    
    public void setTargetType(String targetType) {
        this.targetType = targetType;
    }
    
    public String getTargetName() {
        return targetName;
    }
    
    public void setTargetName(String targetName) {
        this.targetName = targetName;
    }
    
    public Map<String, String> getAttributes() {
        return attributes;
    }
    
    public void setAttributes(Map<String, String> attributes) {
        this.attributes = attributes;
    }
    
    public void addAttribute(String key, String value) {
        this.attributes.put(key, value);
    }
    
    public String getVisibleTo() {
        return visibleTo;
    }
    
    public void setVisibleTo(String visibleTo) {
        this.visibleTo = visibleTo;
    }
    
    @Override
    public String toString() {
        return "ExtractedAnnotation{" +
                "name='" + name + '\'' +
                ", targetType='" + targetType + '\'' +
                ", targetName='" + targetName + '\'' +
                ", attributes=" + attributes +
                '}';
    }
}
