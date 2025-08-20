package com.nanik.mcp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * MCP Server Application for Java Code Analysis
 * 
 * This application provides a Model Context Protocol (MCP) compliant server
 * that allows AI agents to query and analyze Java code through a Neo4j graph database.
 */
@SpringBootApplication
@EnableAsync
public class McpServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(McpServerApplication.class, args);
    }
}
