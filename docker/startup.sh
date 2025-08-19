#!/bin/bash

# Startup script for Java-to-Graph ETL container with embedded Neo4j

set -e

echo "🚀 Starting Java-to-Graph ETL Container..."
echo "📅 $(date)"

# Set Neo4j environment variables
export NEO4J_HOME=/opt/neo4j
export NEO4J_DATA=/data
export NEO4J_LOGS=/logs
export JAVA_HOME=/usr/local/openjdk-11

# Initialize Neo4j data directory if it doesn't exist
if [ ! -d "${NEO4J_DATA}/databases" ]; then
    echo "📁 Initializing Neo4j data directory..."
    mkdir -p ${NEO4J_DATA}/databases
    mkdir -p ${NEO4J_DATA}/transactions
    mkdir -p ${NEO4J_LOGS}
fi

# Set initial password if not already set
if [ ! -f "${NEO4J_DATA}/dbms/auth" ]; then
    echo "🔐 Setting initial Neo4j password..."
    ${NEO4J_HOME}/bin/neo4j-admin set-initial-password ${NEO4J_PASSWORD:-etlpassword}
fi

# Start Neo4j in background
echo "🗄️ Starting Neo4j database..."
${NEO4J_HOME}/bin/neo4j start

# Wait for Neo4j to be ready
echo "⏳ Waiting for Neo4j to be ready..."
timeout=60
counter=0
while ! curl -s http://localhost:7474/db/data/ > /dev/null; do
    sleep 2
    counter=$((counter + 2))
    if [ $counter -ge $timeout ]; then
        echo "❌ Neo4j failed to start within $timeout seconds"
        exit 1
    fi
    echo "   ... waiting ($counter/$timeout seconds)"
done

echo "✅ Neo4j is ready!"
echo "🌐 Neo4j Browser: http://localhost:7474"
echo "🔌 Bolt endpoint: bolt://localhost:7687"
echo "👤 Username: neo4j"
echo "🔑 Password: ${NEO4J_PASSWORD:-etlpassword}"

# Display ETL usage information
echo ""
echo "📊 Java-to-Graph ETL is ready!"
echo "To run ETL on an artifact:"
echo "  docker exec <container> /app/etl-runner.sh /path/to/artifact.jar"
echo ""
echo "Or run manually:"
echo "  docker exec <container> java -jar /app/etl.jar --help"
echo ""

# Keep container running and show logs
echo "📋 Monitoring Neo4j logs (Ctrl+C to stop)..."
tail -f ${NEO4J_LOGS}/neo4j.log
