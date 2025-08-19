# Java-to-Graph ETL - Containerized Solution

This directory contains Docker configuration for packaging both Neo4j and the Java-to-Graph ETL pipeline into a single, self-contained container.

## 🏗️ Architecture

```
┌─────────────────────────────────────────┐
│           Docker Container             │
├─────────────────────────────────────────┤
│  ┌─────────────┐  ┌─────────────────┐   │
│  │   Neo4j     │  │  ETL Pipeline   │   │
│  │  Database   │  │   (Java JAR)    │   │
│  │             │  │                 │   │
│  │ Port: 7474  │  │  Soot Analysis  │   │
│  │ Port: 7687  │  │  Graph Builder  │   │
│  └─────────────┘  │  Neo4j Loader   │   │
│                   └─────────────────┘   │
├─────────────────────────────────────────┤
│         Shared File System             │
│  /data (input) | /output (results)     │
└─────────────────────────────────────────┘
```

## 🚀 Quick Start

### Build and Run with Docker Compose

```bash
# Build and start the container
docker-compose up -d

# Check status
docker-compose ps

# View logs
docker-compose logs -f
```

### Build and Run with Docker

```bash
# Build the image
docker build -t java-to-graph-etl .

# Run the container
docker run -d \
  --name java-to-graph-etl \
  -p 7474:7474 \
  -p 7687:7687 \
  -v $(pwd)/data:/data:ro \
  -e NEO4J_PASSWORD=etlpassword \
  java-to-graph-etl
```

## 📊 Processing Artifacts

### Using the ETL Runner Script

```bash
# Process a JAR file
docker exec java-to-graph-etl /app/etl-runner.sh /data/myapp.jar

# Process with custom GAV
docker exec java-to-graph-etl /app/etl-runner.sh \
  --gav com.example:myapp:1.0 \
  --clear \
  /data/myapp.jar

# Process a directory of classes
docker exec java-to-graph-etl /app/etl-runner.sh \
  --gav org.springframework:spring-core:5.3.21 \
  /data/spring-classes/
```

### Using the ETL JAR Directly

```bash
# Run ETL with full options
docker exec java-to-graph-etl java -jar /app/etl.jar \
  --artifact /data/myapp.jar \
  --gav com.example:myapp:1.0 \
  --neo4j-uri bolt://localhost:7687 \
  --neo4j-username neo4j \
  --neo4j-password etlpassword \
  --clear \
  --stats
```

## 🔧 Configuration

### Environment Variables

| Variable | Default | Description |
|----------|---------|-------------|
| `NEO4J_PASSWORD` | `etlpassword` | Neo4j database password |
| `JAVA_OPTS` | `-Xmx2g` | JVM options for ETL process |

### Volume Mounts

| Host Path | Container Path | Purpose |
|-----------|----------------|---------|
| `./data` | `/data` | Input artifacts (JARs, class dirs) |
| `./output` | `/output` | Output reports and exports |
| `neo4j_data` | `/data` | Neo4j database persistence |
| `neo4j_logs` | `/logs` | Neo4j logs |

### Ports

| Port | Service | Description |
|------|---------|-------------|
| `7474` | Neo4j HTTP | Web browser interface |
| `7687` | Neo4j Bolt | Database connection |

## 🌐 Accessing Services

### Neo4j Browser
- **URL**: http://localhost:7474
- **Username**: `neo4j`
- **Password**: `etlpassword` (or custom via `NEO4J_PASSWORD`)

### Example Queries

```cypher
// View all artifacts
MATCH (a:Artifact) RETURN a.gav, a.version

// Count nodes by type
MATCH (n) RETURN labels(n)[0] as nodeType, count(n) as count

// Find inheritance relationships
MATCH (c1:Class)-[:EXTENDS]->(c2:Class) 
RETURN c1.fqn, c2.fqn LIMIT 10

// Analyze method calls
MATCH (m1:Method)-[r:CALLS_STATIC|CALLS_INSTANCE]->(m2:Method)
RETURN type(r) as callType, count(r) as count
```

## 🛠️ Development

### Building Locally

```bash
# Build with custom tag
docker build -t my-etl:latest .

# Build with build args
docker build \
  --build-arg NEO4J_VERSION=4.4.28 \
  -t java-to-graph-etl:custom .
```

### Debugging

```bash
# Access container shell
docker exec -it java-to-graph-etl bash

# Check Neo4j status
docker exec java-to-graph-etl /opt/neo4j/bin/neo4j status

# View Neo4j logs
docker exec java-to-graph-etl tail -f /logs/neo4j.log

# Test ETL manually
docker exec java-to-graph-etl java -jar /app/etl.jar --help
```

## 📈 Performance Tuning

### Memory Settings

For large artifacts, adjust memory settings:

```yaml
# docker-compose.yml
environment:
  - JAVA_OPTS=-Xmx4g -XX:+UseG1GC
  - NEO4J_dbms_memory_heap_max__size=2G
  - NEO4J_dbms_memory_pagecache_size=1G
```

### Processing Large JARs

```bash
# Increase timeout for large artifacts
docker exec java-to-graph-etl timeout 3600 java -Xmx4g -jar /app/etl.jar \
  --artifact /data/large-app.jar \
  --gav com.enterprise:large-app:1.0
```

## 🔒 Security

### Production Deployment

1. **Change default password**:
   ```bash
   docker run -e NEO4J_PASSWORD=secure_password ...
   ```

2. **Use secrets management**:
   ```yaml
   # docker-compose.yml
   secrets:
     - neo4j_password
   ```

3. **Network isolation**:
   ```yaml
   # Only expose necessary ports
   ports:
     - "127.0.0.1:7474:7474"
   ```

## 🚨 Troubleshooting

### Common Issues

1. **Container won't start**:
   ```bash
   docker logs java-to-graph-etl
   ```

2. **Neo4j connection refused**:
   ```bash
   # Check if Neo4j is ready
   docker exec java-to-graph-etl curl http://localhost:7474/db/data/
   ```

3. **Out of memory**:
   ```bash
   # Increase container memory
   docker run --memory=4g ...
   ```

4. **Permission denied**:
   ```bash
   # Check volume permissions
   chmod 755 ./data
   ```

## 📋 Maintenance

### Backup Neo4j Data

```bash
# Create backup
docker exec java-to-graph-etl /opt/neo4j/bin/neo4j-admin dump \
  --database=neo4j --to=/output/backup.dump

# Restore backup
docker exec java-to-graph-etl /opt/neo4j/bin/neo4j-admin load \
  --from=/data/backup.dump --database=neo4j --force
```

### Update Container

```bash
# Pull latest changes and rebuild
git pull
docker-compose down
docker-compose build --no-cache
docker-compose up -d
```
