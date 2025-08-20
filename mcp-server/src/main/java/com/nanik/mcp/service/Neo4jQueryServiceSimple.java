package com.nanik.mcp.service;

import org.neo4j.driver.Driver;
import org.neo4j.driver.Record;
import org.neo4j.driver.Result;
import org.neo4j.driver.Session;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Simple Neo4j query service for MCP
 */
@Service
public class Neo4jQueryServiceSimple {
    
    private static final Logger logger = LoggerFactory.getLogger(Neo4jQueryServiceSimple.class);
    
    @Autowired
    private Driver neo4jDriver;
    
    private List<Map<String, Object>> executeQuery(String cypher, Map<String, Object> params) {
        try (Session session = neo4jDriver.session()) {
            Result result = session.run(cypher, params);
            List<Map<String, Object>> records = new ArrayList<>();
            
            while (result.hasNext()) {
                Record record = result.next();
                Map<String, Object> map = new HashMap<>();
                record.keys().forEach(key -> {
                    Object value = record.get(key).asObject();
                    map.put(key, value);
                });
                records.add(map);
            }
            
            return records;
        } catch (Exception e) {
            logger.error("Error executing query: {}", e.getMessage(), e);
            return new ArrayList<>();
        }
    }
    
    public List<Map<String, Object>> findClassInfo(String className) {
        logger.info("Finding class info for: {}", className);
        
        String cypher = "MATCH (c:Class) " +
                       "WHERE c.fqn CONTAINS $className " +
                       "RETURN c.fqn as fqn, c.type as type, c.packageName as packageName " +
                       "ORDER BY c.fqn LIMIT 20";
            
        return executeQuery(cypher, Map.of("className", className));
    }
    
    public List<Map<String, Object>> findMethodInfo(String className) {
        logger.info("Finding method info for class: {}", className);
        
        String cypher = "MATCH (c:Class)-[:DECLARES]->(m:Method) " +
                       "WHERE c.fqn CONTAINS $className " +
                       "RETURN m.name as name, m.signature as signature, m.returnType as returnType " +
                       "ORDER BY m.name LIMIT 20";
            
        return executeQuery(cypher, Map.of("className", className));
    }
    
    public List<Map<String, Object>> findMethodCalls(String methodSignature) {
        logger.info("Finding method calls for: {}", methodSignature);
        
        String cypher = "MATCH (m1:Method)-[r:CALLS_STATIC|CALLS_INSTANCE|CALLS_CONSTRUCTOR]->(m2:Method) " +
                       "WHERE m1.signature CONTAINS $methodSignature " +
                       "RETURN type(r) as callType, m2.signature as targetMethod, m2.declaringClass as targetClass " +
                       "ORDER BY m2.signature LIMIT 20";
            
        return executeQuery(cypher, Map.of("methodSignature", methodSignature));
    }
    
    public List<Map<String, Object>> getArtifactStats() {
        logger.info("Getting artifact statistics");

        // Fixed query to avoid Cartesian product by using separate queries
        String cypher = "MATCH (a:Artifact) " +
                       "RETURN a.gav as artifact, " +
                       "       size([(c:Class) | c]) as totalClasses, " +
                       "       size([(m:Method) | m]) as totalMethods, " +
                       "       size([(f:Field) | f]) as totalFields";

        return executeQuery(cypher, Map.of());
    }
    
    public List<Map<String, Object>> searchByName(String searchTerm) {
        logger.info("Searching by name: {}", searchTerm);

        String cypher = "MATCH (c:Class) WHERE c.fqn CONTAINS $searchTerm " +
                       "RETURN 'class' as type, c.fqn as name, c.packageName as location " +
                       "UNION " +
                       "MATCH (m:Method) WHERE m.name CONTAINS $searchTerm " +
                       "RETURN 'method' as type, m.signature as name, m.declaringClass as location " +
                       "ORDER BY type, name LIMIT 20";

        return executeQuery(cypher, Map.of("searchTerm", searchTerm));
    }

    // ===== PHASE 1 - BASIC LISTING APIs =====

    public List<Map<String, Object>> listArtifacts() {
        logger.info("Listing all artifacts");

        String cypher = "MATCH (a:Artifact) " +
                       "RETURN a.gav as gav, a.version as version, a.groupId as groupId, " +
                       "       a.artifactId as artifactId, a.buildTime as buildTime, " +
                       "       a.size as size " +
                       "ORDER BY a.gav LIMIT 50";

        return executeQuery(cypher, Map.of());
    }

    public List<Map<String, Object>> listClasses(Map<String, Object> filters) {
        logger.info("Listing classes with filters: {}", filters);

        StringBuilder cypher = new StringBuilder("MATCH (c:Class) ");
        Map<String, Object> params = new HashMap<>();

        // Add filters
        List<String> conditions = new ArrayList<>();

        if (filters.containsKey("artifact")) {
            conditions.add("c.artifact = $artifact");
            params.put("artifact", filters.get("artifact"));
        }

        if (filters.containsKey("package")) {
            conditions.add("c.packageName CONTAINS $package");
            params.put("package", filters.get("package"));
        }

        if (filters.containsKey("type")) {
            conditions.add("c.type = $type");
            params.put("type", filters.get("type"));
        }

        if (!conditions.isEmpty()) {
            cypher.append("WHERE ").append(String.join(" AND ", conditions)).append(" ");
        }

        cypher.append("RETURN c.fqn as fqn, c.type as type, c.packageName as packageName, ")
              .append("       c.modifiers as modifiers, c.isAbstract as isAbstract, ")
              .append("       c.isInterface as isInterface, c.artifact as artifact ")
              .append("ORDER BY c.fqn LIMIT 100");

        return executeQuery(cypher.toString(), params);
    }

