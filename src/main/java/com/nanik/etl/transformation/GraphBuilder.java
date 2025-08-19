package com.nanik.etl.transformation;

import com.nanik.etl.extraction.*;
import com.nanik.etl.model.EdgeType;
import com.nanik.etl.model.GraphEdge;
import com.nanik.etl.model.GraphNode;
import com.nanik.etl.model.nodes.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;

/**
 * Transforms extracted Soot data into graph model
 */
public class GraphBuilder {
    private static final Logger logger = LoggerFactory.getLogger(GraphBuilder.class);
    
    private final Map<String, GraphNode> nodeCache = new HashMap<>();
    private final Set<GraphEdge> edges = new HashSet<>();
    
    /**
     * Build graph from extracted classes
     */
    public GraphModel buildGraph(String artifactGav, String artifactVersion, List<ExtractedClass> extractedClasses) {
        logger.info("Building graph for {} classes", extractedClasses.size());
        
        // Create artifact node
        ArtifactNode artifactNode = createArtifactNode(artifactGav, artifactVersion);
        
        // Process each class
        for (ExtractedClass extractedClass : extractedClasses) {
            processClass(extractedClass, artifactNode);
        }
        
        // Create graph model
        GraphModel graphModel = new GraphModel();
        graphModel.setNodes(new ArrayList<>(nodeCache.values()));
        graphModel.setEdges(new ArrayList<>(edges));
        
        logger.info("Graph built with {} nodes and {} edges", nodeCache.size(), edges.size());
        return graphModel;
    }
    
    private ArtifactNode createArtifactNode(String gav, String version) {
        String artifactKey = gav + ":" + version;
        ArtifactNode artifactNode = (ArtifactNode) nodeCache.get(artifactKey);
        
        if (artifactNode == null) {
            artifactNode = new ArtifactNode(gav, version);
            nodeCache.put(artifactKey, artifactNode);
        }
        
        return artifactNode;
    }
    
    private void processClass(ExtractedClass extractedClass, ArtifactNode artifactNode) {
        // Create class node
        ClassNode classNode = createClassNode(extractedClass);
        
        // Create CONTAINS edge from artifact to class
        edges.add(new GraphEdge(artifactNode, classNode, EdgeType.CONTAINS));
        
        // Process inheritance relationships
        processInheritance(extractedClass, classNode);
        
        // Process methods
        if (extractedClass.getMethods() != null) {
            for (ExtractedMethod extractedMethod : extractedClass.getMethods()) {
                processMethod(extractedMethod, classNode);
            }
        }
        
        // Process fields
        if (extractedClass.getFields() != null) {
            for (ExtractedField extractedField : extractedClass.getFields()) {
                processField(extractedField, classNode);
            }
        }
    }
    
    private ClassNode createClassNode(ExtractedClass extractedClass) {
        String classKey = extractedClass.getFqn() + ":" + extractedClass.getArtifactRef();
        ClassNode classNode = (ClassNode) nodeCache.get(classKey);
        
        if (classNode == null) {
            classNode = new ClassNode(extractedClass.getFqn(), extractedClass.getArtifactRef());
            classNode.setModifiers(extractedClass.getModifiers());
            classNode.setType(extractedClass.getType());
            classNode.setSha(extractedClass.getSha());
            classNode.setPackageName(extractedClass.getPackageName());
            classNode.setShaded(extractedClass.isShaded());
            classNode.setSynthetic(extractedClass.isSynthetic());
            classNode.setSuperClass(extractedClass.getSuperClass());
            classNode.setInterfaces(extractedClass.getInterfaces());
            classNode.setDeclLine(extractedClass.getDeclLine());
            classNode.setAnnotations(extractedClass.getAnnotations());
            
            nodeCache.put(classKey, classNode);
        }
        
        return classNode;
    }
    
