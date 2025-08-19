package com.nanik.etl.transformation;

import com.nanik.etl.model.GraphEdge;
import com.nanik.etl.model.GraphNode;

import java.util.List;

/**
 * Represents the complete graph model with nodes and edges
 */
public class GraphModel {
    private List<GraphNode> nodes;
    private List<GraphEdge> edges;
    
    public List<GraphNode> getNodes() {
        return nodes;
    }
    
    public void setNodes(List<GraphNode> nodes) {
        this.nodes = nodes;
    }
    
    public List<GraphEdge> getEdges() {
        return edges;
    }
    
    public void setEdges(List<GraphEdge> edges) {
        this.edges = edges;
    }
    
    public int getNodeCount() {
        return nodes != null ? nodes.size() : 0;
    }
    
    public int getEdgeCount() {
        return edges != null ? edges.size() : 0;
    }
}