    public List<Map<String, Object>> listMethods(Map<String, Object> filters) {
        logger.info("Listing methods with filters: {}", filters);

        StringBuilder cypher = new StringBuilder("MATCH (c:Class)-[:DECLARES]->(m:Method) ");
        Map<String, Object> params = new HashMap<>();

        // Add filters
        List<String> conditions = new ArrayList<>();

        if (filters.containsKey("class_name")) {
            conditions.add("c.fqn CONTAINS $className");
            params.put("className", filters.get("class_name"));
        }

        if (filters.containsKey("is_static")) {
            conditions.add("m.isStatic = $isStatic");
            params.put("isStatic", filters.get("is_static"));
        }

        if (filters.containsKey("visibility")) {
            String visibility = filters.get("visibility").toString();
            switch (visibility.toLowerCase()) {
                case "public":
                    conditions.add("m.isPublic = true");
                    break;
                case "private":
                    conditions.add("m.isPrivate = true");
                    break;
                case "protected":
                    conditions.add("m.isProtected = true");
                    break;
            }
        }

        if (!conditions.isEmpty()) {
            cypher.append("WHERE ").append(String.join(" AND ", conditions)).append(" ");
        }

        cypher.append("RETURN m.name as name, m.signature as signature, m.returnType as returnType, ")
              .append("       m.modifiers as modifiers, m.isStatic as isStatic, ")
              .append("       m.isPublic as isPublic, m.isPrivate as isPrivate, ")
              .append("       m.isProtected as isProtected, c.fqn as declaringClass ")
              .append("ORDER BY c.fqn, m.name LIMIT 100");

        return executeQuery(cypher.toString(), params);
    }

    public List<Map<String, Object>> listFields(Map<String, Object> filters) {
        logger.info("Listing fields with filters: {}", filters);

        StringBuilder cypher = new StringBuilder("MATCH (c:Class)-[:DECLARES]->(f:Field) ");
        Map<String, Object> params = new HashMap<>();

        // Add filters
        List<String> conditions = new ArrayList<>();

        if (filters.containsKey("class_name")) {
            conditions.add("c.fqn CONTAINS $className");
            params.put("className", filters.get("class_name"));
        }

        if (filters.containsKey("is_static")) {
            conditions.add("f.isStatic = $isStatic");
            params.put("isStatic", filters.get("is_static"));
        }

        if (filters.containsKey("type")) {
            conditions.add("f.type CONTAINS $fieldType");
            params.put("fieldType", filters.get("type"));
        }

        if (!conditions.isEmpty()) {
            cypher.append("WHERE ").append(String.join(" AND ", conditions)).append(" ");
        }

        cypher.append("RETURN f.name as name, f.type as type, f.modifiers as modifiers, ")
              .append("       f.isStatic as isStatic, f.isFinal as isFinal, ")
              .append("       f.isPublic as isPublic, f.isPrivate as isPrivate, ")
              .append("       f.defaultValue as defaultValue, c.fqn as declaringClass ")
              .append("ORDER BY c.fqn, f.name LIMIT 100");

        return executeQuery(cypher.toString(), params);
    }

    // ===== PHASE 1 - ANNOTATION APIs =====

    public List<Map<String, Object>> getClassAnnotations(String className) {
        logger.info("Getting annotations for class: {}", className);

        String cypher = "MATCH (c:Class)-[:HAS_ANNOTATION]->(a:Annotation) " +
                       "WHERE c.fqn CONTAINS $className " +
                       "RETURN a.name as name, a.type as type, a.values as values, " +
                       "       c.fqn as targetClass " +
                       "ORDER BY a.name LIMIT 50";

        return executeQuery(cypher, Map.of("className", className));
    }

    public List<Map<String, Object>> findClassesByAnnotation(String annotationName) {
        logger.info("Finding classes with annotation: {}", annotationName);

        String cypher = "MATCH (c:Class)-[:HAS_ANNOTATION]->(a:Annotation) " +
                       "WHERE a.name CONTAINS $annotationName " +
                       "RETURN c.fqn as fqn, c.type as type, c.packageName as packageName, " +
                       "       c.modifiers as modifiers, a.name as annotationName " +
                       "ORDER BY c.fqn LIMIT 100";

        return executeQuery(cypher, Map.of("annotationName", annotationName));
    }

    public List<Map<String, Object>> findAnnotations() {
        logger.info("Finding all annotations");

        String cypher = "MATCH (a:Annotation) " +
                       "RETURN DISTINCT a.name as name, a.type as type, " +
                       "       count(*) as usageCount " +
                       "ORDER BY usageCount DESC, a.name LIMIT 100";

        return executeQuery(cypher, Map.of());
    }

    // ===== PHASE 1 - RESOURCE & UTILITY APIs =====

    public List<Map<String, Object>> findResources() {
        logger.info("Finding all resources");

        String cypher = "MATCH (r:Resource) " +
                       "RETURN r.name as name, r.path as path, r.type as type, " +
                       "       r.size as size " +
                       "ORDER BY r.name LIMIT 100";

        return executeQuery(cypher, Map.of());
    }

    public List<Map<String, Object>> findTopLevelClasses() {
        logger.info("Finding top level classes (no children)");

        String cypher = "MATCH (c:Class) " +
                       "WHERE NOT (c)<-[:EXTENDS]-() AND NOT (c)<-[:IMPLEMENTS]-() " +
                       "RETURN c.fqn as fqn, c.type as type, c.packageName as packageName, " +
                       "       c.modifiers as modifiers " +
                       "ORDER BY c.fqn LIMIT 100";

        return executeQuery(cypher, Map.of());
    }

    // ===== PHASE 1 - STATS APIs =====

    public List<Map<String, Object>> getClassStats(String className) {
        logger.info("Getting stats for class: {}", className);

        String cypher = "MATCH (c:Class) " +
                       "WHERE c.fqn CONTAINS $className " +
                       "OPTIONAL MATCH (c)-[:DECLARES]->(m:Method) " +
                       "OPTIONAL MATCH (c)-[:DECLARES]->(f:Field) " +
                       "RETURN c.fqn as className, " +
                       "       count(DISTINCT m) as methodCount, " +
                       "       count(DISTINCT f) as fieldCount, " +
                       "       c.linesOfCode as linesOfCode, " +
                       "       c.size as size " +
                       "ORDER BY c.fqn";

        return executeQuery(cypher, Map.of("className", className));
    }

