package com.nanik.etl.extraction;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import soot.*;
import soot.jimple.*;
import soot.options.Options;
import soot.tagkit.*;
import soot.toolkits.graph.ExceptionalUnitGraph;
import soot.toolkits.graph.MHGDominatorsFinder;
import soot.util.Chain;

import java.io.File;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Extracts bytecode information using Soot framework
 */
public class SootExtractor {
    private static final Logger logger = LoggerFactory.getLogger(SootExtractor.class);
    
    private final String artifactPath;
    private final String artifactId;
    private boolean initialized = false;
    
    public SootExtractor(String artifactPath, String artifactId) {
        this.artifactPath = artifactPath;
        this.artifactId = artifactId;
    }
    
    /**
     * Initialize Soot with the given artifact
     */
    public void initialize() {
        if (initialized) {
            return;
        }
        
        logger.info("Initializing Soot for artifact: {}", artifactPath);
        
        // Reset Soot
        G.reset();
        
        // Configure Soot options
        Options.v().set_allow_phantom_refs(true);
        Options.v().set_whole_program(true);
        Options.v().set_app(true);
        Options.v().set_keep_line_number(true);
        Options.v().set_keep_offset(true);
        Options.v().set_output_format(Options.output_format_none);
        
        // Set classpath - for Java 11+ we need to use a different approach
        String javaClasspath = System.getProperty("java.class.path");
        String classpath = javaClasspath;

        if (new File(artifactPath).isDirectory()) {
            classpath = artifactPath + File.pathSeparator + classpath;
            Options.v().set_process_dir(Collections.singletonList(artifactPath));
        } else {
            classpath = artifactPath + File.pathSeparator + classpath;
            Options.v().set_process_dir(Collections.singletonList(artifactPath));
        }

        Options.v().set_soot_classpath(classpath);
        Options.v().set_prepend_classpath(true);

        // For Java 11+, we need to allow phantom refs for system classes
        Options.v().set_allow_phantom_refs(true);
        Options.v().set_no_bodies_for_excluded(true);

        // CRITICAL: Configure Soot to load method bodies
        Options.v().set_src_prec(Options.src_prec_class);
        Options.v().set_full_resolver(true);

        // Load and set main class (if any)
        Scene.v().loadNecessaryClasses();

        // CRITICAL: Force load method bodies for application classes
        forceLoadMethodBodies();
        
        initialized = true;
        logger.info("Soot initialization completed");
    }
    
    /**
     * Extract all classes from the artifact
     */
    public List<ExtractedClass> extractClasses() {
        ensureInitialized();
        
        List<ExtractedClass> extractedClasses = new ArrayList<>();
        Chain<SootClass> classes = Scene.v().getApplicationClasses();
        
        logger.info("Extracting {} classes", classes.size());
        
        for (SootClass sootClass : classes) {
            try {
                ExtractedClass extractedClass = extractClass(sootClass);
                extractedClasses.add(extractedClass);
            } catch (Exception e) {
                logger.warn("Failed to extract class: {}", sootClass.getName(), e);
            }
        }
        
        logger.info("Extracted {} classes successfully", extractedClasses.size());
        return extractedClasses;
    }
    
    private ExtractedClass extractClass(SootClass sootClass) {
        ExtractedClass extractedClass = new ExtractedClass();
        extractedClass.setFqn(sootClass.getName());
        extractedClass.setArtifactRef(artifactId);
        extractedClass.setPackageName(sootClass.getPackageName());
        extractedClass.setModifiers(getModifiers(sootClass.getModifiers()));
        extractedClass.setSynthetic(sootClass.getName().contains("$"));
        
        // Determine class type
        if (sootClass.isInterface()) {
            extractedClass.setType("interface");
        } else if (sootClass.isEnum()) {
            extractedClass.setType("enum");
        } else {
            extractedClass.setType("class");
        }
        
        // Extract superclass and interfaces
        if (sootClass.hasSuperclass()) {
            extractedClass.setSuperClass(sootClass.getSuperclass().getName());
        }
        
        List<String> interfaces = sootClass.getInterfaces().stream()
                .map(SootClass::getName)
                .collect(Collectors.toList());
        extractedClass.setInterfaces(interfaces);
        
        // Extract methods
        List<ExtractedMethod> methods = new ArrayList<>();
        for (SootMethod method : sootClass.getMethods()) {
            try {
                ExtractedMethod extractedMethod = extractMethod(method);
                methods.add(extractedMethod);
            } catch (Exception e) {
                logger.warn("Failed to extract method: {}.{}", sootClass.getName(), method.getName(), e);
            }
        }
        extractedClass.setMethods(methods);
        
        // Extract fields
        List<ExtractedField> fields = new ArrayList<>();
        for (SootField field : sootClass.getFields()) {
            try {
                ExtractedField extractedField = extractField(field);
                fields.add(extractedField);
            } catch (Exception e) {
                logger.warn("Failed to extract field: {}.{}", sootClass.getName(), field.getName(), e);
            }
        }
        extractedClass.setFields(fields);

        // Extract annotations
        List<String> annotations = extractAnnotationsFromClass(sootClass);
        extractedClass.setAnnotations(annotations);

        return extractedClass;
    }
    