    private void processInheritance(ExtractedClass extractedClass, ClassNode classNode) {
        // Create EXTENDS edge for superclass
        if (extractedClass.getSuperClass() != null && !extractedClass.getSuperClass().equals("java.lang.Object")) {
            ClassNode superClassNode = getOrCreateClassStub(extractedClass.getSuperClass(), extractedClass.getArtifactRef());
            edges.add(new GraphEdge(classNode, superClassNode, EdgeType.EXTENDS));
        }
        
        // Create IMPLEMENTS edges for interfaces
        if (extractedClass.getInterfaces() != null) {
            for (String interfaceName : extractedClass.getInterfaces()) {
                ClassNode interfaceNode = getOrCreateClassStub(interfaceName, extractedClass.getArtifactRef());
                edges.add(new GraphEdge(classNode, interfaceNode, EdgeType.IMPLEMENTS));
            }
        }
    }
    
    private void processMethod(ExtractedMethod extractedMethod, ClassNode classNode) {
        // Create method node
        MethodNode methodNode = createMethodNode(extractedMethod);
        
        // Create DECLARES edge from class to method
        edges.add(new GraphEdge(classNode, methodNode, EdgeType.DECLARES));
        
        // Process method calls
        if (extractedMethod.getCalls() != null) {
            for (ExtractedCall extractedCall : extractedMethod.getCalls()) {
                processCall(extractedCall, methodNode);
            }
        }
        
        // Process branch points with enhanced control flow
        if (extractedMethod.getBranchPoints() != null) {
            for (ExtractedBranchPoint extractedBranchPoint : extractedMethod.getBranchPoints()) {
                processBranchPoint(extractedBranchPoint, methodNode);
            }
        }

        // Process enhanced control flow edges
        buildEnhancedControlFlowEdges(extractedMethod, methodNode);

        // Process statements
        if (extractedMethod.getStatements() != null) {
            processStatements(extractedMethod.getStatements(), methodNode);
        }

        // Process method overrides
        if (extractedMethod.getOverrides() != null) {
            processMethodOverride(extractedMethod, methodNode);
        }
    }
    
    private MethodNode createMethodNode(ExtractedMethod extractedMethod) {
        String methodKey = extractedMethod.getSignature() + ":" + extractedMethod.getDeclaringClass();
        MethodNode methodNode = (MethodNode) nodeCache.get(methodKey);
        
        if (methodNode == null) {
            methodNode = new MethodNode(extractedMethod.getName(), extractedMethod.getSignature(), extractedMethod.getDeclaringClass());
            methodNode.setModifiers(extractedMethod.getModifiers());
            methodNode.setReturnType(extractedMethod.getReturnType());
            methodNode.setParamTypes(extractedMethod.getParamTypes());
            methodNode.setBytecodeOffset(extractedMethod.getBytecodeOffset());
            methodNode.setStatic(extractedMethod.isStatic());
            methodNode.setSynthetic(extractedMethod.isSynthetic());
            methodNode.setConstructor(extractedMethod.isConstructor());
            methodNode.setLineRange(extractedMethod.getLineRange());
            methodNode.setThrows(extractedMethod.getThrows());
            methodNode.setEntryPoint(extractedMethod.isEntryPoint());
            methodNode.setOverrides(extractedMethod.getOverrides());
            methodNode.setAnnotations(extractedMethod.getAnnotations());
            
            nodeCache.put(methodKey, methodNode);
        }
        
        return methodNode;
    }
    
    private void processCall(ExtractedCall extractedCall, MethodNode callingMethod) {
        // Create or get target method node (stub if external)
        MethodNode targetMethod = getOrCreateMethodStub(extractedCall.getTargetMethod());

        // Determine edge type based on detailed call type
        EdgeType edgeType = determineCallEdgeType(extractedCall);

        // Create call edge with detailed properties
        GraphEdge callEdge = new GraphEdge(callingMethod, targetMethod, edgeType);

        // Set comprehensive call properties
        if (extractedCall.getCallLine() != null) {
            callEdge.setProperty("callLine", extractedCall.getCallLine());
        }
        if (extractedCall.getLineNumber() != null) {
            callEdge.setProperty("lineNumber", extractedCall.getLineNumber());
        }
        if (extractedCall.getCallSite() != null) {
            callEdge.setProperty("callSite", extractedCall.getCallSite());
        }
        if (extractedCall.getTargetClass() != null) {
            callEdge.setProperty("targetClass", extractedCall.getTargetClass());
        }
        if (extractedCall.getMethodName() != null) {
            callEdge.setProperty("methodName", extractedCall.getMethodName());
        }
        if (extractedCall.getCallType() != null) {
            callEdge.setProperty("callType", extractedCall.getCallType());
        }
        if (extractedCall.getReturnType() != null) {
            callEdge.setProperty("returnType", extractedCall.getReturnType());
        }
        if (extractedCall.getArgumentCount() != null) {
            callEdge.setProperty("argumentCount", extractedCall.getArgumentCount());
        }
        if (extractedCall.getBytecodeOffset() != null) {
            callEdge.setProperty("bytecodeOffset", extractedCall.getBytecodeOffset());
        }

        edges.add(callEdge);
    }