    public List<Map<String, Object>> getMethodStats(String methodSignature) {
        logger.info("Getting stats for method: {}", methodSignature);

        String cypher = "MATCH (m:Method) " +
                       "WHERE m.signature CONTAINS $methodSignature " +
                       "OPTIONAL MATCH (m)-[:CALLS*]->(called:Method) " +
                       "OPTIONAL MATCH (m)-[:THROWS]->(e:Exception) " +
                       "RETURN m.signature as signature, " +
                       "       m.linesOfCode as linesOfCode, " +
                       "       m.parameterCount as parameterCount, " +
                       "       m.cyclomaticComplexity as cyclomaticComplexity, " +
                       "       count(DISTINCT called) as callsCount, " +
                       "       count(DISTINCT e) as exceptionsCount " +
                       "ORDER BY m.signature";

        return executeQuery(cypher, Map.of("methodSignature", methodSignature));
    }

    // ===== PHASE 1 - UTILITY APIs =====

    public List<Map<String, Object>> addManualTag(String nodeId, String tag) {
        logger.info("Adding manual tag '{}' to node: {}", tag, nodeId);

        String cypher = "MATCH (n) " +
                       "WHERE id(n) = $nodeId " +
                       "SET n.manualTags = CASE " +
                       "  WHEN n.manualTags IS NULL THEN [$tag] " +
                       "  ELSE n.manualTags + $tag " +
                       "END " +
                       "RETURN n.fqn as nodeId, n.manualTags as tags";

        return executeQuery(cypher, Map.of("nodeId", Long.parseLong(nodeId), "tag", tag));
    }

    public List<Map<String, Object>> annotateNode(String nodeId, String annotation) {
        logger.info("Adding annotation '{}' to node: {}", annotation, nodeId);

        String cypher = "MATCH (n) " +
                       "WHERE id(n) = $nodeId " +
                       "SET n.customAnnotation = $annotation " +
                       "RETURN n.fqn as nodeId, n.customAnnotation as annotation";

        return executeQuery(cypher, Map.of("nodeId", Long.parseLong(nodeId), "annotation", annotation));
    }

    // ===== PHASE 2 - RELATIONSHIP & HIERARCHY APIs =====

    public List<Map<String, Object>> findImplementations(String interfaceName) {
        logger.info("Finding implementations of interface: {}", interfaceName);

        String cypher = "MATCH (i:Class)-[:IMPLEMENTS]-(c:Class) " +
                       "WHERE i.fqn CONTAINS $interfaceName " +
                       "RETURN c.fqn as implementingClass, c.type as type, " +
                       "       c.packageName as packageName, i.fqn as interfaceName " +
                       "ORDER BY c.fqn LIMIT 100";

        return executeQuery(cypher, Map.of("interfaceName", interfaceName));
    }

    public List<Map<String, Object>> findExtendedClasses(String parentClassName) {
        logger.info("Finding classes extending: {}", parentClassName);

        String cypher = "MATCH (p:Class)<-[:EXTENDS*1..3]-(c:Class) " +
                       "WHERE p.fqn CONTAINS $parentClassName " +
                       "RETURN c.fqn as childClass, c.type as type, " +
                       "       c.packageName as packageName, p.fqn as parentClass " +
                       "ORDER BY c.fqn LIMIT 100";

        return executeQuery(cypher, Map.of("parentClassName", parentClassName));
    }

    public List<Map<String, Object>> findOverriders(String methodSignature) {
        logger.info("Finding methods overriding: {}", methodSignature);

        String cypher = "MATCH (m:Method)<-[:OVERRIDES]-(om:Method) " +
                       "WHERE m.signature CONTAINS $methodSignature " +
                       "RETURN om.signature as overridingMethod, om.declaringClass as declaringClass, " +
                       "       m.signature as overriddenMethod " +
                       "ORDER BY om.signature LIMIT 50";

        return executeQuery(cypher, Map.of("methodSignature", methodSignature));
    }

    public List<Map<String, Object>> findOverridden(String methodSignature) {
        logger.info("Finding method overridden by: {}", methodSignature);

        String cypher = "MATCH (m:Method)-[:OVERRIDES]->(pm:Method) " +
                       "WHERE m.signature CONTAINS $methodSignature " +
                       "RETURN pm.signature as overriddenMethod, pm.declaringClass as declaringClass, " +
                       "       m.signature as overridingMethod " +
                       "ORDER BY pm.signature LIMIT 50";

        return executeQuery(cypher, Map.of("methodSignature", methodSignature));
    }

    // ===== PHASE 2 - CALL GRAPH & USAGE APIs =====

    public List<Map<String, Object>> findCallers(String methodSignature, Map<String, Object> options) {
        logger.info("Finding callers of method: {} with options: {}", methodSignature, options);

        boolean recursive = options.getOrDefault("recursive", false).equals(true);
        int depth = recursive ? 3 : 1;

        String cypher = "MATCH (caller:Method)-[:CALLS*1.." + depth + "]->(m:Method) " +
                       "WHERE m.signature CONTAINS $methodSignature " +
                       "RETURN DISTINCT caller.signature as callerMethod, caller.declaringClass as callerClass, " +
                       "       m.signature as targetMethod " +
                       "ORDER BY caller.signature LIMIT 100";

        return executeQuery(cypher, Map.of("methodSignature", methodSignature));
    }