    private ExtractedMethod extractMethod(SootMethod method) {
        ExtractedMethod extractedMethod = new ExtractedMethod();
        extractedMethod.setName(method.getName());
        extractedMethod.setSignature(method.getSignature());
        extractedMethod.setDeclaringClass(method.getDeclaringClass().getName());
        extractedMethod.setModifiers(getModifiers(method.getModifiers()));
        extractedMethod.setReturnType(method.getReturnType().toString());
        extractedMethod.setStatic(method.isStatic());
        extractedMethod.setSynthetic(method.getName().contains("$"));
        extractedMethod.setConstructor(method.isConstructor());
        
        // Extract parameter types
        List<String> paramTypes = method.getParameterTypes().stream()
                .map(Type::toString)
                .collect(Collectors.toList());
        extractedMethod.setParamTypes(paramTypes);
        
        // Extract exceptions
        List<String> exceptions = method.getExceptions().stream()
                .map(SootClass::getName)
                .collect(Collectors.toList());
        extractedMethod.setThrows(exceptions);
        
        // Extract method body analysis if available
        if (method.hasActiveBody()) {
            try {
                logger.debug("Analyzing method body for: {}", method.getSignature());
                analyzeMethodBody(method, extractedMethod);
                logger.debug("Extracted {} calls and {} branch points for method: {}",
                           extractedMethod.getCalls() != null ? extractedMethod.getCalls().size() : 0,
                           extractedMethod.getBranchPoints() != null ? extractedMethod.getBranchPoints().size() : 0,
                           method.getSignature());
            } catch (Exception e) {
                logger.error("Failed to analyze method body for: {}", method.getSignature(), e);
            }
        } else {
            logger.debug("Method has no active body: {}", method.getSignature());
        }

        // Detect method overrides
        String overriddenMethod = detectMethodOverride(method);
        if (overriddenMethod != null) {
            extractedMethod.setOverrides(overriddenMethod);
        }

        return extractedMethod;
    }
    
    private void analyzeMethodBody(SootMethod method, ExtractedMethod extractedMethod) {
        Body body = method.getActiveBody();
        ExceptionalUnitGraph cfg = new ExceptionalUnitGraph(body);

        List<ExtractedCall> calls = new ArrayList<>();
        List<ExtractedBranchPoint> branchPoints = new ArrayList<>();

        logger.debug("Analyzing {} units in method: {}", body.getUnits().size(), method.getSignature());

        for (Unit unit : body.getUnits()) {
            logger.debug("Processing unit: {} (type: {})", unit, unit.getClass().getSimpleName());

            // Extract calls
            if (unit instanceof InvokeStmt || unit instanceof AssignStmt) {
                int beforeSize = calls.size();
                extractCallsFromUnit(unit, calls);
                if (calls.size() > beforeSize) {
                    logger.debug("Extracted call from unit: {}", unit);
                }
            }

            // Extract branch points (including loops)
            if (unit instanceof IfStmt || unit instanceof SwitchStmt ||
                unit instanceof ReturnStmt || unit instanceof ThrowStmt ||
                unit instanceof GotoStmt) {
                ExtractedBranchPoint branchPoint = extractBranchPoint(unit, method);
                if (branchPoint != null) {
                    branchPoints.add(branchPoint);
                    logger.debug("Extracted branch point from unit: {}", unit);
                }
            }

            // Extract loop constructs by analyzing control flow
            if (unit instanceof IfStmt) {
                ExtractedBranchPoint loopBranch = detectLoopConstruct(unit, method, body);
                if (loopBranch != null) {
                    branchPoints.add(loopBranch);
                    logger.debug("Detected loop construct at: {}", unit);
                }
            }
        }

        logger.debug("Final extraction results - Calls: {}, Branch Points: {}", calls.size(), branchPoints.size());

        // Extract detailed statements for comprehensive analysis
        List<ExtractedStatement> statements = extractDetailedStatements(method, body);

        extractedMethod.setCalls(calls);
        extractedMethod.setBranchPoints(branchPoints);
        extractedMethod.setStatements(statements);

        logger.debug("Final extraction results - Calls: {}, Branch Points: {}, Statements: {}",
                   calls.size(), branchPoints.size(), statements.size());
    }

