package com.nanik.etl;

import com.nanik.etl.extraction.ExtractedClass;
import com.nanik.etl.extraction.SootExtractor;
import com.nanik.etl.loading.Neo4jLoader;
import com.nanik.etl.transformation.GraphBuilder;
import com.nanik.etl.transformation.GraphModel;
import org.apache.commons.cli.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

/**
 * Main ETL pipeline orchestrator
 */
public class JavaToGraphETL {
    private static final Logger logger = LoggerFactory.getLogger(JavaToGraphETL.class);
    
    public static void main(String[] args) {
        Options options = createOptions();
        CommandLineParser parser = new DefaultParser();
        
        try {
            CommandLine cmd = parser.parse(options, args);
            
            if (cmd.hasOption("help")) {
                printHelp(options);
                return;
            }
            
            // Validate required options
            if (!cmd.hasOption("artifact") || !cmd.hasOption("neo4j-uri")) {
                System.err.println("Missing required options. Use --help for usage information.");
                System.exit(1);
            }
            
            // Extract configuration
            ETLConfig config = extractConfig(cmd);
            
            // Run ETL pipeline
            runETL(config);
            
        } catch (ParseException e) {
            System.err.println("Error parsing command line: " + e.getMessage());
            printHelp(options);
            System.exit(1);
        } catch (Exception e) {
            logger.error("ETL pipeline failed", e);
            System.exit(1);
        }
    }
    
    private static Options createOptions() {
        Options options = new Options();
        
        options.addOption(Option.builder("a")
                .longOpt("artifact")
                .hasArg()
                .required()
                .desc("Path to JAR file or directory containing .class files")
                .build());
        
        options.addOption(Option.builder("g")
                .longOpt("gav")
                .hasArg()
                .desc("GAV coordinates (groupId:artifactId:version)")
                .build());
        
        options.addOption(Option.builder("u")
                .longOpt("neo4j-uri")
                .hasArg()
                .required()
                .desc("Neo4j database URI (e.g., bolt://localhost:7687)")
                .build());
        
        options.addOption(Option.builder("n")
                .longOpt("neo4j-username")
                .hasArg()
                .desc("Neo4j username (default: neo4j)")
                .build());
        
        options.addOption(Option.builder("p")
                .longOpt("neo4j-password")
                .hasArg()
                .desc("Neo4j password (default: password)")
                .build());
        
        options.addOption(Option.builder("c")
                .longOpt("clear")
                .desc("Clear database before loading")
                .build());
        
        options.addOption(Option.builder("s")
                .longOpt("stats")
                .desc("Print database statistics after loading")
                .build());
        
        options.addOption(Option.builder("h")
                .longOpt("help")
                .desc("Print this help message")
                .build());
        
        return options;
    }
    
    private static void printHelp(Options options) {
        HelpFormatter formatter = new HelpFormatter();
        formatter.printHelp("java-to-graph-etl", 
                           "Extract Java bytecode and load into Neo4j graph database", 
                           options, 
                           "\nExample: java -jar etl.jar -a myapp.jar -g com.example:myapp:1.0 -u bolt://localhost:7687");
    }
    
    private static ETLConfig extractConfig(CommandLine cmd) {
        ETLConfig config = new ETLConfig();
        
        config.artifactPath = cmd.getOptionValue("artifact");
        config.gav = cmd.getOptionValue("gav", deriveGavFromPath(config.artifactPath));
        config.neo4jUri = cmd.getOptionValue("neo4j-uri");
        config.neo4jUsername = cmd.getOptionValue("neo4j-username", "neo4j");
        config.neo4jPassword = cmd.getOptionValue("neo4j-password", "password");
        config.clearDatabase = cmd.hasOption("clear");
        config.printStats = cmd.hasOption("stats");
        
        return config;
    }
    
    private static String deriveGavFromPath(String artifactPath) {
        File file = new File(artifactPath);
        String name = file.getName();
        if (name.endsWith(".jar")) {
            name = name.substring(0, name.length() - 4);
        }
        return "unknown:" + name + ":1.0";
    }
    
    private static void runETL(ETLConfig config) throws Exception {
        logger.info("Starting Java-to-Graph ETL pipeline");
        logger.info("Artifact: {}", config.artifactPath);
        logger.info("GAV: {}", config.gav);
        logger.info("Neo4j URI: {}", config.neo4jUri);
        
        // Validate artifact path
        if (!Files.exists(Paths.get(config.artifactPath))) {
            throw new IllegalArgumentException("Artifact path does not exist: " + config.artifactPath);
        }
        
        // Parse GAV
        String[] gavParts = config.gav.split(":");
        if (gavParts.length != 3) {
            throw new IllegalArgumentException("Invalid GAV format. Expected groupId:artifactId:version");
        }
        String artifactGav = gavParts[0] + ":" + gavParts[1];
        String artifactVersion = gavParts[2];
        
        // Initialize Neo4j loader
        try (Neo4jLoader neo4jLoader = new Neo4jLoader(config.neo4jUri, config.neo4jUsername, config.neo4jPassword)) {
            
            // Initialize database
            neo4jLoader.initializeDatabase();
            
            // Clear database if requested
            if (config.clearDatabase) {
                neo4jLoader.clearDatabase();
            }
            
            // Phase 1: Extract
            logger.info("Phase 1: Extracting bytecode using Soot");
            SootExtractor extractor = new SootExtractor(config.artifactPath, config.gav);
            extractor.initialize();
            List<ExtractedClass> extractedClasses = extractor.extractClasses();
            logger.info("Extracted {} classes", extractedClasses.size());
            
            // Phase 2: Transform
            logger.info("Phase 2: Transforming to graph model");
            GraphBuilder graphBuilder = new GraphBuilder();
            GraphModel graphModel = graphBuilder.buildGraph(artifactGav, artifactVersion, extractedClasses);
            logger.info("Built graph with {} nodes and {} edges", 
                       graphModel.getNodeCount(), graphModel.getEdgeCount());
            
            // Phase 3: Load
            logger.info("Phase 3: Loading into Neo4j");
            neo4jLoader.loadGraph(graphModel);
            
            // Print statistics if requested
            if (config.printStats) {
                Neo4jLoader.DatabaseStats stats = neo4jLoader.getStats();
                logger.info("Database statistics: {}", stats);
            }
            
            logger.info("ETL pipeline completed successfully");
        }
    }
    
    private static class ETLConfig {
        String artifactPath;
        String gav;
        String neo4jUri;
        String neo4jUsername;
        String neo4jPassword;
        boolean clearDatabase;
        boolean printStats;
    }
}