    public List<Map<String, Object>> findCallees(String methodSignature, Map<String, Object> options) {
        logger.info("Finding callees of method: {} with options: {}", methodSignature, options);

        boolean recursive = options.getOrDefault("recursive", false).equals(true);
        int depth = recursive ? 3 : 1;

        String cypher = "MATCH (m:Method)-[:CALLS*1.." + depth + "]->(callee:Method) " +
                       "WHERE m.signature CONTAINS $methodSignature " +
                       "RETURN DISTINCT callee.signature as calleeMethod, callee.declaringClass as calleeClass, " +
                       "       m.signature as callerMethod " +
                       "ORDER BY callee.signature LIMIT 100";

        return executeQuery(cypher, Map.of("methodSignature", methodSignature));
    }

    public List<Map<String, Object>> findFieldUsages(String fieldName) {
        logger.info("Finding usages of field: {}", fieldName);

        String cypher = "MATCH (m:Method)-[:ACCESSES]->(f:Field) " +
                       "WHERE f.name CONTAINS $fieldName " +
                       "RETURN m.signature as accessingMethod, m.declaringClass as accessingClass, " +
                       "       f.name as fieldName, f.declaringClass as fieldClass " +
                       "ORDER BY m.signature LIMIT 100";

        return executeQuery(cypher, Map.of("fieldName", fieldName));
    }

    public List<Map<String, Object>> findAnnotationTargets(String annotationName) {
        logger.info("Finding targets of annotation: {}", annotationName);

        String cypher = "MATCH (a:Annotation)<-[:HAS_ANNOTATION]-(n) " +
                       "WHERE a.name CONTAINS $annotationName " +
                       "RETURN n.fqn as targetName, labels(n)[0] as targetType, " +
                       "       a.name as annotationName " +
                       "ORDER BY n.fqn LIMIT 100";

        return executeQuery(cypher, Map.of("annotationName", annotationName));
    }

    // ===== PHASE 2 - DEPENDENCY & ANALYSIS APIs =====

    public List<Map<String, Object>> findDependencies(String nodeName, Map<String, Object> options) {
        logger.info("Finding dependencies of: {} with options: {}", nodeName, options);

        int depth = (int) options.getOrDefault("depth", 2);

        String cypher = "MATCH (n)-[:DEPENDS_ON*1.." + depth + "]->(dep) " +
                       "WHERE n.fqn CONTAINS $nodeName " +
                       "RETURN DISTINCT dep.fqn as dependencyName, labels(dep)[0] as dependencyType, " +
                       "       n.fqn as sourceName " +
                       "ORDER BY dep.fqn LIMIT 100";

        return executeQuery(cypher, Map.of("nodeName", nodeName));
    }

    public List<Map<String, Object>> findDependents(String nodeName, Map<String, Object> options) {
        logger.info("Finding dependents of: {} with options: {}", nodeName, options);

        int depth = (int) options.getOrDefault("depth", 2);

        String cypher = "MATCH (dep)<-[:DEPENDS_ON*1.." + depth + "]-(n) " +
                       "WHERE dep.fqn CONTAINS $nodeName " +
                       "RETURN DISTINCT n.fqn as dependentName, labels(n)[0] as dependentType, " +
                       "       dep.fqn as targetName " +
                       "ORDER BY n.fqn LIMIT 100";

        return executeQuery(cypher, Map.of("nodeName", nodeName));
    }

    public List<Map<String, Object>> findClassCallers(String className) {
        logger.info("Finding callers of class: {}", className);

        String cypher = "MATCH (c:Class)<-[:DECLARES]-(m:Method)<-[:CALLS]-(caller:Method) " +
                       "WHERE c.fqn CONTAINS $className " +
                       "RETURN DISTINCT caller.signature as callerMethod, caller.declaringClass as callerClass, " +
                       "       m.signature as targetMethod, c.fqn as targetClass " +
                       "ORDER BY caller.signature LIMIT 100";

        return executeQuery(cypher, Map.of("className", className));
    }

    public List<Map<String, Object>> callGraphForClass(String className) {
        logger.info("Getting call graph for class: {}", className);

        String cypher = "MATCH (c:Class)-[:DECLARES]->(m:Method)-[:CALLS*1..2]->(target:Method) " +
                       "WHERE c.fqn CONTAINS $className " +
                       "RETURN m.signature as sourceMethod, target.signature as targetMethod, " +
                       "       target.declaringClass as targetClass " +
                       "ORDER BY m.signature LIMIT 200";

        return executeQuery(cypher, Map.of("className", className));
    }

    // ===== PHASE 2 - SPECIALIZED SEARCH APIs =====

    public List<Map<String, Object>> findMethodsByAnnotation(String annotationName) {
        logger.info("Finding methods with annotation: {}", annotationName);

        String cypher = "MATCH (m:Method)-[:HAS_ANNOTATION]->(a:Annotation) " +
                       "WHERE a.name CONTAINS $annotationName " +
                       "RETURN m.signature as methodSignature, m.declaringClass as declaringClass, " +
                       "       a.name as annotationName " +
                       "ORDER BY m.signature LIMIT 100";

        return executeQuery(cypher, Map.of("annotationName", annotationName));
    }

    public List<Map<String, Object>> findEntrypoints() {
        logger.info("Finding entry points");

        String cypher = "MATCH (m:Method) " +
                       "WHERE (m.isPublic = true AND m.name = 'main') " +
                       "   OR (m.isPublic = true AND m.declaringClass CONTAINS 'Controller') " +
                       "   OR (m.isPublic = true AND m.declaringClass CONTAINS 'Service') " +
                       "RETURN m.signature as methodSignature, m.declaringClass as declaringClass, " +
                       "       m.name as methodName " +
                       "ORDER BY m.signature LIMIT 100";

        return executeQuery(cypher, Map.of());
    }

    public List<Map<String, Object>> findServicesControllers() {
        logger.info("Finding services and controllers");

        String cypher = "MATCH (c:Class)-[:HAS_ANNOTATION]->(a:Annotation) " +
                       "WHERE a.name IN ['Service', 'RestController', 'Controller', 'Component'] " +
                       "RETURN c.fqn as className, c.type as type, a.name as annotationType " +
                       "ORDER BY c.fqn LIMIT 100";

        return executeQuery(cypher, Map.of());
    }