    /**
     * Determine the correct edge type based on detailed call analysis
     */
    private EdgeType determineCallEdgeType(ExtractedCall extractedCall) {
        String callType = extractedCall.getType();
        if (callType == null) {
            return EdgeType.CALLS_INSTANCE; // default
        }

        switch (callType.toUpperCase()) {
            case "STATIC":
                return EdgeType.CALLS_STATIC;
            case "CONSTRUCTOR":
                return EdgeType.CALLS_CONSTRUCTOR;
            case "INSTANCE":
            case "VIRTUAL":
            case "INTERFACE":
            case "SPECIAL":
                return EdgeType.CALLS_INSTANCE;
            default:
                return EdgeType.CALLS_INSTANCE;
        }
    }
    
    private void processBranchPoint(ExtractedBranchPoint extractedBranchPoint, MethodNode methodNode) {
        // Create branch point node
        BranchPointNode branchPointNode = createBranchPointNode(extractedBranchPoint);
        
        // Create HAS_BRANCHPOINT edge from method to branch point
        edges.add(new GraphEdge(methodNode, branchPointNode, EdgeType.HAS_BRANCHPOINT));
    }
    
    private BranchPointNode createBranchPointNode(ExtractedBranchPoint extractedBranchPoint) {
        String branchKey = "BranchPoint:" + extractedBranchPoint.getDeclaringMethod() + ":" + extractedBranchPoint.getBytecodeOffset();
        BranchPointNode branchPointNode = (BranchPointNode) nodeCache.get(branchKey);
        
        if (branchPointNode == null) {
            branchPointNode = new BranchPointNode(
                extractedBranchPoint.getType(),
                extractedBranchPoint.getCondition(),
                extractedBranchPoint.getDeclaringMethod()
            );
            branchPointNode.setBytecodeOffset(extractedBranchPoint.getBytecodeOffset());
            branchPointNode.setLineNo(extractedBranchPoint.getLineNo());
            branchPointNode.setTruePathLabel(extractedBranchPoint.getTruePathLabel());
            branchPointNode.setFalsePathLabel(extractedBranchPoint.getFalsePathLabel());

            nodeCache.put(branchKey, branchPointNode);

            // Debug logging
            logger.debug("Created and cached BranchPoint node with key: {}", branchKey);
        } else {
            logger.debug("Found cached BranchPoint node with key: {}", branchKey);
        }
        
        return branchPointNode;
    }
    
    private void processField(ExtractedField extractedField, ClassNode classNode) {
        // Create field node
        FieldNode fieldNode = createFieldNode(extractedField);
        
        // Create HAS_FIELD edge from class to field
        edges.add(new GraphEdge(classNode, fieldNode, EdgeType.HAS_FIELD));
    }
    
    private FieldNode createFieldNode(ExtractedField extractedField) {
        String fieldKey = extractedField.getName() + ":" + extractedField.getDeclaringClass();
        FieldNode fieldNode = (FieldNode) nodeCache.get(fieldKey);
        
        if (fieldNode == null) {
            fieldNode = new FieldNode(extractedField.getName(), extractedField.getType(), extractedField.getDeclaringClass());
            fieldNode.setModifiers(extractedField.getModifiers());
            fieldNode.setDeclLine(extractedField.getDeclLine());
            fieldNode.setSynthetic(extractedField.isSynthetic());
            fieldNode.setAnnotations(extractedField.getAnnotations());
            
            nodeCache.put(fieldKey, fieldNode);
        }
        
        return fieldNode;
    }
    