    /**
     * Extract detailed statement-level information
     */
    private List<ExtractedStatement> extractDetailedStatements(SootMethod method, Body body) {
        List<ExtractedStatement> statements = new ArrayList<>();

        int statementIndex = 0;
        for (Unit unit : body.getUnits()) {
            ExtractedStatement stmt = analyzeStatementUnit(unit, method.getSignature(), statementIndex);
            if (stmt != null) {
                statements.add(stmt);
            }
            statementIndex++;
        }

        return statements;
    }

    /**
     * Analyze a single unit as a statement
     */
    private ExtractedStatement analyzeStatementUnit(Unit unit, String methodSignature, int index) {
        String statementType = determineStatementType(unit);
        ExtractedStatement stmt = new ExtractedStatement(statementType, unit.toString(), methodSignature);

        stmt.setLineNo(getLineNumber(unit));
        stmt.setBytecodeOffset(index);
        stmt.setSourceCode(unit.toString());

        // Set statement-specific properties
        if (unit instanceof AssignStmt) {
            AssignStmt assignStmt = (AssignStmt) unit;
            stmt.setExpression(assignStmt.getRightOp().toString());
        } else if (unit instanceof InvokeStmt) {
            InvokeStmt invokeStmt = (InvokeStmt) unit;
            stmt.setExpression(invokeStmt.getInvokeExpr().toString());
        } else if (unit instanceof IfStmt) {
            IfStmt ifStmt = (IfStmt) unit;
            stmt.setCondition(ifStmt.getCondition().toString());
        } else if (unit instanceof ReturnStmt) {
            ReturnStmt returnStmt = (ReturnStmt) unit;
            if (returnStmt.getOp() != null) {
                stmt.setReturnValue(returnStmt.getOp().toString());
            }
        } else if (unit instanceof ThrowStmt) {
            ThrowStmt throwStmt = (ThrowStmt) unit;
            stmt.setExceptionType(throwStmt.getOp().getType().toString());
        }

        return stmt;
    }

    /**
     * Determine the type of statement
     */
    private String determineStatementType(Unit unit) {
        if (unit instanceof AssignStmt) {
            return "assignment";
        } else if (unit instanceof InvokeStmt) {
            return "call";
        } else if (unit instanceof IfStmt) {
            return "if";
        } else if (unit instanceof ReturnStmt || unit instanceof ReturnVoidStmt) {
            return "return";
        } else if (unit instanceof ThrowStmt) {
            return "throw";
        } else if (unit instanceof GotoStmt) {
            return "goto";
        } else if (unit instanceof SwitchStmt) {
            return "switch";
        } else if (unit instanceof IdentityStmt) {
            return "identity";
        } else {
            return "other";
        }
    }
    
    private void extractCallsFromUnit(Unit unit, List<ExtractedCall> calls) {
        InvokeExpr invokeExpr = null;

        if (unit instanceof InvokeStmt) {
            invokeExpr = ((InvokeStmt) unit).getInvokeExpr();
        } else if (unit instanceof AssignStmt) {
            Value rightOp = ((AssignStmt) unit).getRightOp();
            if (rightOp instanceof InvokeExpr) {
                invokeExpr = (InvokeExpr) rightOp;
            }
        }

        if (invokeExpr != null) {
            ExtractedCall call = createDetailedExtractedCall(invokeExpr, unit);
            calls.add(call);
        }
    }