    public List<Map<String, Object>> findClassesUsingResource(String resourceName) {
        logger.info("Finding classes using resource: {}", resourceName);

        String cypher = "MATCH (c:Class)-[:USES_RESOURCE]->(r:Resource) " +
                       "WHERE r.name CONTAINS $resourceName " +
                       "RETURN c.fqn as className, r.name as resourceName, r.path as resourcePath " +
                       "ORDER BY c.fqn LIMIT 100";

        return executeQuery(cypher, Map.of("resourceName", resourceName));
    }

    // ===== PHASE 3 - ADVANCED CONTROL FLOW APIs =====

    public List<Map<String, Object>> listBranchPoints(String methodSignature) {
        logger.info("Listing branch points for method: {}", methodSignature);

        String cypher = "MATCH (m:Method)-[:HAS_BRANCHPOINT]->(b:BranchPoint) " +
                       "WHERE m.signature CONTAINS $methodSignature " +
                       "RETURN b.type as branchType, b.condition as condition, " +
                       "       b.lineNumber as lineNumber, m.signature as methodSignature " +
                       "ORDER BY b.lineNumber LIMIT 100";

        return executeQuery(cypher, Map.of("methodSignature", methodSignature));
    }

    public List<Map<String, Object>> getMethodControlFlow(String methodSignature) {
        logger.info("Getting control flow for method: {}", methodSignature);

        String cypher = "MATCH (m:Method)-[:HAS_BRANCHPOINT]->(b:BranchPoint) " +
                       "OPTIONAL MATCH (b)-[:TRUE_PATH|FALSE_PATH|CASE_PATH|LOOP_PATH|EXIT_PATH]->(target) " +
                       "WHERE m.signature CONTAINS $methodSignature " +
                       "RETURN b.type as branchType, b.condition as condition, " +
                       "       b.lineNumber as lineNumber, " +
                       "       collect({type: type(r), target: target.lineNumber}) as edges " +
                       "ORDER BY b.lineNumber LIMIT 50";

        return executeQuery(cypher, Map.of("methodSignature", methodSignature));
    }

    public List<Map<String, Object>> findAllLoops() {
        logger.info("Finding all loop constructs");

        String cypher = "MATCH (m:Method)-[:HAS_BRANCHPOINT]->(b:BranchPoint) " +
                       "WHERE b.type IN ['FOR_LOOP', 'WHILE_LOOP', 'DO_WHILE_LOOP'] " +
                       "RETURN m.signature as methodSignature, m.declaringClass as declaringClass, " +
                       "       b.type as loopType, b.condition as condition, " +
                       "       b.lineNumber as lineNumber " +
                       "ORDER BY m.signature, b.lineNumber LIMIT 100";

        return executeQuery(cypher, Map.of());
    }

    public List<Map<String, Object>> getCyclomaticComplexity(String methodSignature) {
        logger.info("Getting cyclomatic complexity for method: {}", methodSignature);

        String cypher = "MATCH (m:Method) " +
                       "WHERE m.signature CONTAINS $methodSignature " +
                       "OPTIONAL MATCH (m)-[:HAS_BRANCHPOINT]->(b:BranchPoint) " +
                       "WHERE b.type IN ['IF', 'SWITCH', 'FOR_LOOP', 'WHILE_LOOP', 'CATCH'] " +
                       "RETURN m.signature as methodSignature, " +
                       "       count(b) + 1 as cyclomaticComplexity, " +
                       "       count(b) as branchPointCount " +
                       "ORDER BY cyclomaticComplexity DESC";

        return executeQuery(cypher, Map.of("methodSignature", methodSignature));
    }

    // ===== PHASE 3 - COMPLEX GRAPH ALGORITHMS =====

    public List<Map<String, Object>> globalCallGraph(Map<String, Object> options) {
        logger.info("Getting global call graph with options: {}", options);

        int depth = (int) options.getOrDefault("depth", 2);
        int limit = (int) options.getOrDefault("limit", 500);

        String cypher = "MATCH (caller:Method)-[:CALLS*1.." + depth + "]->(callee:Method) " +
                       "RETURN DISTINCT caller.signature as caller, callee.signature as callee, " +
                       "       caller.declaringClass as callerClass, callee.declaringClass as calleeClass " +
                       "ORDER BY caller.signature LIMIT " + limit;

        return executeQuery(cypher, Map.of());
    }

    public List<Map<String, Object>> callPathBetweenMethods(String sourceMethod, String targetMethod) {
        logger.info("Finding call paths from {} to {}", sourceMethod, targetMethod);

        String cypher = "MATCH path = (source:Method)-[:CALLS*1..5]->(target:Method) " +
                       "WHERE source.signature CONTAINS $sourceMethod " +
                       "  AND target.signature CONTAINS $targetMethod " +
                       "RETURN [node in nodes(path) | node.signature] as callPath, " +
                       "       length(path) as pathLength " +
                       "ORDER BY pathLength LIMIT 20";

        return executeQuery(cypher, Map.of("sourceMethod", sourceMethod, "targetMethod", targetMethod));
    }

    public List<Map<String, Object>> findDeepCallChains(Map<String, Object> options) {
        logger.info("Finding deep call chains with options: {}", options);

        int minDepth = (int) options.getOrDefault("min_depth", 5);

        String cypher = "MATCH path = (start:Method)-[:CALLS*" + minDepth + "..10]->(end:Method) " +
                       "RETURN start.signature as startMethod, end.signature as endMethod, " +
                       "       length(path) as chainLength, " +
                       "       [node in nodes(path) | node.signature] as callChain " +
                       "ORDER BY chainLength DESC LIMIT 50";

        return executeQuery(cypher, Map.of());
    }

