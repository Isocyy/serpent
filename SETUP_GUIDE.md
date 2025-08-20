# 🚀 **Serpent ETL & MCP Setup Guide**

Complete documentation for running the Serpent Java-to-Graph ETL pipeline and MCP server for AI-powered code analysis.

---

## 📋 **Prerequisites**

### **Required Software:**
- **Docker & Docker Compose** (for containerized setup)
- **Java 11+** (for local development)
- **Gradle 7.6+** (for building)
- **Git** (for version control)

### **System Requirements:**
- **RAM**: 4GB minimum, 8GB recommended
- **Disk**: 2GB free space
- **Network**: Internet access for downloading dependencies

---

## 🎯 **Quick Start (Recommended)**

### **Option 1: Automated Setup Script**

```bash
# 1. Clone the repository
git clone <your-repo-url>
cd Serpent

# 2. Make the script executable
chmod +x run-etl.sh

# 3. Run ETL with your JAR file
./run-etl.sh data/your-app.jar com.example:your-app:1.0.0
```

**This script will:**
- ✅ Build the MCP server
- ✅ Start Neo4j database
- ✅ Run ETL analysis
- ✅ Start MCP server with 55 tools
- ✅ Verify everything is working

---

## 🔧 **Manual Setup (Step by Step)**

### **Step 1: Start Neo4j Database**

```bash
# Using Docker Compose
docker-compose -f docker-compose-mcp.yml up -d neo4j

# Wait for Neo4j to be ready
curl -f http://localhost:7474/db/data/
```

**Neo4j Access:**
- **Browser**: http://localhost:7474
- **Bolt**: bolt://localhost:7687
- **Credentials**: neo4j/password

### **Step 2: Build ETL Application**

```bash
# Build the main ETL JAR
./gradlew build -x test

# Verify build
ls -la build/libs/Serpent-1.0-SNAPSHOT.jar
```

### **Step 3: Run ETL Analysis**

```bash
# Basic ETL run
java -jar build/libs/Serpent-1.0-SNAPSHOT.jar \
    --artifact "data/your-app.jar" \
    --gav "com.example:your-app:1.0.0" \
    --neo4j-uri "bolt://localhost:7687" \
    --neo4j-username "neo4j" \
    --neo4j-password "password" \
    --clear \
    --stats

# With additional options
java -jar build/libs/Serpent-1.0-SNAPSHOT.jar \
    --artifact "data/your-app.jar" \
    --gav "com.example:your-app:1.0.0" \
    --neo4j-uri "bolt://localhost:7687" \
    --neo4j-username "neo4j" \
    --neo4j-password "password" \
    --clear \
    --stats \
    --verbose \
    --output-dir "./output"
```

### **Step 4: Build and Start MCP Server**

```bash
# Build MCP server
cd mcp-server
./gradlew bootJar
cd ..

# Start MCP server
java -jar mcp-server/build/libs/serpent-mcp-server.jar

# Or using Docker
docker-compose -f docker-compose-mcp.yml up -d mcp-server
```

### **Step 5: Verify Setup**

```bash
# Check MCP server health
curl http://localhost:8080/mcp/health

# List available tools
curl -X POST http://localhost:8080/mcp \
  -H "Content-Type: application/json" \
  -d '{"jsonrpc":"2.0","id":1,"method":"tools/list","params":{}}'

# Test tool discovery
curl -X POST http://localhost:8080/mcp \
  -H "Content-Type: application/json" \
  -d '{"jsonrpc":"2.0","id":2,"method":"tools/call","params":{"name":"discover_tools","arguments":{}}}'
```

---

## 🛠️ **ETL Command Line Options**

### **Required Parameters:**
```bash
--artifact <path>          # Path to JAR file to analyze
--gav <coordinates>        # Maven GAV coordinates (group:artifact:version)
--neo4j-uri <uri>         # Neo4j connection URI
--neo4j-username <user>   # Neo4j username
--neo4j-password <pass>   # Neo4j password
```

### **Optional Parameters:**
```bash
--clear                   # Clear existing data before import
--stats                   # Show statistics after import
--verbose                 # Enable verbose logging
--output-dir <path>       # Output directory for reports
--batch-size <size>       # Batch size for Neo4j operations (default: 1000)
--max-depth <depth>       # Maximum analysis depth (default: 10)
```

### **Example Commands:**

```bash
# Analyze Spring Boot application
java -jar build/libs/Serpent-1.0-SNAPSHOT.jar \
    --artifact "data/spring-app.jar" \
    --gav "com.company:spring-app:2.1.0" \
    --neo4j-uri "bolt://localhost:7687" \
    --neo4j-username "neo4j" \
    --neo4j-password "password" \
    --clear --stats --verbose

# Analyze with custom output
java -jar build/libs/Serpent-1.0-SNAPSHOT.jar \
    --artifact "data/microservice.jar" \
    --gav "com.company:microservice:1.5.2" \
    --neo4j-uri "bolt://localhost:7687" \
    --neo4j-username "neo4j" \
    --neo4j-password "password" \
    --output-dir "./analysis-results" \
    --batch-size 500 \
    --clear --stats
```

