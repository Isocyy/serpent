package com.nanik.mcp.protocol;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Map;

/**
 * MCP Tool definition following MCP specification
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class McpTool {
    
    @JsonProperty("name")
    private String name;
    
    @JsonProperty("description")
    private String description;
    
    @JsonProperty("inputSchema")
    private Map<String, Object> inputSchema;
    
    public McpTool() {}
    
    public McpTool(String name, String description, Map<String, Object> inputSchema) {
        this.name = name;
        this.description = description;
        this.inputSchema = inputSchema;
    }
    
    // Getters and setters
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public Map<String, Object> getInputSchema() { return inputSchema; }
    public void setInputSchema(Map<String, Object> inputSchema) { this.inputSchema = inputSchema; }
}

/**
 * MCP Tool call request
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
class McpToolCall {
    
    @JsonProperty("name")
    private String name;
    
    @JsonProperty("arguments")
    private Map<String, Object> arguments;
    
    public McpToolCall() {}
    
    public McpToolCall(String name, Map<String, Object> arguments) {
        this.name = name;
        this.arguments = arguments;
    }
    
    // Getters and setters
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public Map<String, Object> getArguments() { return arguments; }
    public void setArguments(Map<String, Object> arguments) { this.arguments = arguments; }
}

/**
 * MCP Tool result
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
class McpToolResult {
    
    @JsonProperty("content")
    private Object content;
    
    @JsonProperty("isError")
    private Boolean isError;
    
    public McpToolResult() {}
    
    public McpToolResult(Object content) {
        this.content = content;
        this.isError = false;
    }
    
    public McpToolResult(Object content, boolean isError) {
        this.content = content;
        this.isError = isError;
    }
    
    // Static factory methods
    public static McpToolResult success(Object content) {
        return new McpToolResult(content, false);
    }
    
    public static McpToolResult error(Object content) {
        return new McpToolResult(content, true);
    }
    
    // Getters and setters
    public Object getContent() { return content; }
    public void setContent(Object content) { this.content = content; }
    
    public Boolean getIsError() { return isError; }
    public void setIsError(Boolean isError) { this.isError = isError; }
}

/**
 * MCP Content types
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
class McpContent {
    
    @JsonProperty("type")
    private String type;
    
    @JsonProperty("text")
    private String text;
    
    @JsonProperty("data")
    private Object data;
    
    @JsonProperty("mimeType")
    private String mimeType;
    
    public McpContent() {}
    
    public McpContent(String type, String text) {
        this.type = type;
        this.text = text;
    }
    
    public McpContent(String type, Object data, String mimeType) {
        this.type = type;
        this.data = data;
        this.mimeType = mimeType;
    }
    
    // Static factory methods
    public static McpContent text(String text) {
        return new McpContent("text", text);
    }
    
    public static McpContent json(Object data) {
        return new McpContent("application/json", data, "application/json");
    }
    
    // Getters and setters
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    
    public String getText() { return text; }
    public void setText(String text) { this.text = text; }
    
    public Object getData() { return data; }
    public void setData(Object data) { this.data = data; }
    
    public String getMimeType() { return mimeType; }
    public void setMimeType(String mimeType) { this.mimeType = mimeType; }
}

/**
 * MCP Server capabilities
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
class McpCapabilities {
    
    @JsonProperty("tools")
    private ToolCapabilities tools;
    
    @JsonProperty("resources")
    private ResourceCapabilities resources;
    
    @JsonProperty("logging")
    private LoggingCapabilities logging;
    
    public McpCapabilities() {
        this.tools = new ToolCapabilities();
        this.resources = new ResourceCapabilities();
        this.logging = new LoggingCapabilities();
    }
    
    // Getters and setters
    public ToolCapabilities getTools() { return tools; }
    public void setTools(ToolCapabilities tools) { this.tools = tools; }
    
    public ResourceCapabilities getResources() { return resources; }
    public void setResources(ResourceCapabilities resources) { this.resources = resources; }
    
    public LoggingCapabilities getLogging() { return logging; }
    public void setLogging(LoggingCapabilities logging) { this.logging = logging; }
    
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class ToolCapabilities {
        @JsonProperty("listChanged")
        private Boolean listChanged = true;
        
        public Boolean getListChanged() { return listChanged; }
        public void setListChanged(Boolean listChanged) { this.listChanged = listChanged; }
    }
    
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class ResourceCapabilities {
        @JsonProperty("subscribe")
        private Boolean subscribe = false;
        
        @JsonProperty("listChanged")
        private Boolean listChanged = false;
        
        public Boolean getSubscribe() { return subscribe; }
        public void setSubscribe(Boolean subscribe) { this.subscribe = subscribe; }
        
        public Boolean getListChanged() { return listChanged; }
        public void setListChanged(Boolean listChanged) { this.listChanged = listChanged; }
    }
    
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class LoggingCapabilities {
        @JsonProperty("level")
        private String level = "info";
        
        public String getLevel() { return level; }
        public void setLevel(String level) { this.level = level; }
    }
}

/**
 * MCP Server info
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
class McpServerInfo {
    
    @JsonProperty("name")
    private String name;
    
    @JsonProperty("version")
    private String version;
    
    @JsonProperty("description")
    private String description;
    
    public McpServerInfo() {}
    
    public McpServerInfo(String name, String version, String description) {
        this.name = name;
        this.version = version;
        this.description = description;
    }
    
    // Getters and setters
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getVersion() { return version; }
    public void setVersion(String version) { this.version = version; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
