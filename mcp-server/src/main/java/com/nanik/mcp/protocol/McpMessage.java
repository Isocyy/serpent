package com.nanik.mcp.protocol;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Map;

/**
 * Base MCP message following JSON-RPC 2.0 specification
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class McpMessage {
    
    @JsonProperty("jsonrpc")
    private String jsonrpc = "2.0";
    
    @JsonProperty("id")
    private Object id;
    
    @JsonProperty("method")
    private String method;
    
    @JsonProperty("params")
    private Map<String, Object> params;
    
    @JsonProperty("result")
    private Object result;
    
    @JsonProperty("error")
    private McpError error;
    
    // Constructors
    public McpMessage() {}
    
    public McpMessage(Object id) {
        this.id = id;
    }
    
    public McpMessage(Object id, String method, Map<String, Object> params) {
        this.id = id;
        this.method = method;
        this.params = params;
    }
    
    // Static factory methods
    public static McpMessage request(Object id, String method, Map<String, Object> params) {
        return new McpMessage(id, method, params);
    }
    
    public static McpMessage response(Object id, Object result) {
        McpMessage message = new McpMessage(id);
        message.result = result;
        return message;
    }
    
    public static McpMessage error(Object id, McpError error) {
        McpMessage message = new McpMessage(id);
        message.error = error;
        return message;
    }
    
    public static McpMessage notification(String method, Map<String, Object> params) {
        McpMessage message = new McpMessage();
        message.method = method;
        message.params = params;
        return message;
    }
    
    // Getters and setters
    public String getJsonrpc() { return jsonrpc; }
    public void setJsonrpc(String jsonrpc) { this.jsonrpc = jsonrpc; }
    
    public Object getId() { return id; }
    public void setId(Object id) { this.id = id; }
    
    public String getMethod() { return method; }
    public void setMethod(String method) { this.method = method; }
    
    public Map<String, Object> getParams() { return params; }
    public void setParams(Map<String, Object> params) { this.params = params; }
    
    public Object getResult() { return result; }
    public void setResult(Object result) { this.result = result; }
    
    public McpError getError() { return error; }
    public void setError(McpError error) { this.error = error; }
    
    // Utility methods
    public boolean isRequest() {
        return method != null && id != null;
    }
    
    public boolean isResponse() {
        return id != null && (result != null || error != null);
    }
    
    public boolean isNotification() {
        return method != null && id == null;
    }
    
    public boolean isError() {
        return error != null;
    }
}

/**
 * MCP Error object following JSON-RPC 2.0 specification
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
class McpError {
    
    @JsonProperty("code")
    private int code;
    
    @JsonProperty("message")
    private String message;
    
    @JsonProperty("data")
    private Object data;
    
    // Standard JSON-RPC error codes
    public static final int PARSE_ERROR = -32700;
    public static final int INVALID_REQUEST = -32600;
    public static final int METHOD_NOT_FOUND = -32601;
    public static final int INVALID_PARAMS = -32602;
    public static final int INTERNAL_ERROR = -32603;
    
    // MCP specific error codes
    public static final int TOOL_ERROR = -32000;
    public static final int RESOURCE_ERROR = -32001;
    
    public McpError() {}
    
    public McpError(int code, String message) {
        this.code = code;
        this.message = message;
    }
    
    public McpError(int code, String message, Object data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }
    
    // Static factory methods
    public static McpError parseError() {
        return new McpError(PARSE_ERROR, "Parse error");
    }
    
    public static McpError invalidRequest() {
        return new McpError(INVALID_REQUEST, "Invalid Request");
    }
    
    public static McpError methodNotFound(String method) {
        return new McpError(METHOD_NOT_FOUND, "Method not found: " + method);
    }
    
    public static McpError invalidParams(String details) {
        return new McpError(INVALID_PARAMS, "Invalid params", details);
    }
    
    public static McpError internalError(String details) {
        return new McpError(INTERNAL_ERROR, "Internal error", details);
    }
    
    public static McpError toolError(String details) {
        return new McpError(TOOL_ERROR, "Tool execution error", details);
    }
    
    public static McpError resourceError(String details) {
        return new McpError(RESOURCE_ERROR, "Resource error", details);
    }
    
    // Getters and setters
    public int getCode() { return code; }
    public void setCode(int code) { this.code = code; }
    
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    
    public Object getData() { return data; }
    public void setData(Object data) { this.data = data; }
}
