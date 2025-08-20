package com.nanik.mcp.service;

import com.nanik.mcp.protocol.McpTool;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * Simple MCP tool service
 */
@Service
public class McpToolServiceSimple {
    
    private static final Logger logger = LoggerFactory.getLogger(McpToolServiceSimple.class);
    
    @Autowired
    private Neo4jQueryServiceSimple queryService;
    
    /**
     * Get all available MCP tools
     */
    public List<McpTool> getAvailableTools() {
        return List.of(
            new McpTool("find_class_info", "Get detailed information about a Java class",
                Map.of(
                    "type", "object",
                    "properties", Map.of(
                        "class_name", Map.of(
                            "type", "string",
                            "description", "Class name to search for"
                        )
                    ),
                    "required", List.of("class_name")
                )),
                
            new McpTool("find_method_info", "Get method information for a class",
                Map.of(
                    "type", "object",
                    "properties", Map.of(
                        "class_name", Map.of(
                            "type", "string",
                            "description", "Class name to find methods for"
                        )
                    ),
                    "required", List.of("class_name")
                )),
                
            new McpTool("find_method_calls", "Find all methods called by a specific method",
                Map.of(
                    "type", "object",
                    "properties", Map.of(
                        "method_signature", Map.of(
                            "type", "string",
                            "description", "Method signature to find calls for"
                        )
                    ),
                    "required", List.of("method_signature")
                )),
                
            new McpTool("get_artifact_stats", "Get overall statistics about the analyzed artifact",
                Map.of(
                    "type", "object",
                    "properties", Map.of()
                )),
                
            new McpTool("search_by_name", "Search for classes, methods, or fields by name",
                Map.of(
                    "type", "object",
                    "properties", Map.of(
                        "search_term", Map.of(
                            "type", "string",
                            "description", "Search term to look for"
                        )
                    ),
                    "required", List.of("search_term")
                )),

            // ===== PHASE 1 - BASIC LISTING APIs =====
            new McpTool("list_artifacts", "List all artifacts with GAV, version, build info",
                Map.of(
                    "type", "object",
                    "properties", Map.of()
                )),

            new McpTool("list_classes", "List all classes (filter by artifact/package/type/annotation)",
                Map.of(
                    "type", "object",
                    "properties", Map.of(
                        "artifact", Map.of(
                            "type", "string",
                            "description", "Filter by artifact name"
                        ),
                        "package", Map.of(
                            "type", "string",
                            "description", "Filter by package name"
                        ),
                        "type", Map.of(
                            "type", "string",
                            "description", "Filter by class type (class/interface/enum)"
                        )
                    )
                )),

            new McpTool("list_methods", "List all methods (filter by class/static/visibility/etc)",
                Map.of(
                    "type", "object",
                    "properties", Map.of(
                        "class_name", Map.of(
                            "type", "string",
                            "description", "Filter by class name"
                        ),
                        "is_static", Map.of(
                            "type", "boolean",
                            "description", "Filter by static methods"
                        ),
                        "visibility", Map.of(
                            "type", "string",
                            "description", "Filter by visibility (public/private/protected)"
                        )
                    )
                )),

            new McpTool("list_fields", "List all fields, with type, modifiers, default, etc",
                Map.of(
                    "type", "object",
                    "properties", Map.of(
                        "class_name", Map.of(
                            "type", "string",
                            "description", "Filter by class name"
                        ),
                        "is_static", Map.of(
                            "type", "boolean",
                            "description", "Filter by static fields"
                        ),
                        "type", Map.of(
                            "type", "string",
                            "description", "Filter by field type"
                        )
                    )
                )),

            // ===== PHASE 1 - ANNOTATION APIs =====
            new McpTool("get_class_annotations", "List all annotations present on a class",
                Map.of(
                    "type", "object",
                    "properties", Map.of(
                        "class_name", Map.of(
                            "type", "string",
                            "description", "Class name to get annotations for"
                        )
                    ),
                    "required", List.of("class_name")
                )),

            new McpTool("find_classes_by_annotation", "All classes with a specific annotation",
                Map.of(
                    "type", "object",
                    "properties", Map.of(
                        "annotation_name", Map.of(
                            "type", "string",
                            "description", "Annotation name to search for"
                        )
                    ),
                    "required", List.of("annotation_name")
                )),

            new McpTool("find_annotations", "List all annotations in scope",
                Map.of(
                    "type", "object",
                    "properties", Map.of()
                )),

            // ===== PHASE 1 - RESOURCE & UTILITY APIs =====
            new McpTool("find_resources", "List all resources referenced by codebase",
                Map.of(
                    "type", "object",
                    "properties", Map.of()
                )),

            new McpTool("find_top_level_classes", "Classes with no children",
                Map.of(
                    "type", "object",
                    "properties", Map.of()
                )),

            // ===== PHASE 1 - STATS APIs =====
            new McpTool("class_stats", "Method count, field count, lines of code, etc",
                Map.of(
                    "type", "object",
                    "properties", Map.of(
                        "class_name", Map.of(
                            "type", "string",
                            "description", "Class name to get stats for"
                        )
                    ),
                    "required", List.of("class_name")
                )),

            new McpTool("method_stats", "Metrics per method: size, param count, branches, exceptions",
                Map.of(
                    "type", "object",
                    "properties", Map.of(
                        "method_signature", Map.of(
                            "type", "string",
                            "description", "Method signature to get stats for"
                        )
                    ),
                    "required", List.of("method_signature")
                )),

            // ===== PHASE 1 - UTILITY APIs =====
            new McpTool("add_manual_tag", "Attach custom tags to nodes for org/policy use",
                Map.of(
                    "type", "object",
                    "properties", Map.of(
                        "node_id", Map.of(
                            "type", "string",
                            "description", "Node ID to tag"
                        ),
                        "tag", Map.of(
                            "type", "string",
                            "description", "Tag to add"
                        )
                    ),
                    "required", List.of("node_id", "tag")
                )),

            new McpTool("annotate_node", "Admin/agent adds SCM or doc annotation",
                Map.of(
                    "type", "object",
                    "properties", Map.of(
                        "node_id", Map.of(
                            "type", "string",
                            "description", "Node ID to annotate"
                        ),
                        "annotation", Map.of(
                            "type", "string",
                            "description", "Annotation to add"
                        )
                    ),
                    "required", List.of("node_id", "annotation")
                )),

            // ===== PHASE 2 - RELATIONSHIP & HIERARCHY APIs =====
            new McpTool("find_implementations", "All classes implementing/extending a type (interface/abstract)",
                Map.of(
                    "type", "object",
                    "properties", Map.of(
                        "interface_name", Map.of(
                            "type", "string",
                            "description", "Interface or abstract class name"
                        )
                    ),
                    "required", List.of("interface_name")
                )),

            new McpTool("find_extended_classes", "All children/subclasses of a given class",
                Map.of(
                    "type", "object",
                    "properties", Map.of(
                        "parent_class_name", Map.of(
                            "type", "string",
                            "description", "Parent class name"
                        )
                    ),
                    "required", List.of("parent_class_name")
                )),

            new McpTool("find_overriders", "Methods overriding this (in subclasses)",
                Map.of(
                    "type", "object",
                    "properties", Map.of(
                        "method_signature", Map.of(
                            "type", "string",
                            "description", "Method signature to find overriders for"
                        )
                    ),
                    "required", List.of("method_signature")
                )),

            new McpTool("find_overridden", "Supertype method being overridden",
                Map.of(
                    "type", "object",
                    "properties", Map.of(
                        "method_signature", Map.of(
                            "type", "string",
                            "description", "Method signature to find overridden method for"
                        )
                    ),
                    "required", List.of("method_signature")
                )),

            // ===== PHASE 2 - CALL GRAPH & USAGE APIs =====
            new McpTool("find_callers", "Methods that call a given method (direct/optionally indirect)",
                Map.of(
                    "type", "object",
                    "properties", Map.of(
                        "method_signature", Map.of(
                            "type", "string",
                            "description", "Method signature to find callers for"
                        ),
                        "recursive", Map.of(
                            "type", "boolean",
                            "description", "Include indirect callers"
                        )
                    ),
                    "required", List.of("method_signature")
                )),

            new McpTool("find_callees", "Methods called by a method (direct/optionally indirect)",
                Map.of(
                    "type", "object",
                    "properties", Map.of(
                        "method_signature", Map.of(
                            "type", "string",
                            "description", "Method signature to find callees for"
                        ),
                        "recursive", Map.of(
                            "type", "boolean",
                            "description", "Include indirect callees"
                        )
                    ),
                    "required", List.of("method_signature")
                )),

            new McpTool("find_field_usages", "All code that references/accesses this field",
                Map.of(
                    "type", "object",
                    "properties", Map.of(
                        "field_name", Map.of(
                            "type", "string",
                            "description", "Field name to find usages for"
                        )
                    ),
                    "required", List.of("field_name")
                )),

            new McpTool("find_annotation_targets", "Where a specific annotation is used",
                Map.of(
                    "type", "object",
                    "properties", Map.of(
                        "annotation_name", Map.of(
                            "type", "string",
                            "description", "Annotation name to find targets for"
                        )
                    ),
                    "required", List.of("annotation_name")
                )),

            // ===== PHASE 2 - DEPENDENCY & ANALYSIS APIs =====
            new McpTool("find_dependencies", "All code depended on by a node",
                Map.of(
                    "type", "object",
                    "properties", Map.of(
                        "node_name", Map.of(
                            "type", "string",
                            "description", "Node name to find dependencies for"
                        ),
                        "depth", Map.of(
                            "type", "integer",
                            "description", "Depth of dependency traversal"
                        )
                    ),
                    "required", List.of("node_name")
                )),

            new McpTool("find_dependents", "All code that depends (directly/indirectly) on a node",
                Map.of(
                    "type", "object",
                    "properties", Map.of(
                        "node_name", Map.of(
                            "type", "string",
                            "description", "Node name to find dependents for"
                        ),
                        "depth", Map.of(
                            "type", "integer",
                            "description", "Depth of dependent traversal"
                        )
                    ),
                    "required", List.of("node_name")
                )),

            new McpTool("find_class_callers", "All classes/methods that depend on/use this class (inbound edges)",
                Map.of(
                    "type", "object",
                    "properties", Map.of(
                        "class_name", Map.of(
                            "type", "string",
                            "description", "Class name to find callers for"
                        )
                    ),
                    "required", List.of("class_name")
                )),

            new McpTool("call_graph_for_class", "Call graph limited to a class/package",
                Map.of(
                    "type", "object",
                    "properties", Map.of(
                        "class_name", Map.of(
                            "type", "string",
                            "description", "Class name to get call graph for"
                        )
                    ),
                    "required", List.of("class_name")
                )),

            // ===== PHASE 2 - SPECIALIZED SEARCH APIs =====
            new McpTool("find_methods_by_annotation", "All methods with a certain annotation",
                Map.of(
                    "type", "object",
                    "properties", Map.of(
                        "annotation_name", Map.of(
                            "type", "string",
                            "description", "Annotation name to search for"
                        )
                    ),
                    "required", List.of("annotation_name")
                )),

            new McpTool("find_entrypoints", "List public, main, test, or framework entry methods",
                Map.of(
                    "type", "object",
                    "properties", Map.of()
                )),

            new McpTool("find_services_controllers", "Domain-specific API for @Service/@RestController",
                Map.of(
                    "type", "object",
                    "properties", Map.of()
                )),

            new McpTool("find_classes_using_resource", "Code that accesses a specific resource or asset",
                Map.of(
                    "type", "object",
                    "properties", Map.of(
                        "resource_name", Map.of(
                            "type", "string",
                            "description", "Resource name to search for"
                        )
                    ),
                    "required", List.of("resource_name")
                )),

            // ===== PHASE 3 - ADVANCED CONTROL FLOW APIs =====
            new McpTool("list_branch_points", "All branching constructs (if/else/switch/loop/return/throw) for a method",
                Map.of(
                    "type", "object",
                    "properties", Map.of(
                        "method_signature", Map.of(
                            "type", "string",
                            "description", "Method signature to get branch points for"
                        )
                    ),
                    "required", List.of("method_signature")
                )),

            new McpTool("get_method_control_flow", "Structured CFG/branch/edge summary for a method",
                Map.of(
                    "type", "object",
                    "properties", Map.of(
                        "method_signature", Map.of(
                            "type", "string",
                            "description", "Method signature to get control flow for"
                        )
                    ),
                    "required", List.of("method_signature")
                )),

            new McpTool("find_all_loops", "All methods/branches with loop constructs, including type",
                Map.of(
                    "type", "object",
                    "properties", Map.of()
                )),

            new McpTool("get_cyclomatic_complexity", "Cyclomatic complexity per method/class",
                Map.of(
                    "type", "object",
                    "properties", Map.of(
                        "method_signature", Map.of(
                            "type", "string",
                            "description", "Method signature to get complexity for"
                        )
                    ),
                    "required", List.of("method_signature")
                )),

            // ===== PHASE 3 - COMPLEX GRAPH ALGORITHMS =====
            new McpTool("global_call_graph", "Full call graph (optionally with depth limit/filter)",
                Map.of(
                    "type", "object",
                    "properties", Map.of(
                        "depth", Map.of(
                            "type", "integer",
                            "description", "Maximum depth of call graph traversal"
                        ),
                        "limit", Map.of(
                            "type", "integer",
                            "description", "Maximum number of results to return"
                        )
                    )
                )),

            new McpTool("call_path_between_methods", "All paths from method A to B",
                Map.of(
                    "type", "object",
                    "properties", Map.of(
                        "source_method", Map.of(
                            "type", "string",
                            "description", "Source method signature"
                        ),
                        "target_method", Map.of(
                            "type", "string",
                            "description", "Target method signature"
                        )
                    ),
                    "required", List.of("source_method", "target_method")
                )),

            new McpTool("find_deep_call_chains", "Long call chains—identify deep call stacks",
                Map.of(
                    "type", "object",
                    "properties", Map.of(
                        "min_depth", Map.of(
                            "type", "integer",
                            "description", "Minimum depth of call chains to find"
                        )
                    )
                )),

            new McpTool("find_recursive_methods", "Methods that are recursive (direct or indirect)",
                Map.of(
                    "type", "object",
                    "properties", Map.of()
                )),

            // ===== PHASE 3 - PERFORMANCE & COMPLEXITY ANALYSIS =====
            new McpTool("find_methods_with_many_branches", "Methods with high branching count (complex)",
                Map.of(
                    "type", "object",
                    "properties", Map.of(
                        "min_branches", Map.of(
                            "type", "integer",
                            "description", "Minimum number of branches to consider"
                        )
                    )
                )),

            new McpTool("find_high_fan_in_methods", "Methods with many incoming edges (potential bottlenecks)",
                Map.of(
                    "type", "object",
                    "properties", Map.of(
                        "min_fan_in", Map.of(
                            "type", "integer",
                            "description", "Minimum fan-in count to consider"
                        )
                    )
                )),

            new McpTool("find_high_fan_out_methods", "Methods with many outgoing calls (complex, risky)",
                Map.of(
                    "type", "object",
                    "properties", Map.of(
                        "min_fan_out", Map.of(
                            "type", "integer",
                            "description", "Minimum fan-out count to consider"
                        )
                    )
                )),

            new McpTool("find_large_classes_or_methods", "Methods/classes exceeding length or param/field count",
                Map.of(
                    "type", "object",
                    "properties", Map.of(
                        "type", Map.of(
                            "type", "string",
                            "description", "Type to search for (class or method)"
                        ),
                        "min_size", Map.of(
                            "type", "integer",
                            "description", "Minimum size threshold"
                        )
                    )
                )),

            new McpTool("find_unused_classes", "Classes present but not referenced (dead code)",
                Map.of(
                    "type", "object",
                    "properties", Map.of()
                )),

            new McpTool("find_unused_methods", "Not called by any other code (candidate for removal)",
                Map.of(
                    "type", "object",
                    "properties", Map.of()
                )),

            // ===== PHASE 3 - SPECIALIZED ADVANCED APIs =====
            new McpTool("find_reflection_usage", "All use of reflection (e.g., Class.forName, Method.invoke)",
                Map.of(
                    "type", "object",
                    "properties", Map.of()
                )),

            new McpTool("find_code_gen_or_proxies", "Synthetic and dynamic proxy classes (lambdas, bridges)",
                Map.of(
                    "type", "object",
                    "properties", Map.of()
                )),

            // ===== CUSTOM QUERY & SCHEMA APIs =====
            new McpTool("get_neo4j_schema", "Get complete Neo4j database schema (nodes, relationships, properties)",
                Map.of(
                    "type", "object",
                    "properties", Map.of()
                )),

            new McpTool("execute_custom_query", "Execute custom Cypher queries (read-only for safety)",
                Map.of(
                    "type", "object",
                    "properties", Map.of(
                        "cypher_query", Map.of(
                            "type", "string",
                            "description", "Cypher query to execute (read-only operations only)"
                        ),
                        "parameters", Map.of(
                            "type", "object",
                            "description", "Optional parameters for the query"
                        )
                    ),
                    "required", List.of("cypher_query")
                )),

            new McpTool("get_schema_visualization", "Get Neo4j schema visualization data",
                Map.of(
                    "type", "object",
                    "properties", Map.of()
                )),

            // ===== TOOL DISCOVERY & SYSTEM APIs =====
            new McpTool("discover_tools", "Perform explicit tool discovery and registration refresh after indexing",
                Map.of(
                    "type", "object",
                    "properties", Map.of()
                )),

            new McpTool("get_system_status", "Get system status and tool availability information",
                Map.of(
                    "type", "object",
                    "properties", Map.of()
                ))
        );
    }
    