    /**
     * Create detailed call information with proper type classification
     */
    private ExtractedCall createDetailedExtractedCall(InvokeExpr invokeExpr, Unit unit) {
        ExtractedCall call = new ExtractedCall();

        // Basic call information
        call.setTargetMethod(invokeExpr.getMethod().getSignature());
        call.setTargetClass(invokeExpr.getMethod().getDeclaringClass().getName());
        call.setMethodName(invokeExpr.getMethod().getName());
        call.setCallSite(unit.toString());
        call.setLineNumber(getLineNumber(unit));

        // Detailed call type classification
        if (invokeExpr instanceof StaticInvokeExpr) {
            call.setType("STATIC");
            call.setCallType("static");
        } else if (invokeExpr instanceof VirtualInvokeExpr) {
            call.setType("INSTANCE");
            call.setCallType("virtual");
        } else if (invokeExpr instanceof SpecialInvokeExpr) {
            SpecialInvokeExpr specialInvoke = (SpecialInvokeExpr) invokeExpr;
            if (specialInvoke.getMethod().getName().equals("<init>")) {
                call.setType("CONSTRUCTOR");
                call.setCallType("constructor");
            } else {
                call.setType("SPECIAL");
                call.setCallType("special"); // super calls, private methods
            }
        } else if (invokeExpr instanceof InterfaceInvokeExpr) {
            call.setType("INTERFACE");
            call.setCallType("interface");
        } else {
            call.setType("UNKNOWN");
            call.setCallType("unknown");
        }

        // Additional properties
        call.setArgumentCount(invokeExpr.getArgCount());
        call.setReturnType(invokeExpr.getMethod().getReturnType().toString());

        return call;
    }
    
    private ExtractedBranchPoint extractBranchPoint(Unit unit, SootMethod method) {
        ExtractedBranchPoint branchPoint = new ExtractedBranchPoint();
        branchPoint.setDeclaringMethod(method.getSignature());
        branchPoint.setLineNo(getLineNumber(unit));
        branchPoint.setBytecodeOffset(getBytecodeOffset(unit, method));

        if (unit instanceof IfStmt) {
            IfStmt ifStmt = (IfStmt) unit;
            branchPoint.setType("if");
            branchPoint.setCondition(ifStmt.getCondition().toString());

            // Extract target labels for true/false paths
            Unit target = ifStmt.getTarget();
            branchPoint.setTruePathLabel(target.toString());

            // Find the next unit for false path
            Body body = method.getActiveBody();
            Chain<Unit> units = body.getUnits();
            Unit nextUnit = units.getSuccOf(unit);
            if (nextUnit != null) {
                branchPoint.setFalsePathLabel(nextUnit.toString());
            }

        } else if (unit instanceof TableSwitchStmt) {
            TableSwitchStmt switchStmt = (TableSwitchStmt) unit;
            branchPoint.setType("switch");
            branchPoint.setCondition(switchStmt.getKey().toString());

            // Extract case information
            StringBuilder caseInfo = new StringBuilder();
            for (int i = switchStmt.getLowIndex(); i <= switchStmt.getHighIndex(); i++) {
                Unit target = switchStmt.getTarget(i - switchStmt.getLowIndex());
                caseInfo.append("case ").append(i).append(": ").append(target.toString()).append("; ");
            }
            branchPoint.setCaseLabels(caseInfo.toString());

        } else if (unit instanceof LookupSwitchStmt) {
            LookupSwitchStmt switchStmt = (LookupSwitchStmt) unit;
            branchPoint.setType("switch");
            branchPoint.setCondition(switchStmt.getKey().toString());

            // Extract case information
            StringBuilder caseInfo = new StringBuilder();
            for (int i = 0; i < switchStmt.getTargetCount(); i++) {
                int lookupValue = switchStmt.getLookupValue(i);
                Unit target = switchStmt.getTarget(i);
                caseInfo.append("case ").append(lookupValue).append(": ").append(target.toString()).append("; ");
            }
            branchPoint.setCaseLabels(caseInfo.toString());

        } else if (unit instanceof ReturnStmt) {
            ReturnStmt returnStmt = (ReturnStmt) unit;
            branchPoint.setType("return");
            if (returnStmt.getOp() != null) {
                branchPoint.setReturnValue(returnStmt.getOp().toString());
            }

        } else if (unit instanceof ReturnVoidStmt) {
            branchPoint.setType("return");
            branchPoint.setReturnValue("void");

        } else if (unit instanceof ThrowStmt) {
            ThrowStmt throwStmt = (ThrowStmt) unit;
            branchPoint.setType("throw");
            branchPoint.setExceptionType(throwStmt.getOp().getType().toString());
            branchPoint.setCondition(throwStmt.getOp().toString());

            // Enhanced exception analysis
            Value thrownValue = throwStmt.getOp();
            if (thrownValue instanceof NewExpr) {
                NewExpr newExpr = (NewExpr) thrownValue;
                branchPoint.setExceptionType(newExpr.getType().toString());
            } else if (thrownValue instanceof Local) {
                Local local = (Local) thrownValue;
                branchPoint.setExceptionType(local.getType().toString());
            }

        } else if (unit instanceof GotoStmt) {
            GotoStmt gotoStmt = (GotoStmt) unit;
            branchPoint.setType("goto");
            branchPoint.setCondition("unconditional");
            branchPoint.setTruePathLabel(gotoStmt.getTarget().toString());
        }

        return branchPoint;
    }
    
