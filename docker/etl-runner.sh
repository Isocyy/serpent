#!/bin/bash

# ETL Runner script for processing Java artifacts

set -e

# Default values
ARTIFACT_PATH=""
GAV=""
NEO4J_URI="bolt://localhost:7687"
NEO4J_USERNAME="neo4j"
NEO4J_PASSWORD="${NEO4J_PASSWORD:-etlpassword}"
CLEAR_DB="false"
SHOW_STATS="true"

# Function to show usage
show_usage() {
    echo "Usage: $0 [OPTIONS] <artifact-path>"
    echo ""
    echo "Process Java artifacts with the ETL pipeline"
    echo ""
    echo "Arguments:"
    echo "  artifact-path    Path to JAR file or directory with .class files"
    echo ""
    echo "Options:"
    echo "  -g, --gav GAV           GAV coordinates (groupId:artifactId:version)"
    echo "  -c, --clear             Clear database before loading"
    echo "  -n, --no-stats          Don't show statistics after loading"
    echo "  -u, --uri URI           Neo4j URI (default: bolt://localhost:7687)"
    echo "  -p, --password PASS     Neo4j password (default: etlpassword)"
    echo "  -h, --help              Show this help"
    echo ""
    echo "Examples:"
    echo "  $0 /data/myapp.jar"
    echo "  $0 -g com.example:myapp:1.0 -c /data/classes/"
    echo "  $0 --clear --gav org.springframework:spring-core:5.3.21 spring-core.jar"
}

# Parse command line arguments
while [[ $# -gt 0 ]]; do
    case $1 in
        -g|--gav)
            GAV="$2"
            shift 2
            ;;
        -c|--clear)
            CLEAR_DB="true"
            shift
            ;;
        -n|--no-stats)
            SHOW_STATS="false"
            shift
            ;;
        -u|--uri)
            NEO4J_URI="$2"
            shift 2
            ;;
        -p|--password)
            NEO4J_PASSWORD="$2"
            shift 2
            ;;
        -h|--help)
            show_usage
            exit 0
            ;;
        -*)
            echo "Unknown option: $1"
            show_usage
            exit 1
            ;;
        *)
            if [ -z "$ARTIFACT_PATH" ]; then
                ARTIFACT_PATH="$1"
            else
                echo "Multiple artifact paths specified"
                show_usage
                exit 1
            fi
            shift
            ;;
    esac
done

# Validate required arguments
if [ -z "$ARTIFACT_PATH" ]; then
    echo "❌ Error: Artifact path is required"
    show_usage
    exit 1
fi

if [ ! -e "$ARTIFACT_PATH" ]; then
    echo "❌ Error: Artifact path does not exist: $ARTIFACT_PATH"
    exit 1
fi

# Derive GAV if not provided
if [ -z "$GAV" ]; then
    filename=$(basename "$ARTIFACT_PATH")
    if [[ "$filename" == *.jar ]]; then
        name="${filename%.jar}"
    else
        name="$filename"
    fi
    GAV="unknown:$name:1.0"
    echo "ℹ️  GAV not specified, using: $GAV"
fi

# Build ETL command
ETL_CMD="java -jar /app/etl.jar"
ETL_CMD="$ETL_CMD --artifact '$ARTIFACT_PATH'"
ETL_CMD="$ETL_CMD --gav '$GAV'"
ETL_CMD="$ETL_CMD --neo4j-uri '$NEO4J_URI'"
ETL_CMD="$ETL_CMD --neo4j-username '$NEO4J_USERNAME'"
ETL_CMD="$ETL_CMD --neo4j-password '$NEO4J_PASSWORD'"

if [ "$CLEAR_DB" = "true" ]; then
    ETL_CMD="$ETL_CMD --clear"
fi

if [ "$SHOW_STATS" = "true" ]; then
    ETL_CMD="$ETL_CMD --stats"
fi

# Run ETL
echo "🚀 Starting Java-to-Graph ETL..."
echo "📦 Artifact: $ARTIFACT_PATH"
echo "🏷️  GAV: $GAV"
echo "🗄️  Neo4j: $NEO4J_URI"
echo ""

eval $ETL_CMD

echo ""
echo "✅ ETL completed successfully!"
echo "🌐 View results at: http://localhost:7474"
