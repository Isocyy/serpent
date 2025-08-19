package com.nanik.etl.model.nodes;

import com.nanik.etl.model.GraphNode;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Represents an artifact (JAR, directory) in the graph
 */
public class ArtifactNode extends GraphNode {
    
    public ArtifactNode(String gav, String version) {
        setProperty("gav", gav);
        setProperty("version", version);
    }
    
    @Override
    public String getNodeType() {
        return "Artifact";
    }
    
    @Override
    public Map<String, Object> getUniqueProperties() {
        Map<String, Object> unique = new HashMap<>();
        unique.put("gav", getProperty("gav"));
        unique.put("version", getProperty("version"));
        return unique;
    }
    
    // Getters and setters for specific properties
    public String getGav() {
        return getProperty("gav");
    }
    
    public String getVersion() {
        return getProperty("version");
    }
    
    public void setBuildHash(String buildHash) {
        setProperty("buildHash", buildHash);
    }
    
    public String getBuildHash() {
        return getProperty("buildHash");
    }
    
    public void setScmRef(String scmRef) {
        setProperty("scmRef", scmRef);
    }
    
    public String getScmRef() {
        return getProperty("scmRef");
    }
    
    public void setDependencies(List<String> dependencies) {
        setProperty("dependencies", dependencies);
    }
    
    @SuppressWarnings("unchecked")
    public List<String> getDependencies() {
        return getProperty("dependencies");
    }
}
