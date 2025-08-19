# Java-to-Graph ETL Pipeline

A comprehensive ETL pipeline that extracts Java bytecode from compiled artifacts (JARs or class directories), analyzes the code structure using Soot framework, and loads the semantic graph into Neo4j database.

## Overview

This ETL pipeline serves as a bridge between Java bytecode and graph databases, enabling:
- **Code Intelligence**: Complete understanding of class hierarchies, method calls, and control flow
- **Dependency Analysis**: Track static vs instance calls, inheritance relationships
- **Test Generation**: Foundation for automated test generation tools
- **Impact Analysis**: Understand code changes and their effects

## Features

- **Complete Bytecode Analysis**: Uses Soot framework for comprehensive bytecode parsing
- **Rich Graph Schema**: Models classes, methods, fields, branch points, call sites, and relationships
- **Neo4j Integration**: Efficient loading with constraints, indexes, and batch processing
- **CLI Interface**: Easy-to-use command-line tool
- **Comprehensive Testing**: Full test suite with TestContainers for Neo4j integration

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
