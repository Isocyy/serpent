#!/bin/bash

# Serpent ETL Runner Script
# Usage: ./run-etl.sh <jar-file> [gav-coordinates]

set -e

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

# Check if jar file is provided
if [ $# -lt 1 ]; then
    print_error "Usage: $0 <jar-file> [gav-coordinates]"
    print_error "Example: $0 data/taskservice-0.0.1-SNAPSHOT.jar com.example:taskservice:0.0.1-SNAPSHOT"
    exit 1
fi

JAR_FILE="$1"
GAV="${2:-com.example:$(basename "$JAR_FILE" .jar):1.0.0}"

# Check if jar file exists
if [ ! -f "$JAR_FILE" ]; then
    print_error "JAR file not found: $JAR_FILE"
    exit 1
fi

print_status "Starting Serpent ETL Pipeline"
print_status "JAR File: $JAR_FILE"
print_status "GAV: $GAV"

# Step 1: Build MCP server
print_status "Building MCP server..."
cd mcp-server
./gradlew bootJar
cd ..

# Step 2: Start Docker services
print_status "Starting Docker services (Neo4j + MCP Server)..."
docker-compose -f docker-compose-mcp.yml up -d

# Step 3: Wait for Neo4j to be ready
print_status "Waiting for Neo4j to be ready..."
timeout=60
counter=0
while ! docker exec serpent-neo4j cypher-shell -u neo4j -p password "RETURN 1" > /dev/null 2>&1; do
    if [ $counter -ge $timeout ]; then
        print_error "Neo4j failed to start within $timeout seconds"
        exit 1
    fi
    sleep 2
    counter=$((counter + 2))
    echo -n "."
done
echo ""
print_success "Neo4j is ready!"

# Step 4: Build ETL JAR if needed
if [ ! -f "build/libs/Serpent-1.0-SNAPSHOT.jar" ]; then
    print_status "Building ETL JAR..."
    ./gradlew build -x test
fi

# Step 5: Run ETL
print_status "Running ETL analysis on $JAR_FILE..."
java -jar build/libs/Serpent-1.0-SNAPSHOT.jar \
    --artifact "$JAR_FILE" \
    --gav "$GAV" \
    --neo4j-uri "bolt://localhost:7687" \
    --neo4j-username "neo4j" \
    --neo4j-password "password" \
    --clear \
    --stats

if [ $? -eq 0 ]; then
    print_success "ETL completed successfully!"
else
    print_error "ETL failed!"
    exit 1
fi

# Step 6: Wait for MCP server to be ready
print_status "Waiting for MCP server to be ready..."
timeout=60
counter=0
while ! curl -f http://localhost:8080/mcp/health > /dev/null 2>&1; do
    if [ $counter -ge $timeout ]; then
        print_error "MCP server failed to start within $timeout seconds"
        exit 1
    fi
    sleep 2
    counter=$((counter + 2))
    echo -n "."
done
echo ""
print_success "MCP server is ready!"

# Step 7: Test MCP server
print_status "Testing MCP server..."
response=$(curl -s -X POST http://localhost:8080/mcp \
    -H "Content-Type: application/json" \
    -d '{
        "jsonrpc": "2.0",
        "id": 1,
        "method": "tools/list",
        "params": {}
    }')

if echo "$response" | grep -q '"tools"'; then
    print_success "MCP server is working correctly!"
else
    print_warning "MCP server may not be working properly"
fi

# Step 8: Show summary
echo ""
echo "========================================="
print_success "SERPENT SETUP COMPLETE!"
echo "========================================="
echo ""
print_status "Services running:"
echo "  • Neo4j Browser: http://localhost:7474"
echo "  • Neo4j Bolt: bolt://localhost:7687"
echo "  • MCP Server: http://localhost:8080/mcp"
echo ""
print_status "Credentials:"
echo "  • Neo4j: neo4j/password"
echo ""
print_status "MCP Endpoint for AI Agents:"
echo "  • URL: http://localhost:8080/mcp"
echo "  • Protocol: JSON-RPC 2.0"
echo "  • Available Tools: 14"
echo ""
print_status "Quick test commands:"
echo "  • Health check: curl http://localhost:8080/mcp/health"
echo "  • List tools: curl -X POST http://localhost:8080/mcp -H 'Content-Type: application/json' -d '{\"jsonrpc\":\"2.0\",\"id\":1,\"method\":\"tools/list\",\"params\":{}}'"
echo ""
print_status "To stop services: docker-compose -f docker-compose-mcp.yml down"
echo ""
print_success "Ready for AI agents!"