    public List<Map<String, Object>> findRecursiveMethods() {
        logger.info("Finding recursive methods");

        String cypher = "MATCH (m:Method)-[:CALLS*1..10]->(m) " +
                       "RETURN DISTINCT m.signature as methodSignature, m.declaringClass as declaringClass " +
                       "ORDER BY m.signature LIMIT 100";

        return executeQuery(cypher, Map.of());
    }

    // ===== PHASE 3 - PERFORMANCE & COMPLEXITY ANALYSIS =====

    public List<Map<String, Object>> findMethodsWithManyBranches(Map<String, Object> options) {
        logger.info("Finding methods with many branches with options: {}", options);

        int minBranches = (int) options.getOrDefault("min_branches", 10);

        String cypher = "MATCH (m:Method)-[:HAS_BRANCHPOINT]->(b:BranchPoint) " +
                       "WITH m, count(b) as branchCount " +
                       "WHERE branchCount >= $minBranches " +
                       "RETURN m.signature as methodSignature, m.declaringClass as declaringClass, " +
                       "       branchCount, m.linesOfCode as linesOfCode " +
                       "ORDER BY branchCount DESC LIMIT 50";

        return executeQuery(cypher, Map.of("minBranches", minBranches));
    }

    public List<Map<String, Object>> findHighFanInMethods(Map<String, Object> options) {
        logger.info("Finding high fan-in methods with options: {}", options);

        int minFanIn = (int) options.getOrDefault("min_fan_in", 5);

        String cypher = "MATCH (m:Method)<-[:CALLS]-(caller:Method) " +
                       "WITH m, count(DISTINCT caller) as fanIn " +
                       "WHERE fanIn >= $minFanIn " +
                       "RETURN m.signature as methodSignature, m.declaringClass as declaringClass, " +
                       "       fanIn " +
                       "ORDER BY fanIn DESC LIMIT 50";

        return executeQuery(cypher, Map.of("minFanIn", minFanIn));
    }

    public List<Map<String, Object>> findHighFanOutMethods(Map<String, Object> options) {
        logger.info("Finding high fan-out methods with options: {}", options);

        int minFanOut = (int) options.getOrDefault("min_fan_out", 10);

        String cypher = "MATCH (m:Method)-[:CALLS]->(callee:Method) " +
                       "WITH m, count(DISTINCT callee) as fanOut " +
                       "WHERE fanOut >= $minFanOut " +
                       "RETURN m.signature as methodSignature, m.declaringClass as declaringClass, " +
                       "       fanOut " +
                       "ORDER BY fanOut DESC LIMIT 50";

        return executeQuery(cypher, Map.of("minFanOut", minFanOut));
    }

    public List<Map<String, Object>> findLargeClassesOrMethods(Map<String, Object> options) {
        logger.info("Finding large classes or methods with options: {}", options);

        String type = options.getOrDefault("type", "method").toString();
        int minSize = (int) options.getOrDefault("min_size", 100);

        String cypher;
        if ("class".equals(type)) {
            cypher = "MATCH (c:Class) " +
                    "WHERE c.linesOfCode >= $minSize " +
                    "RETURN c.fqn as name, c.linesOfCode as size, 'class' as type " +
                    "ORDER BY c.linesOfCode DESC LIMIT 50";
        } else {
            cypher = "MATCH (m:Method) " +
                    "WHERE m.linesOfCode >= $minSize " +
                    "RETURN m.signature as name, m.linesOfCode as size, 'method' as type " +
                    "ORDER BY m.linesOfCode DESC LIMIT 50";
        }

        return executeQuery(cypher, Map.of("minSize", minSize));
    }

    public List<Map<String, Object>> findUnusedClasses() {
        logger.info("Finding unused classes");

        String cypher = "MATCH (c:Class) " +
                       "WHERE NOT (c)<-[:DECLARES]-(:Method)<-[:CALLS]-() " +
                       "  AND NOT (c)<-[:EXTENDS]-() " +
                       "  AND NOT (c)<-[:IMPLEMENTS]-() " +
                       "RETURN c.fqn as className, c.type as type, c.packageName as packageName " +
                       "ORDER BY c.fqn LIMIT 100";

        return executeQuery(cypher, Map.of());
    }

    public List<Map<String, Object>> findUnusedMethods() {
        logger.info("Finding unused methods");

        String cypher = "MATCH (m:Method) " +
                       "WHERE NOT (m)<-[:CALLS]-() " +
                       "  AND NOT (m)<-[:OVERRIDES]-() " +
                       "  AND m.name <> 'main' " +
                       "  AND NOT m.isPublic " +
                       "RETURN m.signature as methodSignature, m.declaringClass as declaringClass " +
                       "ORDER BY m.signature LIMIT 100";

        return executeQuery(cypher, Map.of());
    }

    // ===== PHASE 3 - SPECIALIZED ADVANCED APIs =====

    public List<Map<String, Object>> findReflectionUsage() {
        logger.info("Finding reflection usage");

        String cypher = "MATCH (m:Method)-[:CALLS]->(target:Method) " +
                       "WHERE target.signature CONTAINS 'Class.forName' " +
                       "   OR target.signature CONTAINS 'Method.invoke' " +
                       "   OR target.signature CONTAINS 'Field.get' " +
                       "   OR target.signature CONTAINS 'Constructor.newInstance' " +
                       "RETURN m.signature as callerMethod, m.declaringClass as callerClass, " +
                       "       target.signature as reflectionMethod " +
                       "ORDER BY m.signature LIMIT 100";

        return executeQuery(cypher, Map.of());
    }

    public List<Map<String, Object>> findCodeGenOrProxies() {
        logger.info("Finding code generation or proxy classes");

        String cypher = "MATCH (c:Class) " +
                       "WHERE c.fqn CONTAINS '$' " +
                       "   OR c.fqn CONTAINS 'Proxy' " +
                       "   OR c.fqn CONTAINS 'Lambda' " +
                       "   OR c.isSynthetic = true " +
                       "RETURN c.fqn as className, c.type as type, c.isSynthetic as isSynthetic " +
                       "ORDER BY c.fqn LIMIT 100";

        return executeQuery(cypher, Map.of());
    }