    private ClassNode getOrCreateClassStub(String className, String artifactRef) {
        String classKey = className + ":" + artifactRef;
        ClassNode classNode = (ClassNode) nodeCache.get(classKey);
        
        if (classNode == null) {
            classNode = new ClassNode(className, artifactRef);
            // Mark as stub/external
            classNode.setProperty("isStub", true);
            nodeCache.put(classKey, classNode);
        }
        
        return classNode;
    }
    
    private MethodNode getOrCreateMethodStub(String methodSignature) {
        String methodKey = methodSignature + ":stub";
        MethodNode methodNode = (MethodNode) nodeCache.get(methodKey);
        
        if (methodNode == null) {
            // Parse method signature to extract name and declaring class
            String methodName = extractMethodName(methodSignature);
            String declaringClass = extractDeclaringClass(methodSignature);
            
            methodNode = new MethodNode(methodName, methodSignature, declaringClass);
            // Mark as stub/external
            methodNode.setProperty("isStub", true);
            nodeCache.put(methodKey, methodNode);
        }
        
        return methodNode;
    }
    
    private String extractMethodName(String signature) {
        // Extract method name from signature like "<com.example.Class: void method()>"
        int colonIndex = signature.indexOf(':');
        if (colonIndex > 0) {
            String methodPart = signature.substring(colonIndex + 1).trim();
            int spaceIndex = methodPart.indexOf(' ');
            if (spaceIndex > 0) {
                String nameAndParams = methodPart.substring(spaceIndex + 1);
                int parenIndex = nameAndParams.indexOf('(');
                if (parenIndex > 0) {
                    return nameAndParams.substring(0, parenIndex);
                }
            }
        }
        return "unknown";
    }
    
    private String extractDeclaringClass(String signature) {
        // Extract declaring class from signature like "<com.example.Class: void method()>"
        int colonIndex = signature.indexOf(':');
        if (colonIndex > 0) {
            String classPart = signature.substring(1, colonIndex);
            return classPart;
        }
        return "unknown";
    }

    /**
     * Build comprehensive control flow edges for a method
     */
    private void buildControlFlowEdges(ExtractedMethod method, MethodNode methodNode) {
        // Enhanced branch point processing with detailed control flow
        for (ExtractedBranchPoint branchPoint : method.getBranchPoints()) {
            BranchPointNode branchNode = createBranchPointNode(branchPoint);

            // Set additional properties based on branch type
            enhanceBranchPointNode(branchPoint, branchNode);

            // Create HAS_BRANCHPOINT edge
            GraphEdge hasBranchEdge = new GraphEdge(methodNode, branchNode, EdgeType.HAS_BRANCHPOINT);
            hasBranchEdge.setProperty("bytecodeOffset", branchPoint.getBytecodeOffset());
            hasBranchEdge.setProperty("lineNo", branchPoint.getLineNo());
            edges.add(hasBranchEdge);

            // Create specific control flow edges
            createControlFlowEdges(branchPoint, branchNode, methodNode);
        }
    }

    /**
     * Enhance branch point node with type-specific properties
     */
    private void enhanceBranchPointNode(ExtractedBranchPoint branchPoint, BranchPointNode branchNode) {
        String branchType = branchPoint.getType();

        switch (branchType) {
            case "loop":
                branchNode.setLoopType("for"); // Could be enhanced to detect actual loop type
                branchNode.setLoopCondition(branchPoint.getCondition());
                break;
            case "switch":
                branchNode.setCaseLabels("case1,case2,default"); // Placeholder
                break;
            case "throw":
                branchNode.setExceptionType("java.lang.Exception"); // Could be enhanced
                break;
            case "return":
                branchNode.setReturnValue("value"); // Could be enhanced
                break;
        }
    }

    /**
     * Create specific control flow edges based on branch point type
     */
    private void createControlFlowEdges(ExtractedBranchPoint branchPoint, BranchPointNode branchNode, MethodNode methodNode) {
        String branchType = branchPoint.getType();

        switch (branchType) {
            case "if":
                createConditionalEdges(branchNode, methodNode);
                break;
            case "switch":
                createSwitchEdges(branchNode, methodNode);
                break;
            case "loop":
                createLoopEdges(branchNode, methodNode);
                break;
            case "return":
                createReturnEdges(branchNode, methodNode);
                break;
            case "throw":
                createThrowEdges(branchNode, methodNode);
                break;
        }
    }