    private ExtractedField extractField(SootField field) {
        ExtractedField extractedField = new ExtractedField();
        extractedField.setName(field.getName());
        extractedField.setType(field.getType().toString());
        extractedField.setDeclaringClass(field.getDeclaringClass().getName());
        extractedField.setModifiers(getModifiers(field.getModifiers()));
        extractedField.setSynthetic(field.getName().contains("$"));
        
        return extractedField;
    }
    
    private List<String> getModifiers(int modifiers) {
        List<String> modifierList = new ArrayList<>();
        if (Modifier.isPublic(modifiers)) modifierList.add("public");
        if (Modifier.isPrivate(modifiers)) modifierList.add("private");
        if (Modifier.isProtected(modifiers)) modifierList.add("protected");
        if (Modifier.isStatic(modifiers)) modifierList.add("static");
        if (Modifier.isFinal(modifiers)) modifierList.add("final");
        if (Modifier.isAbstract(modifiers)) modifierList.add("abstract");
        if (Modifier.isSynchronized(modifiers)) modifierList.add("synchronized");
        if (Modifier.isVolatile(modifiers)) modifierList.add("volatile");
        if (Modifier.isTransient(modifiers)) modifierList.add("transient");
        if (Modifier.isNative(modifiers)) modifierList.add("native");
        return modifierList;
    }
    
    private void ensureInitialized() {
        if (!initialized) {
            initialize();
        }
    }

    /**
     * Extract detailed control flow information from a method
     */
    public List<ExtractedStatement> extractControlFlow(SootMethod method) {
        List<ExtractedStatement> statements = new ArrayList<>();

        if (!method.hasActiveBody()) {
            return statements;
        }

        Body body = method.getActiveBody();
        ExceptionalUnitGraph cfg = new ExceptionalUnitGraph(body);

        for (Unit unit : body.getUnits()) {
            ExtractedStatement stmt = analyzeUnit(unit, method.getSignature());
            if (stmt != null) {
                statements.add(stmt);
            }
        }

        return statements;
    }

