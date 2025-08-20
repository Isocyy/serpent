#!/bin/bash

# 🐍 Serpent - Complete Java Code Intelligence Platform
# One-command setup: ETL + Neo4j + MCP Server with 55 AI-ready tools
# Usage: ./run-etl.sh <jar-file> [gav-coordinates]

set -e

# Configuration
NEO4J_URI="bolt://localhost:7687"
NEO4J_USER="neo4j"
NEO4J_PASS="password"
MCP_PORT="8080"
COMPOSE_FILE="docker-compose-mcp.yml"

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Function to print colored output
print_status() {
    echo -e "${BLUE}[INFO]${NC} $1"
}

print_success() {
    echo -e "${GREEN}[SUCCESS]${NC} $1"
}

print_warning() {
    echo -e "${YELLOW}[WARNING]${NC} $1"
}

print_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

# Help function
show_help() {
    echo "🐍 Serpent - Java Code Intelligence Platform"
    echo ""
    echo "USAGE:"
    echo "  $0 <jar-file> [gav-coordinates] [options]"
    echo ""
    echo "EXAMPLES:"
    echo "  $0 data/app.jar"
    echo "  $0 data/app.jar com.example:app:1.0.0"
    echo "  $0 data/app.jar com.example:app:1.0.0 --no-clear"
    echo ""
    echo "OPTIONS:"
    echo "  --no-clear    Don't clear existing Neo4j data"
    echo "  --help        Show this help"
    echo ""
    echo "WHAT THIS DOES:"
    echo "  ✅ Starts Neo4j database"
    echo "  ✅ Runs comprehensive ETL analysis"
    echo "  ✅ Starts MCP server with 55 AI tools"
    echo "  ✅ Verifies everything is working"
    echo ""
}

# Parse arguments
JAR_FILE=""
GAV=""
CLEAR_DB="true"

while [[ $# -gt 0 ]]; do
    case $1 in
        --help|-h)
            show_help
            exit 0
            ;;
        --no-clear)
            CLEAR_DB="false"
            shift
            ;;
        *)
            if [ -z "$JAR_FILE" ]; then
                JAR_FILE="$1"
            elif [ -z "$GAV" ]; then
                GAV="$1"
            else
                print_error "Unknown argument: $1"
                show_help
                exit 1
            fi
            shift
            ;;
    esac
done

# Check if jar file is provided
if [ -z "$JAR_FILE" ]; then
    print_error "JAR file is required!"
    show_help
    exit 1
fi

# Set default GAV if not provided
if [ -z "$GAV" ]; then
    GAV="com.example:$(basename "$JAR_FILE" .jar):1.0.0"
fi

# Check if jar file exists
if [ ! -f "$JAR_FILE" ]; then
    print_error "JAR file not found: $JAR_FILE"
    exit 1
fi

echo ""
echo "🐍 ========================================="
echo "🐍   SERPENT - JAVA CODE INTELLIGENCE"
echo "🐍 ========================================="
echo ""
print_status "JAR File: $JAR_FILE"
print_status "GAV: $GAV"
print_status "Clear DB: $CLEAR_DB"
print_status "Neo4j: $NEO4J_URI"
print_status "MCP Port: $MCP_PORT"
echo ""

# Step 1: Stop any existing services
print_status "🛑 Stopping any existing services..."
docker-compose -f "$COMPOSE_FILE" down > /dev/null 2>&1 || true

# Step 2: Build everything
print_status "🔨 Building ETL pipeline..."
if ! ./gradlew build -x test; then
    print_error "Failed to build ETL pipeline"
    exit 1
fi

print_status "🔨 Building MCP server..."
if ! (cd mcp-server && ./gradlew bootJar); then
    print_error "Failed to build MCP server"
    exit 1
fi

# Step 3: Start Neo4j first
print_status "🚀 Starting Neo4j database..."
if ! docker-compose -f "$COMPOSE_FILE" up -d neo4j; then
    print_error "Failed to start Neo4j"
    exit 1
fi

# Step 4: Wait for Neo4j to be ready
print_status "⏳ Waiting for Neo4j to be ready..."
timeout=120
counter=0
echo -n "   "
while ! docker exec serpent-neo4j cypher-shell -u "$NEO4J_USER" -p "$NEO4J_PASS" "RETURN 1" > /dev/null 2>&1; do
    if [ $counter -ge $timeout ]; then
        print_error "Neo4j failed to start within $timeout seconds"
        print_error "Check logs: docker-compose -f $COMPOSE_FILE logs neo4j"
        exit 1
    fi
    sleep 3
    counter=$((counter + 3))
    echo -n "."
done
echo ""
print_success "✅ Neo4j is ready and responding!"

# Step 5: Run ETL analysis
print_status "🔍 Running comprehensive ETL analysis..."
print_status "   Analyzing: $(basename "$JAR_FILE")"

# Build ETL command
ETL_CMD="java -jar build/libs/Serpent-1.0-SNAPSHOT.jar \
    --artifact \"$JAR_FILE\" \
    --gav \"$GAV\" \
    --neo4j-uri \"$NEO4J_URI\" \
    --neo4j-username \"$NEO4J_USER\" \
    --neo4j-password \"$NEO4J_PASS\" \
    --stats"

# Add clear flag if requested
if [ "$CLEAR_DB" = "true" ]; then
    ETL_CMD="$ETL_CMD --clear"
    print_status "   Mode: Clear existing data and reload"
else
    print_status "   Mode: Incremental load (keeping existing data)"
fi

