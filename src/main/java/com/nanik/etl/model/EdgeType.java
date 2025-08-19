package com.nanik.etl.model;

/**
 * Enumeration of all edge types in the graph schema
 */
public enum EdgeType {
    // Containment relationships
    CONTAINS("CONTAINS"),
    DECLARES("DECLARES"),
    HAS_FIELD("HAS_FIELD"),
    
    // Call relationships
    CALLS_STATIC("CALLS_STATIC"),
    CALLS_INSTANCE("CALLS_INSTANCE"),
    CALLS_CONSTRUCTOR("CALLS_CONSTRUCTOR"),
    
    // Control flow relationships
    HAS_BRANCHPOINT("HAS_BRANCHPOINT"),
    TRUE_PATH("TRUE_PATH"),
    FALSE_PATH("FALSE_PATH"),
    CASE_PATH("CASE_PATH"),
    LOOP_PATH("LOOP_PATH"),
    EXIT_PATH("EXIT_PATH"),
    RETURN_PATH("RETURN_PATH"),
    THROW_PATH("THROW_PATH"),
    NEXT_STATEMENT("NEXT_STATEMENT"),
    FLOWS_TO("FLOWS_TO"),
    EVAL_CONDITION("EVAL_CONDITION"),
    
    // Type system relationships
    EXTENDS("EXTENDS"),
    IMPLEMENTS("IMPLEMENTS"),
    OVERRIDES("OVERRIDES"),
    
    // Annotation relationships
    HAS_ANNOTATION("HAS_ANNOTATION"),
    
    // Resource relationships
    USES_RESOURCE("USES_RESOURCE");
    
    private final String relationshipType;
    
    EdgeType(String relationshipType) {
        this.relationshipType = relationshipType;
    }
    
    public String getRelationshipType() {
        return relationshipType;
    }
    
    @Override
    public String toString() {
        return relationshipType;
    }
}
