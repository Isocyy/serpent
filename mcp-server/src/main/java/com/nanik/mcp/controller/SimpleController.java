package com.nanik.mcp.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nanik.mcp.service.McpToolServiceSimple;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Simple MCP Controller that works with Java 11
 */
@RestController
@RequestMapping("/mcp")
@CrossOrigin(origins = "*")
public class SimpleController {
    
    private static final Logger logger = LoggerFactory.getLogger(SimpleController.class);
    
    @Autowired
    private McpToolServiceSimple toolService;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @PostMapping(value = {"", "/"})
    public ResponseEntity<Map<String, Object>> handleMcpRequest(@RequestBody Map<String, Object> request) {
        logger.info("Received MCP request: {}", request);
        
        try {
            String method = (String) request.get("method");
            Object id = request.get("id");
            Map<String, Object> params = (Map<String, Object>) request.get("params");
            
            if (method == null) {
                return ResponseEntity.badRequest().body(createErrorResponse(id, -32600, "Invalid Request"));
            }
            
            Object result = null;
            
            if ("initialize".equals(method)) {
                result = handleInitialize();
            } else if ("tools/list".equals(method)) {
                result = handleToolsList();
            } else if ("tools/call".equals(method)) {
                result = handleToolCall(params);
            } else if ("ping".equals(method)) {
                Map<String, Object> pong = new HashMap<>();
                pong.put("pong", true);
                result = pong;
            } else {
                return ResponseEntity.ok(createErrorResponse(id, -32601, "Method not found: " + method));
            }
            
            return ResponseEntity.ok(createSuccessResponse(id, result));
            
        } catch (Exception e) {
            logger.error("Error handling MCP request: {}", e.getMessage(), e);
            return ResponseEntity.status(500).body(createErrorResponse(request.get("id"), -32603, "Internal error: " + e.getMessage()));
        }
    }
    
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        Map<String, Object> health = new HashMap<>();
        health.put("status", "healthy");
        health.put("timestamp", System.currentTimeMillis());
        health.put("service", "java-code-analysis-mcp");
        return ResponseEntity.ok(health);
    }
    
    private Map<String, Object> handleInitialize() {
        Map<String, Object> capabilities = new HashMap<>();
        Map<String, Object> tools = new HashMap<>();
        tools.put("listChanged", true);
        capabilities.put("tools", tools);
        
        Map<String, Object> resources = new HashMap<>();
        resources.put("subscribe", false);
        resources.put("listChanged", false);
        capabilities.put("resources", resources);
        
        Map<String, Object> logging = new HashMap<>();
        logging.put("level", "info");
        capabilities.put("logging", logging);
        
        Map<String, Object> serverInfo = new HashMap<>();
        serverInfo.put("name", "java-code-analysis-mcp");
        serverInfo.put("version", "1.0.0");
        serverInfo.put("description", "MCP server for Java code analysis");
        
        Map<String, Object> result = new HashMap<>();
        result.put("protocolVersion", "2024-11-05");
        result.put("capabilities", capabilities);
        result.put("serverInfo", serverInfo);
        
        return result;
    }
    
    private Map<String, Object> handleToolsList() {
        Map<String, Object> result = new HashMap<>();
        result.put("tools", toolService.getAvailableTools());
        return result;
    }
    
    private Map<String, Object> handleToolCall(Map<String, Object> params) {
        if (params == null) {
            throw new IllegalArgumentException("Missing parameters for tool call");
        }
        
        String toolName = (String) params.get("name");
        Map<String, Object> arguments = (Map<String, Object>) params.get("arguments");
        
        if (toolName == null) {
            throw new IllegalArgumentException("Missing tool name");
        }
        
        if (arguments == null) {
            arguments = new HashMap<>();
        }
        
        try {
            Object queryResult = toolService.executeTool(toolName, arguments);

            // Create text content with human-readable format
            Map<String, Object> textContent = new HashMap<>();
            textContent.put("type", "text");
            textContent.put("text", formatResultAsText(queryResult));

            // Create JSON content as text (MCP spec requires content to be text type)
            Map<String, Object> jsonContent = new HashMap<>();
            jsonContent.put("type", "text");
            jsonContent.put("text", formatResultAsJson(queryResult));

            Map<String, Object> result = new HashMap<>();
            result.put("content", List.of(textContent, jsonContent));
            result.put("isError", false);

            return result;
            
        } catch (Exception e) {
            logger.error("Error executing tool {}: {}", toolName, e.getMessage(), e);
            
            Map<String, Object> errorContent = new HashMap<>();
            errorContent.put("type", "text");
            errorContent.put("text", "Error executing tool: " + e.getMessage());
            
            Map<String, Object> result = new HashMap<>();
            result.put("content", List.of(errorContent));
            result.put("isError", true);
            
            return result;
        }
    }
    
    private String formatResultAsText(Object result) {
        if (result == null) {
            return "No results found.";
        }
        
        if (result instanceof List) {
            List<?> list = (List<?>) result;
            if (list.isEmpty()) {
                return "No results found.";
            }
            
            StringBuilder sb = new StringBuilder();
            sb.append("Found ").append(list.size()).append(" result(s):\n\n");
            
            for (int i = 0; i < Math.min(list.size(), 10); i++) {
                Object item = list.get(i);
                sb.append(i + 1).append(". ");
                
                if (item instanceof Map) {
                    Map<?, ?> map = (Map<?, ?>) item;
                    formatMapAsText(sb, map);
                } else {
                    sb.append(item.toString());
                }
                sb.append("\n");
            }
            
            if (list.size() > 10) {
                sb.append("... and ").append(list.size() - 10).append(" more results");
            }
            
            return sb.toString();
        }
        
        if (result instanceof Map) {
            StringBuilder sb = new StringBuilder();
            formatMapAsText(sb, (Map<?, ?>) result);
            return sb.toString();
        }
        
        return result.toString();
    }
    
    private void formatMapAsText(StringBuilder sb, Map<?, ?> map) {
        map.forEach((key, value) -> {
            sb.append(key).append(": ");
            if (value instanceof List) {
                List<?> list = (List<?>) value;
                if (!list.isEmpty()) {
                    sb.append("[");
                    for (int i = 0; i < list.size(); i++) {
                        if (i > 0) sb.append(", ");
                        sb.append(list.get(i).toString());
                    }
                    sb.append("]");
                } else {
                    sb.append("[]");
                }
            } else {
                sb.append(value != null ? value.toString() : "null");
            }
            sb.append(", ");
        });
        
        if (sb.length() > 2) {
            sb.setLength(sb.length() - 2);
        }
    }

    private String formatResultAsJson(Object result) {
        try {
            return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(result);
        } catch (Exception e) {
            logger.error("Error formatting result as JSON: {}", e.getMessage());
            return "{\"error\": \"Failed to format result as JSON\"}";
        }
    }

    private Map<String, Object> createSuccessResponse(Object id, Object result) {
        Map<String, Object> response = new HashMap<>();
        response.put("jsonrpc", "2.0");
        response.put("id", id);
        response.put("result", result);
        return response;
    }
    
    private Map<String, Object> createErrorResponse(Object id, int code, String message) {
        Map<String, Object> error = new HashMap<>();
        error.put("code", code);
        error.put("message", message);
        
        Map<String, Object> response = new HashMap<>();
        response.put("jsonrpc", "2.0");
        response.put("id", id);
        response.put("error", error);
        return response;
    }
}