    // ===== CUSTOM QUERY & SCHEMA APIs =====

    public List<Map<String, Object>> getNeo4jSchema() {
        logger.info("Getting Neo4j database schema");

        List<Map<String, Object>> schemaInfo = new ArrayList<>();

        try {
            // Get all node labels
            String nodeLabelsQuery = "CALL db.labels() YIELD label RETURN label ORDER BY label";
            List<Map<String, Object>> nodeLabels = executeQuery(nodeLabelsQuery, Map.of());

            Map<String, Object> nodesInfo = new HashMap<>();
            nodesInfo.put("type", "node_labels");
            nodesInfo.put("data", nodeLabels);
            schemaInfo.add(nodesInfo);

            // Get all relationship types
            String relationshipTypesQuery = "CALL db.relationshipTypes() YIELD relationshipType RETURN relationshipType ORDER BY relationshipType";
            List<Map<String, Object>> relationshipTypes = executeQuery(relationshipTypesQuery, Map.of());

            Map<String, Object> relsInfo = new HashMap<>();
            relsInfo.put("type", "relationship_types");
            relsInfo.put("data", relationshipTypes);
            schemaInfo.add(relsInfo);

            // Get property keys
            String propertyKeysQuery = "CALL db.propertyKeys() YIELD propertyKey RETURN propertyKey ORDER BY propertyKey";
            List<Map<String, Object>> propertyKeys = executeQuery(propertyKeysQuery, Map.of());

            Map<String, Object> propsInfo = new HashMap<>();
            propsInfo.put("type", "property_keys");
            propsInfo.put("data", propertyKeys);
            schemaInfo.add(propsInfo);

            // Get schema information for each label
            for (Map<String, Object> labelMap : nodeLabels) {
                String label = (String) labelMap.get("label");
                String schemaQuery = "CALL db.schema.nodeTypeProperties() YIELD nodeType, propertyName, propertyTypes " +
                                   "WHERE nodeType CONTAINS $label " +
                                   "RETURN nodeType, propertyName, propertyTypes " +
                                   "ORDER BY propertyName";

                List<Map<String, Object>> labelSchema = executeQuery(schemaQuery, Map.of("label", label));

                Map<String, Object> labelInfo = new HashMap<>();
                labelInfo.put("type", "node_schema");
                labelInfo.put("label", label);
                labelInfo.put("data", labelSchema);
                schemaInfo.add(labelInfo);
            }

            // Get relationship schema information
            String relSchemaQuery = "CALL db.schema.relTypeProperties() YIELD relType, propertyName, propertyTypes " +
                                   "RETURN relType, propertyName, propertyTypes " +
                                   "ORDER BY relType, propertyName";
            List<Map<String, Object>> relSchema = executeQuery(relSchemaQuery, Map.of());

            Map<String, Object> relSchemaInfo = new HashMap<>();
            relSchemaInfo.put("type", "relationship_schema");
            relSchemaInfo.put("data", relSchema);
            schemaInfo.add(relSchemaInfo);

            return schemaInfo;

        } catch (Exception e) {
            logger.error("Error getting Neo4j schema: {}", e.getMessage(), e);
            Map<String, Object> errorInfo = new HashMap<>();
            errorInfo.put("type", "error");
            errorInfo.put("message", "Error getting schema: " + e.getMessage());
            return List.of(errorInfo);
        }
    }

    public List<Map<String, Object>> executeCustomQuery(String cypherQuery, Map<String, Object> parameters) {
        logger.info("Executing custom query: {} with parameters: {}", cypherQuery, parameters);

        try {
            // Basic validation to prevent dangerous operations
            String queryLower = cypherQuery.toLowerCase().trim();

            // Block dangerous operations
            if (queryLower.contains("delete") || queryLower.contains("remove") ||
                queryLower.contains("create") || queryLower.contains("merge") ||
                queryLower.contains("set ") || queryLower.contains("drop")) {

                Map<String, Object> error = new HashMap<>();
                error.put("error", "Dangerous operations (CREATE, DELETE, SET, DROP, REMOVE, MERGE) are not allowed in custom queries");
                error.put("query", cypherQuery);
                return List.of(error);
            }

            // Limit result size for safety
            if (!queryLower.contains("limit")) {
                cypherQuery += " LIMIT 1000";
            }

            return executeQuery(cypherQuery, parameters != null ? parameters : Map.of());

        } catch (Exception e) {
            logger.error("Error executing custom query: {}", e.getMessage(), e);
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Query execution failed: " + e.getMessage());
            error.put("query", cypherQuery);
            return List.of(error);
        }
    }

    public List<Map<String, Object>> getSchemaVisualization() {
        logger.info("Getting schema visualization data");

        String cypher = "CALL db.schema.visualization() " +
                       "YIELD nodes, relationships " +
                       "RETURN nodes, relationships";

        try {
            return executeQuery(cypher, Map.of());
        } catch (Exception e) {
            logger.warn("Schema visualization not available, falling back to basic schema");
            return getNeo4jSchema();
        }
    }

    // ===== TOOL DISCOVERY & SYSTEM APIs =====