    /**
     * Analyze a single unit (statement) for control flow information
     */
    private ExtractedStatement analyzeUnit(Unit unit, String methodSignature) {
        if (unit instanceof IfStmt) {
            IfStmt ifStmt = (IfStmt) unit;
            ExtractedStatement stmt = new ExtractedStatement("if", ifStmt.toString(), methodSignature);
            stmt.setCondition(ifStmt.getCondition().toString());
            return stmt;

        } else if (unit instanceof TableSwitchStmt) {
            TableSwitchStmt switchStmt = (TableSwitchStmt) unit;
            ExtractedStatement stmt = new ExtractedStatement("switch", switchStmt.toString(), methodSignature);
            stmt.setCondition(switchStmt.getKey().toString());
            return stmt;

        } else if (unit instanceof LookupSwitchStmt) {
            LookupSwitchStmt switchStmt = (LookupSwitchStmt) unit;
            ExtractedStatement stmt = new ExtractedStatement("switch", switchStmt.toString(), methodSignature);
            stmt.setCondition(switchStmt.getKey().toString());
            return stmt;

        } else if (unit instanceof GotoStmt) {
            GotoStmt gotoStmt = (GotoStmt) unit;
            ExtractedStatement stmt = new ExtractedStatement("goto", gotoStmt.toString(), methodSignature);
            return stmt;

        } else if (unit instanceof ReturnStmt) {
            ReturnStmt returnStmt = (ReturnStmt) unit;
            ExtractedStatement stmt = new ExtractedStatement("return", returnStmt.toString(), methodSignature);
            if (returnStmt.getOp() != null) {
                stmt.setReturnValue(returnStmt.getOp().toString());
            }
            return stmt;

        } else if (unit instanceof ReturnVoidStmt) {
            ReturnVoidStmt returnStmt = (ReturnVoidStmt) unit;
            ExtractedStatement stmt = new ExtractedStatement("return", returnStmt.toString(), methodSignature);
            return stmt;

        } else if (unit instanceof ThrowStmt) {
            ThrowStmt throwStmt = (ThrowStmt) unit;
            ExtractedStatement stmt = new ExtractedStatement("throw", throwStmt.toString(), methodSignature);
            stmt.setExceptionType(throwStmt.getOp().getType().toString());
            return stmt;

        } else if (unit instanceof InvokeStmt) {
            InvokeStmt invokeStmt = (InvokeStmt) unit;
            ExtractedStatement stmt = new ExtractedStatement("call", invokeStmt.toString(), methodSignature);
            return stmt;

        } else if (unit instanceof AssignStmt) {
            AssignStmt assignStmt = (AssignStmt) unit;
            ExtractedStatement stmt = new ExtractedStatement("assignment", assignStmt.toString(), methodSignature);
            return stmt;
        }

        return null;
    }

    private int getLineNumber(Unit unit) {
        // Try to get line number from tags
        for (Tag tag : unit.getTags()) {
            if (tag instanceof LineNumberTag) {
                return ((LineNumberTag) tag).getLineNumber();
            }
        }
        return -1; // Unknown line number
    }

    private int getBytecodeOffset(Unit unit, SootMethod method) {
        if (!method.hasActiveBody()) {
            return -1;
        }

        Body body = method.getActiveBody();
        Chain<Unit> units = body.getUnits();
        int offset = 0;

        for (Unit u : units) {
            if (u.equals(unit)) {
                return offset;
            }
            offset++;
        }

        return -1; // Unit not found
    }

    /**
     * Force load method bodies for application classes
     */
    private void forceLoadMethodBodies() {
        logger.debug("Force loading method bodies for application classes");

        // Create a copy of the collection to avoid ConcurrentModificationException
        List<SootClass> applicationClasses = new ArrayList<>(Scene.v().getApplicationClasses());

        for (SootClass sootClass : applicationClasses) {
            if (sootClass.isApplicationClass()) {
                logger.debug("Loading method bodies for class: {}", sootClass.getName());

                // Create a copy of methods to avoid ConcurrentModificationException
                List<SootMethod> methods = new ArrayList<>(sootClass.getMethods());

                for (SootMethod method : methods) {
                    if (method.isConcrete() && !method.hasActiveBody()) {
                        try {
                            method.retrieveActiveBody();
                            logger.debug("Loaded body for method: {}", method.getSignature());
                        } catch (Exception e) {
                            logger.debug("Could not load body for method: {} - {}", method.getSignature(), e.getMessage());
                        }
                    }
                }
            }
        }

        logger.debug("Completed force loading method bodies");
    }

