# 📚 **Comprehensive MCP API Endpoint List**

This document serves as the master reference for implementing MCP calls in our ETL-powered code intelligence platform. All endpoints are organized by function with clear descriptions and examples.

---

## **1. Artifact, Class, and Module-Level APIs**

| **Endpoint**                       | **Description**                                                  |
|-------------------------------------|------------------------------------------------------------------|
| `list_artifacts`                    | List all artifacts with GAV, version, build info                 |
| `artifact_stats`                    | Basic artifact counts (classes, methods, lines, cyclomatic, etc) |
| `artifact_diff`                     | Compare artifacts/versions for changes (classes/methods added/removed/changed)|
| `list_classes`                      | List all classes (filter by artifact/package/type/annotation)    |
| `get_class_info`                    | Complete metadata for a class (modifiers, type, location)        |
| `get_class_lineage`                 | Show all versions/history of a class across artifacts            |
| `find_implementations`              | All classes implementing/extending a type (interface/abstract)   |
| `find_extended_classes`             | All children/subclasses of a given class                         |
| `find_top_level_classes`            | Classes with no children                                         |
| `get_class_annotations`             | List all annotations present on a class                          |
| `find_classes_by_annotation`        | All classes with a specific annotation                           |
| `find_class_callers`                | All classes/methods that depend on/use this class (inbound edges)|
| `find_unused_classes`               | Classes present but not referenced (dead code)                   |

---

## **2. Method-Level APIs**

| **Endpoint**                          | **Description**                                             |
|----------------------------------------|-------------------------------------------------------------|
| `list_methods`                         | List all methods (filter by class/static/visibility/etc)    |
| `get_method_info`                      | Details for a specific method                               |
| `get_method_lineage`                   | Method history across versions                              |
| `find_overriders`                      | Methods overriding this (in subclasses)                     |
| `find_overridden`                      | Supertype method being overridden                           |
| `find_entrypoints`                     | List public, main, test, or framework entry methods         |
| `find_methods_by_annotation`           | All methods with a certain annotation                       |
| `find_callers`                         | Methods that call a given method (direct/optionally indirect)|
| `find_callees`                         | Methods called by a method (direct/optionally indirect)     |
| `find_static_calls`                    | All static methods called by this method                    |
| `find_instance_calls`                  | All instance methods called by this method                  |
| `find_recursive_methods`               | Methods that are recursive (direct or indirect)             |
| `find_unused_methods`                  | Not called by any other code (candidate for removal)        |
| `list_test_scenarios_for_method`       | Enumerate all testable control-flow paths/branches in a method|

---

## **3. Field, Annotation, & Resource APIs**

| **Endpoint**                         | **Description**                                             |
|---------------------------------------|-------------------------------------------------------------|
| `list_fields`                        | List all fields, with type, modifiers, default, etc         |
| `find_field_usages`                  | All code that references/accesses this field                |
| `find_annotations`                   | List all annotations in scope                               |
| `find_annotation_targets`            | Where a specific annotation is used                         |
| `find_classes_using_resource`        | Code that accesses a specific resource or asset             |
| `find_resources`                     | List all resources referenced by codebase                   |

---

## **4. Call Graph, Control Flow, and Complexity APIs**

| **Endpoint**                         | **Description**                                             |
|---------------------------------------|-------------------------------------------------------------|
| `global_call_graph`                   | Full call graph (optionally with depth limit/filter)        |
| `call_graph_for_class`                | Call graph limited to a class/package                       |
| `call_path_between_methods`           | All paths from method A to B                                |
| `find_callers`                        | All methods that call a method (direct/recursive)           |
| `find_callees`                        | All methods called from a method                            |
| `list_branch_points`                  | All branching constructs (if/else/switch/loop/return/throw) for a method/class|
| `get_method_control_flow`             | Structured CFG/branch/edge summary for a method             |
| `find_all_loops`                      | All methods/branches with loop constructs, including type   |
| `get_cyclomatic_complexity`           | Cyclomatic complexity per method/class                      |
| `find_methods_with_many_branches`     | Methods with high branching count (complex)                 |
| `find_deep_call_chains`               | Long call chains—identify deep call stacks                  |
| `find_high_fan_in_methods`            | Methods with many incoming edges (potential bottlenecks)    |
| `find_high_fan_out_methods`           | Methods with many outgoing calls (complex, risky)           |
| `find_large_classes_or_methods`       | Methods/classes exceeding length or param/field count       |
| `find_shadowed_methods`               | Methods overridden but not called (rare cases)              |

