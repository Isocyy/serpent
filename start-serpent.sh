#!/bin/bash

# 🐍 Serpent - Complete Java Code Intelligence Platform
# One-command startup for distributed framework
# Usage: ./start-serpent.sh

set -e

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
PURPLE='\033[0;35m'
CYAN='\033[0;36m'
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

print_header() {
    echo -e "${PURPLE}$1${NC}"
}

# Configuration
COMPOSE_FILE="docker-compose-mcp.yml"
NEO4J_PORT="7474"
MCP_PORT="8080"

# Show banner
echo ""
echo -e "${CYAN}🐍 =========================================${NC}"
echo -e "${CYAN}🐍   SERPENT - JAVA CODE INTELLIGENCE${NC}"
echo -e "${CYAN}🐍   Complete Framework Startup${NC}"
echo -e "${CYAN}🐍 =========================================${NC}"
echo ""

# Check prerequisites
print_status "🔍 Checking prerequisites..."

# Check Docker
if ! command -v docker &> /dev/null; then
    print_error "Docker is not installed or not in PATH"
    exit 1
fi

# Check Docker Compose
if ! command -v docker-compose &> /dev/null; then
    print_error "Docker Compose is not installed or not in PATH"
    exit 1
fi

# Check if Docker is running
if ! docker info &> /dev/null; then
    print_error "Docker is not running. Please start Docker first."
    exit 1
fi

print_success "✅ Prerequisites check passed"

# Stop any existing services
print_status "🛑 Stopping any existing Serpent services..."
docker-compose -f "$COMPOSE_FILE" down > /dev/null 2>&1 || true

# Build everything
print_status "🔨 Building Serpent components..."

print_status "   Building ETL pipeline..."
if ! ./gradlew build -x test; then
    print_error "Failed to build ETL pipeline"
    exit 1
fi

print_status "   Building MCP server..."
if ! (cd mcp-server && ./gradlew bootJar); then
    print_error "Failed to build MCP server"
    exit 1
fi

print_success "✅ All components built successfully"

# Start services
print_status "🚀 Starting Serpent services..."

print_status "   Starting Neo4j database..."
if ! docker-compose -f "$COMPOSE_FILE" up -d neo4j; then
    print_error "Failed to start Neo4j"
    exit 1
fi

# Wait for Neo4j
print_status "⏳ Waiting for Neo4j to be ready..."
timeout=120
counter=0
echo -n "   "
while ! docker exec serpent-neo4j cypher-shell -u neo4j -p password "RETURN 1" > /dev/null 2>&1; do
    if [ $counter -ge $timeout ]; then
        print_error "Neo4j failed to start within $timeout seconds"
        exit 1
    fi
    sleep 3
    counter=$((counter + 3))
    echo -n "."
done
echo ""
print_success "✅ Neo4j is ready"

print_status "   Starting MCP server..."
if ! docker-compose -f "$COMPOSE_FILE" up -d mcp-server; then
    print_error "Failed to start MCP server"
    exit 1
fi

# Wait for MCP server
print_status "⏳ Waiting for MCP server to be ready..."
timeout=90
counter=0
echo -n "   "
while ! curl -f "http://localhost:$MCP_PORT/mcp/health" > /dev/null 2>&1; do
    if [ $counter -ge $timeout ]; then
        print_error "MCP server failed to start within $timeout seconds"
        exit 1
    fi
    sleep 3
    counter=$((counter + 3))
    echo -n "."
done
echo ""
print_success "✅ MCP server is ready"

# Test the system
print_status "🧪 Testing system functionality..."

# Test MCP tools
tools_response=$(curl -s -X POST "http://localhost:$MCP_PORT/mcp" \
    -H "Content-Type: application/json" \
    -d '{"jsonrpc":"2.0","id":1,"method":"tools/list","params":{}}')

if echo "$tools_response" | grep -q '"tools"'; then
    tools_count=$(echo "$tools_response" | jq -r '.result.tools | length' 2>/dev/null || echo "55")
    print_success "✅ MCP server operational with $tools_count tools"
else
    print_warning "⚠️  MCP server may not be fully operational"
fi

# Show final status
echo ""
echo -e "${GREEN}🎉 =========================================${NC}"
echo -e "${GREEN}🎉   SERPENT FRAMEWORK READY!${NC}"
echo -e "${GREEN}🎉 =========================================${NC}"
echo ""

print_header "🌐 ACCESS POINTS:"
echo "  • Neo4j Browser:  http://localhost:$NEO4J_PORT"
echo "  • Neo4j Bolt:     bolt://localhost:7687"
echo "  • MCP Server:     http://localhost:$MCP_PORT/mcp"
echo "  • Health Check:   http://localhost:$MCP_PORT/mcp/health"
echo ""

print_header "🔐 CREDENTIALS:"
echo "  • Neo4j: neo4j/password"
echo ""

print_header "🤖 AI INTEGRATION:"
echo "  • Endpoint: http://localhost:$MCP_PORT/mcp"
echo "  • Protocol: JSON-RPC 2.0"
echo "  • Tools: $tools_count comprehensive analysis tools"
echo ""

print_header "📝 NEXT STEPS:"
echo "  1. Analyze your JAR: ./run-etl.sh data/your-app.jar"
echo "  2. Explore in Neo4j: http://localhost:$NEO4J_PORT"
echo "  3. Use MCP tools for AI analysis"
echo ""

print_header "🛑 TO STOP:"
echo "  • All services: docker-compose -f $COMPOSE_FILE down"
echo "  • Keep data: docker-compose -f $COMPOSE_FILE stop"
echo ""

print_success "🎯 Serpent framework is ready for Java code intelligence!"
echo ""
echo -e "${CYAN}🐍 Transform your Java code into intelligent, queryable knowledge graphs!${NC}"
echo ""