    /**
     * Detect loop constructs using proper control flow graph analysis
     */
    private ExtractedBranchPoint detectLoopConstruct(Unit unit, SootMethod method, Body body) {
        if (!(unit instanceof IfStmt)) {
            return null;
        }

        IfStmt ifStmt = (IfStmt) unit;
        Unit target = ifStmt.getTarget();

        // Use dominance analysis to detect natural loops
        ExceptionalUnitGraph cfg = new ExceptionalUnitGraph(body);
        MHGDominatorsFinder<Unit> dominators = new MHGDominatorsFinder<>(cfg);

        // Check if target dominates the if statement (back edge = loop)
        boolean isLoop = false;
        String loopType = "while";

        try {
            if (dominators.isDominatedBy(unit, target)) {
                isLoop = true;

                // Analyze loop pattern to determine type
                String condition = ifStmt.getCondition().toString();
                if (condition.contains("$i") && (condition.contains("<") || condition.contains(">"))) {
                    loopType = "for";
                } else if (condition.contains("!=") || condition.contains("==")) {
                    loopType = "do-while";
                } else {
                    loopType = "while";
                }
            }
        } catch (Exception e) {
            // Fallback to simple heuristic
            Chain<Unit> units = body.getUnits();
            boolean targetBeforeCurrent = false;
            for (Unit u : units) {
                if (u.equals(target)) {
                    targetBeforeCurrent = true;
                }
                if (u.equals(unit)) {
                    break;
                }
            }
            isLoop = targetBeforeCurrent;
        }

        if (isLoop) {
            ExtractedBranchPoint loopBranch = new ExtractedBranchPoint();
            loopBranch.setType("loop");
            loopBranch.setCondition(ifStmt.getCondition().toString());
            loopBranch.setDeclaringMethod(method.getSignature());
            loopBranch.setLineNo(getLineNumber(unit));
            loopBranch.setBytecodeOffset(getBytecodeOffset(unit, method));
            loopBranch.setTruePathLabel("loop_body");
            loopBranch.setFalsePathLabel("loop_exit");

            // Set loop-specific properties
            loopBranch.setCaseLabels("loopType:" + loopType);

            return loopBranch;
        }

        return null;
    }

    /**
     * Extract annotations from a class
     */
    private List<String> extractAnnotationsFromClass(SootClass sootClass) {
        List<String> annotations = new ArrayList<>();

        for (Tag tag : sootClass.getTags()) {
            if (tag instanceof VisibilityAnnotationTag) {
                VisibilityAnnotationTag annotationTag = (VisibilityAnnotationTag) tag;
                for (AnnotationTag annotation : annotationTag.getAnnotations()) {
                    annotations.add(annotation.getType());
                }
            }
        }

        return annotations;
    }

    /**
     * Extract annotations from a method
     */
    private List<String> extractAnnotationsFromMethod(SootMethod method) {
        List<String> annotations = new ArrayList<>();

        for (Tag tag : method.getTags()) {
            if (tag instanceof VisibilityAnnotationTag) {
                VisibilityAnnotationTag annotationTag = (VisibilityAnnotationTag) tag;
                for (AnnotationTag annotation : annotationTag.getAnnotations()) {
                    annotations.add(annotation.getType());
                }
            }
        }

        return annotations;
    }

    /**
     * Extract annotations from a field
     */
    private List<String> extractAnnotationsFromField(SootField field) {
        List<String> annotations = new ArrayList<>();

        for (Tag tag : field.getTags()) {
            if (tag instanceof VisibilityAnnotationTag) {
                VisibilityAnnotationTag annotationTag = (VisibilityAnnotationTag) tag;
                for (AnnotationTag annotation : annotationTag.getAnnotations()) {
                    annotations.add(annotation.getType());
                }
            }
        }

        return annotations;
    }

    /**
     * Detect if a method overrides a parent method
     */
    private String detectMethodOverride(SootMethod method) {
        SootClass declaringClass = method.getDeclaringClass();

        // Check superclass methods
        if (declaringClass.hasSuperclass()) {
            SootClass superClass = declaringClass.getSuperclass();
            SootMethod overriddenMethod = findMatchingMethod(superClass, method);
            if (overriddenMethod != null) {
                return overriddenMethod.getSignature();
            }
        }

        // Check interface methods
        for (SootClass interfaceClass : declaringClass.getInterfaces()) {
            SootMethod interfaceMethod = findMatchingMethod(interfaceClass, method);
            if (interfaceMethod != null) {
                return interfaceMethod.getSignature();
            }
        }

        return null;
    }

    /**
     * Find a matching method in a class (same name and parameter types)
     */
    private SootMethod findMatchingMethod(SootClass targetClass, SootMethod method) {
        try {
            // Look for method with same name and parameter types
            for (SootMethod targetMethod : targetClass.getMethods()) {
                if (targetMethod.getName().equals(method.getName()) &&
                    targetMethod.getParameterTypes().equals(method.getParameterTypes())) {
                    return targetMethod;
                }
            }
        } catch (Exception e) {
            // Ignore errors when checking phantom classes
            logger.debug("Error checking method override in class: {}", targetClass.getName());
        }

        return null;
    }
}