---

## 🌐 **MCP Server Usage**

### **Server Information:**
- **URL**: http://localhost:8080/mcp
- **Protocol**: JSON-RPC 2.0
- **Total Tools**: 55 endpoints
- **Health Check**: http://localhost:8080/mcp/health

### **Available Tool Categories:**

**Phase 1 (Easy) - 15 tools:**
- Basic listing APIs (artifacts, classes, methods, fields)
- Annotation queries
- Resource discovery
- Statistics

**Phase 2 (Medium) - 16 tools:**
- Relationship analysis
- Call graph exploration
- Dependency tracking
- Specialized searches

**Phase 3 (Hard) - 19 tools:**
- Advanced control flow analysis
- Complex graph algorithms
- Performance metrics
- Dead code detection

**Schema & Query - 3 tools:**
- Neo4j schema exploration
- Custom query execution
- Schema visualization

**System & Discovery - 2 tools:**
- Tool discovery
- System status

### **Example MCP Calls:**

```bash
# Get all available tools
curl -X POST http://localhost:8080/mcp \
  -H "Content-Type: application/json" \
  -d '{"jsonrpc":"2.0","id":1,"method":"tools/list","params":{}}'

# Search for classes
curl -X POST http://localhost:8080/mcp \
  -H "Content-Type: application/json" \
  -d '{"jsonrpc":"2.0","id":2,"method":"tools/call","params":{"name":"search_by_name","arguments":{"search_term":"Service"}}}'

# Get Neo4j schema
curl -X POST http://localhost:8080/mcp \
  -H "Content-Type: application/json" \
  -d '{"jsonrpc":"2.0","id":3,"method":"tools/call","params":{"name":"get_neo4j_schema","arguments":{}}}'

# Execute custom query
curl -X POST http://localhost:8080/mcp \
  -H "Content-Type: application/json" \
  -d '{"jsonrpc":"2.0","id":4,"method":"tools/call","params":{"name":"execute_custom_query","arguments":{"cypher_query":"MATCH (c:Class) RETURN count(c) as totalClasses"}}}'

# Discover tools after indexing
curl -X POST http://localhost:8080/mcp \
  -H "Content-Type: application/json" \
  -d '{"jsonrpc":"2.0","id":5,"method":"tools/call","params":{"name":"discover_tools","arguments":{}}}'
```

---

## 🐳 **Docker Setup**

### **Using Docker Compose (Recommended):**

```bash
# Start all services
docker-compose -f docker-compose-mcp.yml up -d

# Check status
docker-compose -f docker-compose-mcp.yml ps

# View logs
docker-compose -f docker-compose-mcp.yml logs -f

# Stop services
docker-compose -f docker-compose-mcp.yml down
```

### **Individual Docker Commands:**

```bash
# Build ETL image
docker build -t serpent-etl .

# Run Neo4j
docker run -d \
  --name serpent-neo4j \
  -p 7474:7474 -p 7687:7687 \
  -e NEO4J_AUTH=neo4j/password \
  neo4j:4.4.28

# Run MCP server
docker run -d \
  --name serpent-mcp \
  -p 8080:8080 \
  --link serpent-neo4j:neo4j \
  serpent-mcp-server
```

---

## 📊 **Monitoring & Troubleshooting**

### **Health Checks:**

```bash
# Neo4j health
curl -f http://localhost:7474/db/data/

# MCP server health
curl http://localhost:8080/mcp/health

# System status via MCP
curl -X POST http://localhost:8080/mcp \
  -H "Content-Type: application/json" \
  -d '{"jsonrpc":"2.0","id":1,"method":"tools/call","params":{"name":"get_system_status","arguments":{}}}'
```

### **Common Issues:**

**Neo4j Connection Failed:**
```bash
# Check if Neo4j is running
docker ps | grep neo4j

# Check Neo4j logs
docker logs serpent-neo4j

# Test connection
cypher-shell -a bolt://localhost:7687 -u neo4j -p password
```

**MCP Server Not Responding:**
```bash
# Check if server is running
curl http://localhost:8080/mcp/health

# Check server logs
docker logs serpent-mcp

# Restart server
docker restart serpent-mcp
```

**ETL Analysis Failed:**
```bash
# Check JAR file exists
ls -la data/your-app.jar

# Verify Neo4j connection
cypher-shell -a bolt://localhost:7687 -u neo4j -p password "RETURN 1"

# Run with verbose logging
java -jar build/libs/Serpent-1.0-SNAPSHOT.jar --verbose [other-options]
```

---

## 🎯 **Next Steps**

After successful setup:

1. **Explore the data** in Neo4j Browser: http://localhost:7474
2. **Test MCP tools** using the provided curl commands
3. **Integrate with AI agents** using the MCP endpoint
4. **Run custom analysis** using the custom query tools
5. **Monitor system health** using the status endpoints

---

## 📞 **Support**

For issues or questions:
- Check the troubleshooting section above
- Review Docker logs for error messages
- Ensure all prerequisites are installed
- Verify network connectivity and ports

**The system is now ready for comprehensive Java code analysis and AI-powered insights!** 🚀