---

## **5. Business Logic, Refactoring, and Impact APIs**

| **Endpoint**                        | **Description**                                                |
|--------------------------------------|----------------------------------------------------------------|
| `find_dependents`                    | All code that depends (directly/indirectly) on a node          |
| `find_dependencies`                  | All code depended on by a node                                 |
| `impact_report_on_change`            | What would break/change if a node is refactored/deleted        |
| `find_test_entrypoints`              | Find all likely test targets (main, public API, test methods)  |
| `get_minimal_mock_fixture`           | For a class, return a list of collaborators to mock/create     |
| `find_test_gaps`                     | Highlight code that is not covered by tests                    |
| `find_risky_refactor_targets`        | High-complexity, high-coupling code sections                   |
| `get_all_branch_paths`               | Enumerate all distinct execution paths in a method             |

---

## **6. Performance & Risk Analysis APIs**

| **Endpoint**                        | **Description**                                                |
|--------------------------------------|----------------------------------------------------------------|
| `class_stats`                        | Method count, field count, lines of code, etc                  |
| `method_stats`                       | Metrics per method: size, param count, branches, exceptions    |
| `find_reflection_usage`              | All use of reflection (e.g., Class.forName, Method.invoke)     |
| `find_code_gen_or_proxies`           | Synthetic and dynamic proxy classes (lambdas, bridges)         |
| `find_large_classes_or_methods`      | Oversized entities (for perf/tuning/maintenance)               |

---

## **7. Search, Utility, and Stat APIs**

| **Endpoint**                     | **Description**                           |
|-----------------------------------|-------------------------------------------|
| `search_by_name`                  | Regex/fuzzy search for classes, methods, fields |
| `find_services_controllers`       | Domain-specific API for @Service/@RestController|
| `annotate_node`                   | Admin/agent adds SCM or doc annotation    |

---

## **8. Extensibility, Code Review Integration and Custom Analysis**

| **Endpoint**                        | **Description**                                              |
|--------------------------------------|--------------------------------------------------------------|
| `add_manual_tag`                     | Attach custom tags to nodes for org/policy use               |
| `list_hot_spots`                     | Collate runtime/profiled or flagged "hot" code spots         |
| `annotate_hot_spot`                  | Save a profiler annotation at method or class                |
| `dependency_graph`                   | Full artifact/JAR dependency tree                            |
| `find_entrypoints_by_annotation`      | Entrypoints by runtime annotation (Spring, JUnit, etc.)      |

---

## **Control Flow Graph Edge Types Reference**

### **Branching and Loop Graph Edge Reference Table:**

| **Edge**            | **From**     | **To**             | **For/Notes**                                             |
|---------------------|--------------|--------------------|-----------------------------------------------------------|
| `HAS_BRANCHPOINT`   | Method       | BranchPoint        | All branch or control split points                        |
| `EVAL_CONDITION`    | BranchPoint  | CallSite/Field/Const| Condition expression or value                             |
| `TRUE_PATH`         | BranchPoint  | Method/BranchPoint | If true: next code or branch                              |
| `FALSE_PATH`        | BranchPoint  | Method/BranchPoint | If false: next code or branch                             |
| `CASE_PATH`         | BranchPoint  | Method/BranchPoint | For switch: path for each case value                      |
| `LOOP_PATH`         | BranchPoint  | Method/BranchPoint | Body path inside a loop                                   |
| `EXIT_PATH`         | BranchPoint  | Method/BranchPoint | Exit or break/continue/return                             |
| `RETURN_PATH`       | BranchPoint  | ReturnPoint/Method | Explicit return from branchpoint                          |
| `THROW_PATH`        | BranchPoint  | Exception/Method   | When throwing exception                                   |

---

## **Implementation Priority**

1. **Phase 1**: Basic structure APIs (artifacts, classes, methods, fields)
2. **Phase 2**: Call graph and dependency APIs
3. **Phase 3**: Control flow and complexity analysis
4. **Phase 4**: Advanced analytics and impact analysis
5. **Phase 5**: Performance and risk analysis

---

## **Usage Guidelines**

- Prioritize generic structure and query endpoints first
- Expose filter options (artifact, FQN, annotation, date, etc.) for all endpoints
- Support both direct navigation and aggregative analytics
- Implement comprehensive control flow graph modeling with detailed branch points
- Focus on agent-ready, insight-rich API design

---

**This master list provides everything needed to implement a future-proof, agent-ready, insight-rich MCP code intelligence API suite backed by ETL+graph model.**