    private void createConditionalEdges(BranchPointNode branchNode, MethodNode methodNode) {
        // Create TRUE_PATH edge
        GraphEdge truePath = new GraphEdge(branchNode, methodNode, EdgeType.TRUE_PATH);
        truePath.setProperty("pathType", "true");
        edges.add(truePath);

        // Create FALSE_PATH edge
        GraphEdge falsePath = new GraphEdge(branchNode, methodNode, EdgeType.FALSE_PATH);
        falsePath.setProperty("pathType", "false");
        edges.add(falsePath);
    }

    private void createSwitchEdges(BranchPointNode branchNode, MethodNode methodNode) {
        // Create CASE_PATH edges for switch cases
        GraphEdge casePath = new GraphEdge(branchNode, methodNode, EdgeType.CASE_PATH);
        casePath.setProperty("caseLabel", "default");
        edges.add(casePath);
    }

    private void createLoopEdges(BranchPointNode branchNode, MethodNode methodNode) {
        // Create LOOP_PATH edge (body of loop)
        GraphEdge loopPath = new GraphEdge(branchNode, methodNode, EdgeType.LOOP_PATH);
        loopPath.setProperty("loopType", branchNode.getLoopType());
        edges.add(loopPath);

        // Create EXIT_PATH edge (loop exit)
        GraphEdge exitPath = new GraphEdge(branchNode, methodNode, EdgeType.EXIT_PATH);
        exitPath.setProperty("exitType", "loop_exit");
        edges.add(exitPath);
    }

    private void createReturnEdges(BranchPointNode branchNode, MethodNode methodNode) {
        // Create RETURN_PATH edge
        GraphEdge returnPath = new GraphEdge(branchNode, methodNode, EdgeType.RETURN_PATH);
        if (branchNode.getReturnValue() != null) {
            returnPath.setProperty("returnValue", branchNode.getReturnValue());
        }
        edges.add(returnPath);
    }

    private void createThrowEdges(BranchPointNode branchNode, MethodNode methodNode) {
        // Create exception node
        ExceptionNode exceptionNode = new ExceptionNode(
            branchNode.getExceptionType(),
            methodNode.getSignature()
        );
        nodeCache.put(exceptionNode.getNodeType() + ":" + exceptionNode.getExceptionType() + ":" + methodNode.getSignature(), exceptionNode);

        // Create THROW_PATH edge
        GraphEdge throwPath = new GraphEdge(branchNode, exceptionNode, EdgeType.THROW_PATH);
        throwPath.setProperty("exceptionType", branchNode.getExceptionType());
        edges.add(throwPath);
    }

    /**
     * Build enhanced control flow edges with detailed analysis
     */
    private void buildEnhancedControlFlowEdges(ExtractedMethod method, MethodNode methodNode) {
        if (method.getBranchPoints() == null) {
            return;
        }

        for (ExtractedBranchPoint branchPoint : method.getBranchPoints()) {
            BranchPointNode branchNode = findBranchPointNode(branchPoint, methodNode);
            if (branchNode != null) {
                createEnhancedControlFlowEdges(branchPoint, branchNode, methodNode);
            }
        }
    }

    /**
     * Find the branch point node for a given extracted branch point
     */
    private BranchPointNode findBranchPointNode(ExtractedBranchPoint branchPoint, MethodNode methodNode) {
        String branchKey = "BranchPoint:" + branchPoint.getDeclaringMethod() + ":" + branchPoint.getBytecodeOffset();
        BranchPointNode node = (BranchPointNode) nodeCache.get(branchKey);

        if (node != null) {
            logger.debug("Found BranchPoint node for enhanced control flow: {}", branchKey);
        } else {
            logger.warn("BranchPoint node not found for key: {} (available keys: {})", branchKey, nodeCache.keySet().size());
        }

        return node;
    }

