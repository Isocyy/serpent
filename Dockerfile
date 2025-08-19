# Multi-stage Docker build for Java-to-Graph ETL with embedded Neo4j
FROM gradle:7.6-jdk11 AS builder

# Copy source code and build
WORKDIR /app
COPY . .
RUN gradle clean build -x test

# Production image with Neo4j and our ETL
FROM openjdk:11-jre-slim

# Install required packages
RUN apt-get update && apt-get install -y \
    wget \
    curl \
    procps \
    && rm -rf /var/lib/apt/lists/*

# Create app user
RUN useradd -m -s /bin/bash etluser

# Install Neo4j
ENV NEO4J_VERSION=4.4.28
ENV NEO4J_HOME=/opt/neo4j
ENV NEO4J_DATA=/data
ENV NEO4J_LOGS=/logs

RUN wget -O neo4j.tar.gz "https://dist.neo4j.org/neo4j-community-${NEO4J_VERSION}-unix.tar.gz" \
    && tar -xzf neo4j.tar.gz \
    && mv neo4j-community-${NEO4J_VERSION} ${NEO4J_HOME} \
    && rm neo4j.tar.gz

# Create directories and set permissions
RUN mkdir -p ${NEO4J_DATA} ${NEO4J_LOGS} /app \
    && chown -R etluser:etluser ${NEO4J_HOME} ${NEO4J_DATA} ${NEO4J_LOGS} /app

# Copy our ETL JAR
COPY --from=builder /app/build/libs/Serpent-1.0-SNAPSHOT.jar /app/etl.jar

# Copy configuration and startup scripts
COPY docker/neo4j.conf ${NEO4J_HOME}/conf/
COPY docker/startup.sh /app/
COPY docker/etl-runner.sh /app/

# Make scripts executable
RUN chmod +x /app/startup.sh /app/etl-runner.sh

# Switch to app user
USER etluser

# Expose Neo4j ports
EXPOSE 7474 7687

# Set working directory
WORKDIR /app

# Health check
HEALTHCHECK --interval=30s --timeout=10s --start-period=60s --retries=3 \
    CMD curl -f http://localhost:7474/db/data/ || exit 1

# Default command starts Neo4j and keeps container running
CMD ["/app/startup.sh"]
