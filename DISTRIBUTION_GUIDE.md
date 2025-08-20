# 🐍 **Serpent Distribution Guide**

**Complete Java Code Intelligence Platform - Simplified Distribution**

---

## 🎯 **One-Command Setup Options**

### **Option 1: Complete Analysis (Recommended)**
```bash
# Analyze your JAR file - everything automated
./run-etl.sh data/your-app.jar com.example:your-app:1.0.0
```

**This single command:**
- ✅ Starts Neo4j database
- ✅ Builds all components
- ✅ Runs comprehensive ETL analysis
- ✅ Starts MCP server with 55 AI tools
- ✅ Verifies everything is working
- ✅ Shows access points and test commands

### **Option 2: Framework Only**
```bash
# Start just the framework (no analysis)
./start-serpent.sh
```

**Then analyze later:**
```bash
./run-etl.sh data/your-app.jar
```

---

## 📦 **What's Included**

### **Core Components:**
- **ETL Pipeline** - Java bytecode → Neo4j graph
- **Neo4j Database** - Graph storage with optimized schema
- **MCP Server** - 55 AI-ready analysis tools
- **Docker Setup** - Containerized deployment

### **55 AI-Ready Tools:**
- **Phase 1 (15 tools)**: Basic listing, annotations, stats
- **Phase 2 (16 tools)**: Relationships, call graphs, dependencies
- **Phase 3 (19 tools)**: Control flow, complexity, dead code detection
- **Schema & Query (3 tools)**: Neo4j exploration, custom queries
- **System (2 tools)**: Tool discovery, health monitoring

---

## 🚀 **Quick Start**

### **Prerequisites:**
```bash
# Required
- Docker & Docker Compose
- Java 11+
- 4GB+ RAM

# Check prerequisites
docker --version
docker-compose --version
java -version
```

### **Setup:**
```bash
# 1. Clone repository
git clone <your-repo-url>
cd Serpent

# 2. Make scripts executable
chmod +x run-etl.sh start-serpent.sh

# 3. Run complete analysis
./run-etl.sh data/your-app.jar com.example:your-app:1.0.0
```

### **Access Points:**
- **Neo4j Browser**: http://localhost:7474 (neo4j/password)
- **MCP Server**: http://localhost:8080/mcp
- **Health Check**: http://localhost:8080/mcp/health

---

## 🛠️ **Advanced Usage**

### **ETL Options:**
```bash
# Basic analysis
./run-etl.sh data/app.jar

# With custom GAV coordinates
./run-etl.sh data/app.jar com.company:app:2.1.0

# Incremental load (don't clear existing data)
./run-etl.sh data/app.jar com.company:app:2.1.0 --no-clear

# Show help
./run-etl.sh --help
```

### **MCP API Examples:**
```bash
# List all 55 tools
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

# Custom analysis query
curl -X POST http://localhost:8080/mcp \
  -H "Content-Type: application/json" \
  -d '{"jsonrpc":"2.0","id":4,"method":"tools/call","params":{"name":"execute_custom_query","arguments":{"cypher_query":"MATCH (c:Class) RETURN count(c) as totalClasses"}}}'
```

---

## 🐳 **Docker Management**

### **Service Control:**
```bash
# Start all services
docker-compose -f docker-compose-mcp.yml up -d

# Stop all services
docker-compose -f docker-compose-mcp.yml down

# Stop but keep data
docker-compose -f docker-compose-mcp.yml stop

# View logs
docker-compose -f docker-compose-mcp.yml logs -f

# Check status
docker-compose -f docker-compose-mcp.yml ps
```

### **Data Management:**
```bash
# Backup Neo4j data
docker exec serpent-neo4j neo4j-admin dump --database=neo4j --to=/tmp/backup.dump

# Reset all data
docker-compose -f docker-compose-mcp.yml down
docker volume prune -f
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

**Neo4j won't start:**
```bash
# Check logs
docker-compose -f docker-compose-mcp.yml logs neo4j

# Increase memory if needed
# Edit docker-compose-mcp.yml memory settings
```

**MCP server not responding:**
```bash
# Check logs
docker-compose -f docker-compose-mcp.yml logs mcp-server

# Restart server
docker-compose -f docker-compose-mcp.yml restart mcp-server
```

**ETL analysis fails:**
```bash
# Check JAR file exists
ls -la data/your-app.jar

# Try without --clear flag
./run-etl.sh data/your-app.jar --no-clear

# Check Neo4j connection
docker exec serpent-neo4j cypher-shell -u neo4j -p password "RETURN 1"
```

---

## 🎯 **Distribution Checklist**

### **For End Users:**
- ✅ Single command setup: `./run-etl.sh data/app.jar`
- ✅ No manual Docker commands needed
- ✅ Automatic health checks and verification
- ✅ Clear access points and credentials
- ✅ Comprehensive error handling

### **For Developers:**
- ✅ Modular components (ETL, Neo4j, MCP)
- ✅ Docker-based deployment
- ✅ Comprehensive logging
- ✅ Health monitoring
- ✅ Easy customization

### **For AI Integration:**
- ✅ 55 ready-to-use MCP tools
- ✅ JSON-RPC 2.0 protocol
- ✅ Comprehensive API documentation
- ✅ Tool discovery capabilities
- ✅ Custom query support

---

## 🚀 **Ready for Distribution**

**The Serpent framework is now packaged for easy distribution with:**

1. **One-command setup** - `./run-etl.sh data/app.jar`
2. **Automated deployment** - Docker handles all services
3. **Comprehensive testing** - Built-in health checks
4. **Clear documentation** - Step-by-step guides
5. **AI-ready tools** - 55 MCP endpoints for intelligent analysis

**Transform any Java codebase into an intelligent, queryable knowledge graph in minutes!** 🎉