    /**
     * Create enhanced control flow edges based on branch point type
     */
    private void createEnhancedControlFlowEdges(ExtractedBranchPoint branchPoint, BranchPointNode branchNode, MethodNode methodNode) {
        String branchType = branchPoint.getType();

        switch (branchType) {
            case "if":
                createDetailedConditionalEdges(branchPoint, branchNode, methodNode);
                break;
            case "switch":
                createDetailedSwitchEdges(branchPoint, branchNode, methodNode);
                break;
            case "loop":
                createDetailedLoopEdges(branchPoint, branchNode, methodNode);
                break;
            case "return":
                createDetailedReturnEdges(branchPoint, branchNode, methodNode);
                break;
            case "throw":
                createDetailedThrowEdges(branchPoint, branchNode, methodNode);
                break;
            case "goto":
                createGotoEdges(branchPoint, branchNode, methodNode);
                break;
        }
    }

    private void createDetailedConditionalEdges(ExtractedBranchPoint branchPoint, BranchPointNode branchNode, MethodNode methodNode) {
        // Create TRUE_PATH edge
        GraphEdge truePath = new GraphEdge(branchNode, methodNode, EdgeType.TRUE_PATH);
        truePath.setProperty("condition", branchPoint.getCondition());
        truePath.setProperty("targetLabel", branchPoint.getTruePathLabel());
        edges.add(truePath);

        // Create FALSE_PATH edge
        GraphEdge falsePath = new GraphEdge(branchNode, methodNode, EdgeType.FALSE_PATH);
        falsePath.setProperty("condition", "!(" + branchPoint.getCondition() + ")");
        falsePath.setProperty("targetLabel", branchPoint.getFalsePathLabel());
        edges.add(falsePath);

        logger.debug("Created TRUE_PATH and FALSE_PATH edges for condition: {}", branchPoint.getCondition());
    }

    private void createDetailedSwitchEdges(ExtractedBranchPoint branchPoint, BranchPointNode branchNode, MethodNode methodNode) {
        // Create CASE_PATH edges for each case
        String caseLabels = branchPoint.getCaseLabels();
        if (caseLabels != null) {
            String[] cases = caseLabels.split(";");
            for (String caseLabel : cases) {
                if (!caseLabel.trim().isEmpty()) {
                    GraphEdge casePath = new GraphEdge(branchNode, methodNode, EdgeType.CASE_PATH);
                    casePath.setProperty("caseLabel", caseLabel.trim());
                    casePath.setProperty("switchCondition", branchPoint.getCondition());
                    edges.add(casePath);
                }
            }
        }
    }

    private void createDetailedLoopEdges(ExtractedBranchPoint branchPoint, BranchPointNode branchNode, MethodNode methodNode) {
        // Create LOOP_PATH edge (body of loop)
        GraphEdge loopPath = new GraphEdge(branchNode, methodNode, EdgeType.LOOP_PATH);
        loopPath.setProperty("loopCondition", branchPoint.getCondition());
        loopPath.setProperty("loopType", extractLoopType(branchPoint));
        edges.add(loopPath);

        // Create EXIT_PATH edge (loop exit)
        GraphEdge exitPath = new GraphEdge(branchNode, methodNode, EdgeType.EXIT_PATH);
        exitPath.setProperty("exitCondition", "!(" + branchPoint.getCondition() + ")");
        exitPath.setProperty("exitType", "loop_exit");
        edges.add(exitPath);
    }

    private void createDetailedReturnEdges(ExtractedBranchPoint branchPoint, BranchPointNode branchNode, MethodNode methodNode) {
        // Create RETURN_PATH edge
        GraphEdge returnPath = new GraphEdge(branchNode, methodNode, EdgeType.RETURN_PATH);
        if (branchPoint.getReturnValue() != null) {
            returnPath.setProperty("returnValue", branchPoint.getReturnValue());
        }
        returnPath.setProperty("returnType", "explicit");
        edges.add(returnPath);
    }

    private void createDetailedThrowEdges(ExtractedBranchPoint branchPoint, BranchPointNode branchNode, MethodNode methodNode) {
        // Create exception node
        ExceptionNode exceptionNode = new ExceptionNode(
            branchPoint.getExceptionType(),
            methodNode.getSignature()
        );
        String exceptionKey = "Exception:" + branchPoint.getExceptionType() + ":" + methodNode.getSignature();
        nodeCache.put(exceptionKey, exceptionNode);

        // Create THROW_PATH edge
        GraphEdge throwPath = new GraphEdge(branchNode, exceptionNode, EdgeType.THROW_PATH);
        throwPath.setProperty("exceptionType", branchPoint.getExceptionType());
        throwPath.setProperty("throwExpression", branchPoint.getCondition());
        edges.add(throwPath);
    }

