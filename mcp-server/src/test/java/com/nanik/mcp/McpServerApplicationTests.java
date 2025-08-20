package com.nanik.mcp;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nanik.mcp.protocol.McpMessage;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureWebMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureWebMvc
@TestPropertySource(properties = {
    "spring.neo4j.uri=bolt://localhost:7687",
    "spring.neo4j.authentication.username=neo4j",
    "spring.neo4j.authentication.password=password"
})
class McpServerApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void contextLoads() {
        // Test that the application context loads successfully
    }

    @Test
    void testHealthEndpoint() throws Exception {
        mockMvc.perform(get("/mcp/health"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value("healthy"));
    }

    @Test
    void testCapabilitiesEndpoint() throws Exception {
        mockMvc.perform(get("/mcp/capabilities"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.serverInfo.name").value("java-code-analysis-mcp"));
    }

    @Test
    void testInitializeRequest() throws Exception {
        McpMessage initRequest = McpMessage.request(1, "initialize", Map.of(
            "protocolVersion", "2024-11-05",
            "capabilities", Map.of(),
            "clientInfo", Map.of("name", "test-client", "version", "1.0.0")
        ));

        String requestJson = objectMapper.writeValueAsString(initRequest);

        mockMvc.perform(post("/mcp")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestJson))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.result.serverInfo.name").value("java-code-analysis-mcp"));
    }

    @Test
    void testToolsListRequest() throws Exception {
        McpMessage toolsListRequest = McpMessage.request(2, "tools/list", Map.of());
        String requestJson = objectMapper.writeValueAsString(toolsListRequest);

        mockMvc.perform(post("/mcp")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestJson))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.result.tools").isArray());
    }

    @Test
    void testPingRequest() throws Exception {
        McpMessage pingRequest = McpMessage.request(3, "ping", Map.of());
        String requestJson = objectMapper.writeValueAsString(pingRequest);

        mockMvc.perform(post("/mcp")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestJson))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.result.pong").value(true));
    }

    @Test
    void testInvalidMethodRequest() throws Exception {
        McpMessage invalidRequest = McpMessage.request(4, "invalid_method", Map.of());
        String requestJson = objectMapper.writeValueAsString(invalidRequest);

        mockMvc.perform(post("/mcp")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestJson))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.error.code").value(-32601));
    }

    @Test
    void testToolCallWithMissingParameters() throws Exception {
        McpMessage toolCallRequest = McpMessage.request(5, "tools/call", Map.of());
        String requestJson = objectMapper.writeValueAsString(toolCallRequest);

        mockMvc.perform(post("/mcp")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestJson))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.error").exists());
    }
}