    /**
     * Execute a tool call
     */
    public Object executeTool(String toolName, Map<String, Object> arguments) {
        logger.info("Executing tool: {} with arguments: {}", toolName, arguments);
        
        try {
            switch (toolName) {
                case "find_class_info":
                    String className = getStringArg(arguments, "class_name");
                    return queryService.findClassInfo(className);
                    
                case "find_method_info":
                    String classNameForMethods = getStringArg(arguments, "class_name");
                    return queryService.findMethodInfo(classNameForMethods);
                    
                case "find_method_calls":
                    String methodSignature = getStringArg(arguments, "method_signature");
                    return queryService.findMethodCalls(methodSignature);
                    
                case "get_artifact_stats":
                    return queryService.getArtifactStats();
                    
                case "search_by_name":
                    String searchTerm = getStringArg(arguments, "search_term");
                    return queryService.searchByName(searchTerm);

                // ===== PHASE 1 - BASIC LISTING APIs =====
                case "list_artifacts":
                    return queryService.listArtifacts();

                case "list_classes":
                    return queryService.listClasses(arguments);

                case "list_methods":
                    return queryService.listMethods(arguments);

                case "list_fields":
                    return queryService.listFields(arguments);

                // ===== PHASE 1 - ANNOTATION APIs =====
                case "get_class_annotations":
                    String classNameForAnnotations = getStringArg(arguments, "class_name");
                    return queryService.getClassAnnotations(classNameForAnnotations);

                case "find_classes_by_annotation":
                    String annotationName = getStringArg(arguments, "annotation_name");
                    return queryService.findClassesByAnnotation(annotationName);

                case "find_annotations":
                    return queryService.findAnnotations();

                // ===== PHASE 1 - RESOURCE & UTILITY APIs =====
                case "find_resources":
                    return queryService.findResources();

                case "find_top_level_classes":
                    return queryService.findTopLevelClasses();

                // ===== PHASE 1 - STATS APIs =====
                case "class_stats":
                    String classNameForStats = getStringArg(arguments, "class_name");
                    return queryService.getClassStats(classNameForStats);

                case "method_stats":
                    String methodSigForStats = getStringArg(arguments, "method_signature");
                    return queryService.getMethodStats(methodSigForStats);

                // ===== PHASE 1 - UTILITY APIs =====
                case "add_manual_tag":
                    String nodeIdForTag = getStringArg(arguments, "node_id");
                    String tag = getStringArg(arguments, "tag");
                    return queryService.addManualTag(nodeIdForTag, tag);

                case "annotate_node":
                    String nodeIdForAnnotation = getStringArg(arguments, "node_id");
                    String annotation = getStringArg(arguments, "annotation");
                    return queryService.annotateNode(nodeIdForAnnotation, annotation);

                // ===== PHASE 2 - RELATIONSHIP & HIERARCHY APIs =====
                case "find_implementations":
                    String interfaceName = getStringArg(arguments, "interface_name");
                    return queryService.findImplementations(interfaceName);

                case "find_extended_classes":
                    String parentClassName = getStringArg(arguments, "parent_class_name");
                    return queryService.findExtendedClasses(parentClassName);

                case "find_overriders":
                    String methodSigForOverriders = getStringArg(arguments, "method_signature");
                    return queryService.findOverriders(methodSigForOverriders);

                case "find_overridden":
                    String methodSigForOverridden = getStringArg(arguments, "method_signature");
                    return queryService.findOverridden(methodSigForOverridden);

                // ===== PHASE 2 - CALL GRAPH & USAGE APIs =====
                case "find_callers":
                    String methodSigForCallers = getStringArg(arguments, "method_signature");
                    return queryService.findCallers(methodSigForCallers, arguments);

                case "find_callees":
                    String methodSigForCallees = getStringArg(arguments, "method_signature");
                    return queryService.findCallees(methodSigForCallees, arguments);

                case "find_field_usages":
                    String fieldNameForUsages = getStringArg(arguments, "field_name");
                    return queryService.findFieldUsages(fieldNameForUsages);

                case "find_annotation_targets":
                    String annotationNameForTargets = getStringArg(arguments, "annotation_name");
                    return queryService.findAnnotationTargets(annotationNameForTargets);

                // ===== PHASE 2 - DEPENDENCY & ANALYSIS APIs =====
                case "find_dependencies":
                    String nodeNameForDeps = getStringArg(arguments, "node_name");
                    return queryService.findDependencies(nodeNameForDeps, arguments);

                case "find_dependents":
                    String nodeNameForDependents = getStringArg(arguments, "node_name");
                    return queryService.findDependents(nodeNameForDependents, arguments);

                case "find_class_callers":
                    String classNameForCallers = getStringArg(arguments, "class_name");
                    return queryService.findClassCallers(classNameForCallers);

                case "call_graph_for_class":
                    String classNameForCallGraph = getStringArg(arguments, "class_name");
                    return queryService.callGraphForClass(classNameForCallGraph);

                // ===== PHASE 2 - SPECIALIZED SEARCH APIs =====
                case "find_methods_by_annotation":
                    String annotationNameForMethods = getStringArg(arguments, "annotation_name");
                    return queryService.findMethodsByAnnotation(annotationNameForMethods);

                case "find_entrypoints":
                    return queryService.findEntrypoints();

                case "find_services_controllers":
                    return queryService.findServicesControllers();

                case "find_classes_using_resource":
                    String resourceNameForClasses = getStringArg(arguments, "resource_name");
                    return queryService.findClassesUsingResource(resourceNameForClasses);

                // ===== PHASE 3 - ADVANCED CONTROL FLOW APIs =====
                case "list_branch_points":
                    String methodSigForBranches = getStringArg(arguments, "method_signature");
                    return queryService.listBranchPoints(methodSigForBranches);

                case "get_method_control_flow":
                    String methodSigForControlFlow = getStringArg(arguments, "method_signature");
                    return queryService.getMethodControlFlow(methodSigForControlFlow);

                case "find_all_loops":
                    return queryService.findAllLoops();

                case "get_cyclomatic_complexity":
                    String methodSigForComplexity = getStringArg(arguments, "method_signature");
                    return queryService.getCyclomaticComplexity(methodSigForComplexity);

                // ===== PHASE 3 - COMPLEX GRAPH ALGORITHMS =====
                case "global_call_graph":
                    return queryService.globalCallGraph(arguments);

                case "call_path_between_methods":
                    String sourceMethod = getStringArg(arguments, "source_method");
                    String targetMethod = getStringArg(arguments, "target_method");
                    return queryService.callPathBetweenMethods(sourceMethod, targetMethod);

                case "find_deep_call_chains":
                    return queryService.findDeepCallChains(arguments);

                case "find_recursive_methods":
                    return queryService.findRecursiveMethods();

                // ===== PHASE 3 - PERFORMANCE & COMPLEXITY ANALYSIS =====
                case "find_methods_with_many_branches":
                    return queryService.findMethodsWithManyBranches(arguments);

                case "find_high_fan_in_methods":
                    return queryService.findHighFanInMethods(arguments);

                case "find_high_fan_out_methods":
                    return queryService.findHighFanOutMethods(arguments);

                case "find_large_classes_or_methods":
                    return queryService.findLargeClassesOrMethods(arguments);

                case "find_unused_classes":
                    return queryService.findUnusedClasses();

                case "find_unused_methods":
                    return queryService.findUnusedMethods();

                // ===== PHASE 3 - SPECIALIZED ADVANCED APIs =====
                case "find_reflection_usage":
                    return queryService.findReflectionUsage();

                case "find_code_gen_or_proxies":
                    return queryService.findCodeGenOrProxies();

                // ===== CUSTOM QUERY & SCHEMA APIs =====
                case "get_neo4j_schema":
                    return queryService.getNeo4jSchema();

                case "execute_custom_query":
                    String cypherQuery = getStringArg(arguments, "cypher_query");
                    Map<String, Object> parameters = (Map<String, Object>) arguments.get("parameters");
                    return queryService.executeCustomQuery(cypherQuery, parameters);

                case "get_schema_visualization":
                    return queryService.getSchemaVisualization();

                // ===== TOOL DISCOVERY & SYSTEM APIs =====
                case "discover_tools":
                    return queryService.discoverTools();

                case "get_system_status":
                    return queryService.getSystemStatus();

                default:
                    throw new IllegalArgumentException("Unknown tool: " + toolName);
            }
        } catch (Exception e) {
            logger.error("Error executing tool {}: {}", toolName, e.getMessage(), e);
            throw new RuntimeException("Tool execution failed: " + e.getMessage(), e);
        }
    }
    
    private String getStringArg(Map<String, Object> arguments, String key) {
        Object value = arguments.get(key);
        if (value == null) {
            throw new IllegalArgumentException("Missing required argument: " + key);
        }
        return value.toString();
    }
}