    private void createGotoEdges(ExtractedBranchPoint branchPoint, BranchPointNode branchNode, MethodNode methodNode) {
        // Create FLOWS_TO edge for unconditional jumps
        GraphEdge flowsTo = new GraphEdge(branchNode, methodNode, EdgeType.FLOWS_TO);
        flowsTo.setProperty("jumpType", "unconditional");
        flowsTo.setProperty("targetLabel", branchPoint.getTruePathLabel());
        edges.add(flowsTo);
    }

    private String extractLoopType(ExtractedBranchPoint branchPoint) {
        String caseLabels = branchPoint.getCaseLabels();
        if (caseLabels != null && caseLabels.contains("loopType:")) {
            return caseLabels.substring(caseLabels.indexOf("loopType:") + 9);
        }
        return "while"; // default
    }

    /**
     * Process statements and create statement nodes with NEXT_STATEMENT edges
     */
    private void processStatements(List<ExtractedStatement> statements, MethodNode methodNode) {
        if (statements.isEmpty()) {
            return;
        }

        logger.debug("Processing {} statements for method: {}", statements.size(), methodNode.getSignature());

        StatementNode previousStatement = null;

        for (int i = 0; i < statements.size(); i++) {
            ExtractedStatement extractedStatement = statements.get(i);

            // Create statement node
            StatementNode statementNode = createStatementNode(extractedStatement);

            // Create NEXT_STATEMENT edge from previous statement
            if (previousStatement != null) {
                GraphEdge nextEdge = new GraphEdge(previousStatement, statementNode, EdgeType.NEXT_STATEMENT);
                nextEdge.setProperty("sequenceIndex", i - 1);
                edges.add(nextEdge);
            }

            // Create HAS_STATEMENT edge from method to statement
            GraphEdge hasStatement = new GraphEdge(methodNode, statementNode, EdgeType.FLOWS_TO);
            hasStatement.setProperty("statementIndex", i);
            edges.add(hasStatement);

            previousStatement = statementNode;
        }

        logger.debug("Created {} statement nodes and {} NEXT_STATEMENT edges",
                   statements.size(), statements.size() - 1);
    }

    /**
     * Create a statement node from extracted statement
     */
    private StatementNode createStatementNode(ExtractedStatement extractedStatement) {
        String statementKey = "Statement:" + extractedStatement.getDeclaringMethod() + ":" + extractedStatement.getBytecodeOffset();
        StatementNode statementNode = (StatementNode) nodeCache.get(statementKey);

        if (statementNode == null) {
            statementNode = new StatementNode(
                extractedStatement.getStatementType(),
                extractedStatement.getExpression(),
                extractedStatement.getDeclaringMethod()
            );

            statementNode.setLineNo(extractedStatement.getLineNo());
            statementNode.setBytecodeOffset(extractedStatement.getBytecodeOffset());
            statementNode.setSourceCode(extractedStatement.getSourceCode());

            nodeCache.put(statementKey, statementNode);
        }

        return statementNode;
    }

    /**
     * Process method override relationships
     */
    private void processMethodOverride(ExtractedMethod extractedMethod, MethodNode methodNode) {
        String overriddenSignature = extractedMethod.getOverrides();

        // Find the overridden method node
        MethodNode overriddenMethodNode = findMethodNode(overriddenSignature);

        if (overriddenMethodNode != null) {
            GraphEdge overrideEdge = new GraphEdge(methodNode, overriddenMethodNode, EdgeType.OVERRIDES);
            overrideEdge.setProperty("overriddenMethod", overriddenSignature);
            edges.add(overrideEdge);

            logger.debug("Created OVERRIDES edge: {} -> {}", methodNode.getSignature(), overriddenSignature);
        } else {
            logger.debug("Overridden method node not found for: {}", overriddenSignature);
        }
    }

    /**
     * Find a method node by signature
     */
    private MethodNode findMethodNode(String signature) {
        String methodKey = "Method:" + signature;
        return (MethodNode) nodeCache.get(methodKey);
    }
}