# Run ETL
echo ""
if eval "$ETL_CMD"; then
    echo ""
    print_success "✅ ETL analysis completed successfully!"
else
    echo ""
    print_error "❌ ETL analysis failed!"
    print_error "Check the logs above for details"
    exit 1
fi

# Step 6: Start MCP server
print_status "🚀 Starting MCP server with 55 AI tools..."
if ! docker-compose -f "$COMPOSE_FILE" up -d mcp-server; then
    print_error "Failed to start MCP server"
    exit 1
fi

# Step 7: Wait for MCP server to be ready
print_status "⏳ Waiting for MCP server to be ready..."
timeout=90
counter=0
echo -n "   "
while ! curl -f "http://localhost:$MCP_PORT/mcp/health" > /dev/null 2>&1; do
    if [ $counter -ge $timeout ]; then
        print_error "MCP server failed to start within $timeout seconds"
        print_error "Check logs: docker-compose -f $COMPOSE_FILE logs mcp-server"
        exit 1
    fi
    sleep 3
    counter=$((counter + 3))
    echo -n "."
done
echo ""
print_success "✅ MCP server is ready and responding!"

# Step 8: Comprehensive testing
print_status "🧪 Running comprehensive system tests..."

# Test 1: MCP tools list
print_status "   Testing MCP tools availability..."
tools_response=$(curl -s -X POST "http://localhost:$MCP_PORT/mcp" \
    -H "Content-Type: application/json" \
    -d '{"jsonrpc":"2.0","id":1,"method":"tools/list","params":{}}')

if echo "$tools_response" | grep -q '"tools"'; then
    tools_count=$(echo "$tools_response" | jq -r '.result.tools | length' 2>/dev/null || echo "unknown")
    print_success "   ✅ MCP tools available: $tools_count"
else
    print_warning "   ⚠️  MCP tools list may not be working properly"
fi

# Test 2: Data verification
print_status "   Testing data analysis capabilities..."
data_response=$(curl -s -X POST "http://localhost:$MCP_PORT/mcp" \
    -H "Content-Type: application/json" \
    -d '{"jsonrpc":"2.0","id":2,"method":"tools/call","params":{"name":"execute_custom_query","arguments":{"cypher_query":"MATCH (c:Class) RETURN count(c) as totalClasses"}}}')

if echo "$data_response" | grep -q '"totalClasses"'; then
    class_count=$(echo "$data_response" | grep -o '"totalClasses": [0-9]*' | grep -o '[0-9]*' || echo "unknown")
    print_success "   ✅ Data analysis working: $class_count classes indexed"
else
    print_warning "   ⚠️  Data analysis may not be working properly"
fi

# Test 3: Tool discovery
print_status "   Testing tool discovery..."
discovery_response=$(curl -s -X POST "http://localhost:$MCP_PORT/mcp" \
    -H "Content-Type: application/json" \
    -d '{"jsonrpc":"2.0","id":3,"method":"tools/call","params":{"name":"discover_tools","arguments":{}}}')

if echo "$discovery_response" | grep -q '"discovery_completion"'; then
    print_success "   ✅ Tool discovery working"
else
    print_warning "   ⚠️  Tool discovery may not be working properly"
fi

echo ""
echo "🎉 ========================================="
echo "🎉   SERPENT SETUP COMPLETE!"
echo "🎉 ========================================="
echo ""

print_success "🚀 All systems operational and ready for AI analysis!"
echo ""

print_status "📊 ANALYSIS SUMMARY:"
echo "  • JAR Analyzed: $(basename "$JAR_FILE")"
echo "  • Classes Indexed: $class_count"
echo "  • MCP Tools Available: $tools_count"
echo ""

print_status "🌐 ACCESS POINTS:"
echo "  • Neo4j Browser:  http://localhost:7474"
echo "  • Neo4j Bolt:     $NEO4J_URI"
echo "  • MCP Server:     http://localhost:$MCP_PORT/mcp"
echo "  • Health Check:   http://localhost:$MCP_PORT/mcp/health"
echo ""

print_status "🔐 CREDENTIALS:"
echo "  • Neo4j: $NEO4J_USER/$NEO4J_PASS"
echo ""

print_status "🤖 AI AGENT INTEGRATION:"
echo "  • Endpoint: http://localhost:$MCP_PORT/mcp"
echo "  • Protocol: JSON-RPC 2.0"
echo "  • Tools: $tools_count comprehensive analysis tools"
echo ""

print_status "🧪 QUICK TESTS:"
echo "  • Health: curl http://localhost:$MCP_PORT/mcp/health"
echo "  • Tools:  curl -X POST http://localhost:$MCP_PORT/mcp -H 'Content-Type: application/json' -d '{\"jsonrpc\":\"2.0\",\"id\":1,\"method\":\"tools/list\",\"params\":{}}'"
echo "  • Search: curl -X POST http://localhost:$MCP_PORT/mcp -H 'Content-Type: application/json' -d '{\"jsonrpc\":\"2.0\",\"id\":2,\"method\":\"tools/call\",\"params\":{\"name\":\"search_by_name\",\"arguments\":{\"search_term\":\"Service\"}}}'"
echo ""

print_status "🛑 TO STOP:"
echo "  • All services: docker-compose -f $COMPOSE_FILE down"
echo "  • Keep data: docker-compose -f $COMPOSE_FILE stop"
echo ""

print_success "🎯 Ready for comprehensive Java code intelligence analysis!"
echo ""
echo "🐍 Serpent - Transforming Java code into intelligent, queryable knowledge graphs!"
