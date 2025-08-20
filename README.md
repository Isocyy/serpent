# 🐍 **Serpent - Java Code Intelligence Platform**

**Comprehensive Java-to-Graph ETL pipeline with AI-powered MCP server for advanced code analysis, control flow modeling, and intelligent insights.**

[![Java](https://img.shields.io/badge/Java-11+-orange.svg)](https://openjdk.java.net/)
[![Neo4j](https://img.shields.io/badge/Neo4j-4.4+-blue.svg)](https://neo4j.com/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-2.7+-green.svg)](https://spring.io/projects/spring-boot)
[![MCP](https://img.shields.io/badge/MCP-55%20Tools-purple.svg)](https://modelcontextprotocol.io/)
[![Docker](https://img.shields.io/badge/Docker-Ready-blue.svg)](https://www.docker.com/)

---

## 🎯 **What is Serpent?**

Serpent is a powerful **Java code intelligence platform** that combines:

- **🔄 ETL Pipeline**: Extracts comprehensive metadata from Java JAR files
- **📊 Graph Database**: Stores code relationships in Neo4j for advanced analysis
- **🤖 MCP Server**: Provides 55 AI-ready tools for intelligent code analysis
- **🌊 Control Flow Modeling**: Detailed branch points, loops, and execution paths
- **🔍 Advanced Analytics**: Dead code detection, complexity analysis, impact assessment

### **Perfect for:**
- **AI Agents** - 55 MCP tools for intelligent code analysis
- **Code Reviews** - Automated quality assessment and risk analysis
- **Refactoring** - Impact analysis and dependency tracking
- **Architecture Analysis** - Comprehensive system understanding
- **Technical Debt** - Dead code detection and complexity metrics

---

## 🚀 **Quick Start**

### **1. Prerequisites**
```bash
# Required
- Docker & Docker Compose
- Java 11+
- Git

# Optional (for local development)
- Gradle 7.6+
- Neo4j Desktop
```

### **2. Clone & Setup**
```bash
git clone <your-repo-url>
cd Serpent
chmod +x run-etl.sh
```

### **3. Run Analysis (One Command)**
```bash
# Analyze your JAR file
./run-etl.sh data/your-app.jar com.example:your-app:1.0.0
```

**This will:**
- ✅ Start Neo4j database
- ✅ Run comprehensive ETL analysis
- ✅ Start MCP server with 55 tools
- ✅ Verify everything is working

### **4. Access Your Analysis**
- **Neo4j Browser**: http://localhost:7474 (neo4j/password)
- **MCP Server**: http://localhost:8080/mcp (55 AI-ready tools)
- **Health Check**: http://localhost:8080/mcp/health

---

## 🤖 **MCP Server - 55 AI-Ready Tools**

The MCP (Model Context Protocol) server provides 55 comprehensive tools for AI-powered code analysis:

### **Tool Categories:**

**Phase 1 (Easy) - 15 tools:**
- `list_artifacts`, `list_classes`, `list_methods`, `list_fields`
- `get_class_annotations`, `find_classes_by_annotation`, `find_annotations`
- `find_resources`, `find_top_level_classes`, `class_stats`, `method_stats`

**Phase 2 (Medium) - 16 tools:**
- `find_implementations`, `find_extended_classes`, `find_overriders`
- `find_callers`, `find_callees`, `find_dependencies`, `find_dependents`
- `call_graph_for_class`, `find_entrypoints`, `find_services_controllers`

**Phase 3 (Hard) - 19 tools:**
- `list_branch_points`, `get_method_control_flow`, `find_all_loops`
- `global_call_graph`, `find_recursive_methods`, `find_unused_methods`
- `find_high_fan_in_methods`, `find_reflection_usage`, `get_cyclomatic_complexity`

**Schema & Query - 3 tools:**
- `get_neo4j_schema`, `execute_custom_query`, `get_schema_visualization`

**System & Discovery - 2 tools:**
- `discover_tools`, `get_system_status`

### **Example MCP Usage:**

```bash
# List all available tools
curl -X POST http://localhost:8080/mcp \
  -H "Content-Type: application/json" \
  -d '{"jsonrpc":"2.0","id":1,"method":"tools/list","params":{}}'

# Search for classes
curl -X POST http://localhost:8080/mcp \
  -H "Content-Type: application/json" \
  -d '{"jsonrpc":"2.0","id":2,"method":"tools/call","params":{"name":"search_by_name","arguments":{"search_term":"Service"}}}'

# Get database schema
curl -X POST http://localhost:8080/mcp \
  -H "Content-Type: application/json" \
  -d '{"jsonrpc":"2.0","id":3,"method":"tools/call","params":{"name":"get_neo4j_schema","arguments":{}}}'

# Execute custom analysis
curl -X POST http://localhost:8080/mcp \
  -H "Content-Type: application/json" \
  -d '{"jsonrpc":"2.0","id":4,"method":"tools/call","params":{"name":"execute_custom_query","arguments":{"cypher_query":"MATCH (c:Class) RETURN count(c) as totalClasses"}}}'
```

---

## 📚 **Documentation**

- **[Complete Setup Guide](SETUP_GUIDE.md)** - Detailed installation and usage
- **[MCP API Reference](MCP_API_REFERENCE.md)** - All 55 available tools
- **[Implementation Plan](MCP_IMPLEMENTATION_PLAN.md)** - Development roadmap

## Architecture

### ETL Pipeline Phases

1. **Extract**: Load and analyze bytecode using Soot
   - Parse classes, methods, fields
   - Extract call graphs and control flow
   - Identify branch points and conditions

2. **Transform**: Convert Soot data to graph model
   - Map to standardized node/edge schema
   - Handle deduplication and relationships
   - Create proper graph structure

3. **Load**: Insert data into Neo4j
   - Batch processing for performance
   - Upsert logic to handle duplicates
   - Constraint and index management

### Graph Schema

#### Node Types
- **Artifact**: JAR or directory being analyzed
- **Class**: Java classes, interfaces, enums
- **Method**: Methods and constructors
- **Field**: Class fields and constants
- **BranchPoint**: Control flow decision points
- **CallSite**: Method invocation sites
- **Annotation**: Java annotations
- **Resource**: External resources used

#### Edge Types
- **CONTAINS**: Artifact → Class
- **DECLARES**: Class → Method/Field
- **CALLS_STATIC/CALLS_INSTANCE/CALLS_CONSTRUCTOR**: Method → Method
- **HAS_BRANCHPOINT**: Method → BranchPoint
- **TRUE_PATH/FALSE_PATH**: BranchPoint → Method/BranchPoint
- **EXTENDS/IMPLEMENTS/OVERRIDES**: Type system relationships

## Quick Start

### Prerequisites

- Java 11 or higher
- Neo4j database (local or remote)
- Gradle (for building)

### Building

```bash
./gradlew build
```

### Running

```bash
# Basic usage
java -jar build/libs/Serpent-1.0-SNAPSHOT.jar \
  --artifact myapp.jar \
  --gav com.example:myapp:1.0 \
  --neo4j-uri bolt://localhost:7687 \
  --neo4j-username neo4j \
  --neo4j-password password

# With additional options
java -jar build/libs/Serpent-1.0-SNAPSHOT.jar \
  --artifact /path/to/classes \
  --gav com.example:myapp:1.0 \
  --neo4j-uri bolt://localhost:7687 \
  --clear \
  --stats
```

### Command Line Options

- `--artifact, -a`: Path to JAR file or directory containing .class files (required)
- `--gav, -g`: GAV coordinates (groupId:artifactId:version)
- `--neo4j-uri, -u`: Neo4j database URI (required)
- `--neo4j-username, -n`: Neo4j username (default: neo4j)
- `--neo4j-password, -p`: Neo4j password (default: password)
- `--clear, -c`: Clear database before loading
- `--stats, -s`: Print database statistics after loading
- `--help, -h`: Print help message

## Testing

### Running Tests

```bash
# Run all tests
./gradlew test

# Run specific test
./gradlew test --tests JavaToGraphETLTest
```

### Test Requirements

The test suite includes:

1. **Minimal JAR ingestion**: Basic functionality with simple classes
2. **Node property validation**: Correct mapping of bytecode to graph properties
3. **Call relationship testing**: Static vs instance vs constructor calls
4. **Branch point analysis**: Control flow extraction and modeling
5. **Inheritance testing**: EXTENDS/IMPLEMENTS/OVERRIDES relationships
6. **Constraint validation**: Database integrity and uniqueness

### Test Infrastructure

- Uses TestContainers for Neo4j integration testing
- Embedded Neo4j for unit tests
- Sample classes with various Java constructs

## Graph Queries

### Example Cypher Queries

```cypher
// Find all classes in an artifact
MATCH (a:Artifact)-[:CONTAINS]->(c:Class)
WHERE a.gav = 'com.example:myapp'
RETURN c.fqn, c.type

// Find all static method calls
MATCH (m1:Method)-[:CALLS_STATIC]->(m2:Method)
RETURN m1.signature, m2.signature

// Find methods with complex branching
MATCH (m:Method)-[:HAS_BRANCHPOINT]->(b:BranchPoint)
WHERE b.type IN ['if', 'switch']
RETURN m.signature, count(b) as branchCount
ORDER BY branchCount DESC

// Find inheritance hierarchy
MATCH (c1:Class)-[:EXTENDS*]->(c2:Class)
WHERE c2.fqn = 'java.lang.Object'
RETURN c1.fqn, length(path) as depth
ORDER BY depth DESC
```

## Configuration

### Neo4j Setup

1. Install Neo4j (Community or Enterprise)
2. Start Neo4j service
3. Create database (optional)
4. Configure authentication

### Memory Configuration

For large JARs, increase JVM memory:

```bash
java -Xmx4g -jar build/libs/Serpent-1.0-SNAPSHOT.jar ...
```

## Troubleshooting

### Common Issues

1. **OutOfMemoryError**: Increase JVM heap size with `-Xmx`
2. **Soot initialization fails**: Check classpath and JAR accessibility
3. **Neo4j connection issues**: Verify URI, credentials, and network connectivity
4. **Missing classes**: Ensure all dependencies are in classpath

### Logging

Enable debug logging:

```bash
java -Dlogging.level.com.nanik.etl=DEBUG -jar ...
```

## Contributing

1. Fork the repository
2. Create feature branch
3. Add tests for new functionality
4. Ensure all tests pass
5. Submit pull request

## License

This project is licensed under the MIT License - see the LICENSE file for details.
