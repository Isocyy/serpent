# Java Code Analysis MCP Server

A fully MCP-compliant server that provides AI agents with comprehensive Java code analysis capabilities by querying a Neo4j graph database populated by the Java-to-Graph ETL pipeline.

## Features

- **MCP Protocol Compliant**: Implements the Model Context Protocol specification (2024-11-05)
- **Real Neo4j Queries**: Queries your existing graph database with 441,070+ nodes and 898,353+ relationships
- **14 Analysis Tools**: Comprehensive code understanding capabilities
- **Spring Boot**: Enterprise-grade implementation with proper error handling
- **JSON-RPC 2.0**: Standard protocol implementation

## Available Tools

### Code Structure Analysis
- `find_class_info` - Get detailed class information including inheritance and interfaces
- `find_method_info` - Get method signatures, parameters, and return types
- `find_package_classes` - List all classes in a package
- `find_fields` - Get class fields with types and modifiers

### Code Navigation
- `find_method_calls` - See what methods a method calls
- `find_method_callers` - See what calls a specific method
- `find_class_hierarchy` - Get complete inheritance tree
- `search_by_name` - Search for classes, methods, or fields by name

### Code Analysis
- `find_complex_methods` - Identify methods with high cyclomatic complexity
- `find_method_exceptions` - Find methods that throw exceptions
- `count_method_calls` - Analyze call patterns and frequencies
- `get_method_flow` - Get control flow information for methods

### Utility Tools
- `get_artifact_stats` - Overall JAR statistics and metrics
- `find_similar_methods` - Find methods with similar names or signatures

## Quick Start

### Prerequisites
- Java 17+
- Neo4j database with populated Java code graph
- Maven or Gradle

### Configuration

Edit `src/main/resources/application.yml`:

```yaml
spring:
  neo4j:
    uri: bolt://localhost:7687
    authentication:
      username: neo4j
      password: your_password

server:
  port: 8080
```

### Running the Server

```bash
# Build and run
./gradlew bootRun

# Or build JAR and run
./gradlew bootJar
java -jar build/libs/serpent-mcp-server.jar
```

### Health Check

```bash
curl http://localhost:8080/mcp/health
```

## MCP Usage Examples

### Initialize Connection

```json
{
  "jsonrpc": "2.0",
  "id": 1,
  "method": "initialize",
  "params": {
    "protocolVersion": "2024-11-05",
    "capabilities": {},
    "clientInfo": {
      "name": "my-ai-agent",
      "version": "1.0.0"
    }
  }
}
```

### List Available Tools

```json
{
  "jsonrpc": "2.0",
  "id": 2,
  "method": "tools/list",
  "params": {}
}
```

### Find Class Information

```json
{
  "jsonrpc": "2.0",
  "id": 3,
  "method": "tools/call",
  "params": {
    "name": "find_class_info",
    "arguments": {
      "class_name": "TaskService"
    }
  }
}
```

### Find Method Calls

```json
{
  "jsonrpc": "2.0",
  "id": 4,
  "method": "tools/call",
  "params": {
    "name": "find_method_calls",
    "arguments": {
      "method_signature": "createTask"
    }
  }
}
```

### Find Complex Methods

```json
{
  "jsonrpc": "2.0",
  "id": 5,
  "method": "tools/call",
  "params": {
    "name": "find_complex_methods",
    "arguments": {
      "min_complexity": 15,
      "class_filter": "Service"
    }
  }
}
```

## Response Format

All tool calls return MCP-compliant responses with both human-readable text and structured JSON data:

```json
{
  "jsonrpc": "2.0",
  "id": 3,
  "result": {
    "content": [
      {
        "type": "text",
        "text": "Found 2 result(s):\n\n1. fqn: com.example.TaskService, type: class, package: com.example..."
      },
      {
        "type": "application/json",
        "data": [
          {
            "fqn": "com.example.TaskService",
            "type": "class",
            "packageName": "com.example",
            "modifiers": ["public"],
            "superClass": "java.lang.Object",
            "interfaces": ["com.example.Service"]
          }
        ]
      }
    ],
    "isError": false
  }
}
```

## Integration with AI Agents

This MCP server enables AI agents to:

1. **Understand Code Structure** - Before modifying code, agents can understand class hierarchies and dependencies
2. **Navigate Large Codebases** - Quickly find related classes and methods
3. **Analyze Complexity** - Identify complex methods that need attention
4. **Track Dependencies** - Understand what calls what before making changes
5. **Generate Better Code** - Use existing patterns and structures as examples

## Error Handling

The server provides comprehensive error handling with standard JSON-RPC error codes:

- `-32700` Parse error
- `-32600` Invalid Request  
- `-32601` Method not found
- `-32602` Invalid params
- `-32603` Internal error

## Testing

```bash
# Run all tests
./gradlew test

# Run with coverage
./gradlew test jacocoTestReport
```

## Docker Support

```dockerfile
FROM openjdk:17-jre-slim
COPY build/libs/serpent-mcp-server.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

## Environment Variables

- `NEO4J_URI` - Neo4j connection URI (default: bolt://localhost:7687)
- `NEO4J_USERNAME` - Neo4j username (default: neo4j)
- `NEO4J_PASSWORD` - Neo4j password (default: password)
- `SERVER_PORT` - Server port (default: 8080)
- `LOG_LEVEL` - Logging level (default: INFO)

## Contributing

1. Fork the repository
2. Create a feature branch
3. Add tests for new functionality
4. Ensure all tests pass
5. Submit a pull request

## License

This project is licensed under the MIT License.