    public List<Map<String, Object>> discoverTools() {
        logger.info("Performing explicit tool discovery and registration refresh");

        List<Map<String, Object>> discoveryInfo = new ArrayList<>();

        try {
            // Get database connection status
            Map<String, Object> dbStatus = new HashMap<>();
            dbStatus.put("type", "database_status");
            dbStatus.put("status", "connected");
            dbStatus.put("timestamp", System.currentTimeMillis());

            // Test basic connectivity
            String testQuery = "RETURN 'connection_test' as test, datetime() as timestamp";
            List<Map<String, Object>> testResult = executeQuery(testQuery, Map.of());
            dbStatus.put("test_result", testResult);
            discoveryInfo.add(dbStatus);

            // Get node counts for each label
            String nodeCountQuery = "CALL db.labels() YIELD label " +
                                   "CALL { " +
                                   "  WITH label " +
                                   "  CALL apoc.cypher.run('MATCH (n:' + label + ') RETURN count(n) as count', {}) YIELD value " +
                                   "  RETURN value.count as count " +
                                   "} " +
                                   "RETURN label, count " +
                                   "ORDER BY count DESC";

            try {
                List<Map<String, Object>> nodeCounts = executeQuery(nodeCountQuery, Map.of());
                Map<String, Object> nodeCountInfo = new HashMap<>();
                nodeCountInfo.put("type", "node_counts");
                nodeCountInfo.put("data", nodeCounts);
                discoveryInfo.add(nodeCountInfo);
            } catch (Exception e) {
                // Fallback if APOC is not available
                String fallbackQuery = "CALL db.labels() YIELD label RETURN label ORDER BY label";
                List<Map<String, Object>> labels = executeQuery(fallbackQuery, Map.of());

                List<Map<String, Object>> counts = new ArrayList<>();
                for (Map<String, Object> labelMap : labels) {
                    String label = (String) labelMap.get("label");
                    try {
                        String countQuery = "MATCH (n:" + label + ") RETURN count(n) as count";
                        List<Map<String, Object>> countResult = executeQuery(countQuery, Map.of());
                        if (!countResult.isEmpty()) {
                            Map<String, Object> countInfo = new HashMap<>();
                            countInfo.put("label", label);
                            countInfo.put("count", countResult.get(0).get("count"));
                            counts.add(countInfo);
                        }
                    } catch (Exception ex) {
                        logger.warn("Could not get count for label: {}", label);
                    }
                }

                Map<String, Object> nodeCountInfo = new HashMap<>();
                nodeCountInfo.put("type", "node_counts_fallback");
                nodeCountInfo.put("data", counts);
                discoveryInfo.add(nodeCountInfo);
            }

            // Get relationship counts
            String relCountQuery = "CALL db.relationshipTypes() YIELD relationshipType " +
                                  "CALL { " +
                                  "  WITH relationshipType " +
                                  "  CALL apoc.cypher.run('MATCH ()-[r:' + relationshipType + ']->() RETURN count(r) as count', {}) YIELD value " +
                                  "  RETURN value.count as count " +
                                  "} " +
                                  "RETURN relationshipType, count " +
                                  "ORDER BY count DESC";

            try {
                List<Map<String, Object>> relCounts = executeQuery(relCountQuery, Map.of());
                Map<String, Object> relCountInfo = new HashMap<>();
                relCountInfo.put("type", "relationship_counts");
                relCountInfo.put("data", relCounts);
                discoveryInfo.add(relCountInfo);
            } catch (Exception e) {
                // Fallback if APOC is not available
                String fallbackRelQuery = "CALL db.relationshipTypes() YIELD relationshipType RETURN relationshipType ORDER BY relationshipType";
                List<Map<String, Object>> relTypes = executeQuery(fallbackRelQuery, Map.of());

                Map<String, Object> relCountInfo = new HashMap<>();
                relCountInfo.put("type", "relationship_types_fallback");
                relCountInfo.put("data", relTypes);
                discoveryInfo.add(relCountInfo);
            }

            // Add discovery completion status
            Map<String, Object> completionStatus = new HashMap<>();
            completionStatus.put("type", "discovery_completion");
            completionStatus.put("status", "completed");
            completionStatus.put("timestamp", System.currentTimeMillis());
            completionStatus.put("total_discovery_items", discoveryInfo.size());
            discoveryInfo.add(completionStatus);

            return discoveryInfo;

        } catch (Exception e) {
            logger.error("Error during tool discovery: {}", e.getMessage(), e);
            Map<String, Object> errorInfo = new HashMap<>();
            errorInfo.put("type", "discovery_error");
            errorInfo.put("error", "Tool discovery failed: " + e.getMessage());
            errorInfo.put("timestamp", System.currentTimeMillis());
            return List.of(errorInfo);
        }
    }

    public List<Map<String, Object>> getSystemStatus() {
        logger.info("Getting system status and tool availability");

        List<Map<String, Object>> statusInfo = new ArrayList<>();

        try {
            // System information
            Map<String, Object> systemInfo = new HashMap<>();
            systemInfo.put("type", "system_info");
            systemInfo.put("java_version", System.getProperty("java.version"));
            systemInfo.put("os_name", System.getProperty("os.name"));
            systemInfo.put("timestamp", System.currentTimeMillis());
            systemInfo.put("available_processors", Runtime.getRuntime().availableProcessors());
            systemInfo.put("max_memory", Runtime.getRuntime().maxMemory());
            systemInfo.put("free_memory", Runtime.getRuntime().freeMemory());
            statusInfo.add(systemInfo);

            // Database connectivity test
            Map<String, Object> dbTest = new HashMap<>();
            dbTest.put("type", "database_connectivity");

            try {
                String testQuery = "RETURN 'test' as result, datetime() as timestamp";
                List<Map<String, Object>> testResult = executeQuery(testQuery, Map.of());
                dbTest.put("status", "connected");
                dbTest.put("test_result", testResult);
            } catch (Exception e) {
                dbTest.put("status", "disconnected");
                dbTest.put("error", e.getMessage());
            }
            statusInfo.add(dbTest);

            // Tool registration status
            Map<String, Object> toolStatus = new HashMap<>();
            toolStatus.put("type", "tool_registration_status");
            toolStatus.put("status", "active");
            toolStatus.put("timestamp", System.currentTimeMillis());
            statusInfo.add(toolStatus);

            return statusInfo;

        } catch (Exception e) {
            logger.error("Error getting system status: {}", e.getMessage(), e);
            Map<String, Object> errorInfo = new HashMap<>();
            errorInfo.put("type", "system_status_error");
            errorInfo.put("error", "System status check failed: " + e.getMessage());
            return List.of(errorInfo);
        }
    }
}
