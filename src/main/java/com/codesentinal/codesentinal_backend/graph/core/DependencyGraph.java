package com.codesentinal.codesentinal_backend.graph.core;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

import com.codesentinal.codesentinal_backend.graph.model.EdgeType;
import com.codesentinal.codesentinal_backend.graph.model.GraphEdge;
import com.codesentinal.codesentinal_backend.graph.model.GraphNode;

public class DependencyGraph {

    // Store all nodes

    private final Map<String, GraphNode> nodes =
            new HashMap<>();

    // Store all unique typed edges

    private final Set<GraphEdge> edges =
            new HashSet<>();

    // Store outgoing relationships

    private final Map<String, Set<String>> forwardGraph =
            new HashMap<>();

    // Store incoming relationships

    private final Map<String, Set<String>> reverseGraph =
            new HashMap<>();


    // 1. Add a node

    public void addNode(GraphNode node) {

        Objects.requireNonNull(node, "Node cannot be null");

        GraphNode existingNode =
                nodes.putIfAbsent(node.id(), node);

        if (existingNode != null &&
                !existingNode.equals(node)) {

            throw new IllegalArgumentException(
                    "Conflicting node ID: " + node.id()
            );
        }

        forwardGraph.computeIfAbsent(
                node.id(),
                key -> new HashSet<>()
        );

        reverseGraph.computeIfAbsent(
                node.id(),
                key -> new HashSet<>()
        );
    }


    // 2. Add an edge

    public void addEdge(GraphEdge edge) {

        Objects.requireNonNull(edge, "Edge cannot be null");

        String source = edge.sourceId();

        String target = edge.targetId();

        if (!nodes.containsKey(source)) {

            throw new IllegalArgumentException(
                    "Source node does not exist: " + source
            );
        }

        if (!nodes.containsKey(target)) {

            throw new IllegalArgumentException(
                    "Target node does not exist: " + target
            );
        }

        if (!edges.add(edge)) {
            return;
        }

        forwardGraph.get(source).add(target);

        reverseGraph.get(target).add(source);
    }


    // 3. Retrieve a node

    public Optional<GraphNode> getNode(String nodeId) {

        return Optional.ofNullable(
                nodes.get(nodeId)
        );
    }


    // 4. Check whether a node exists

    public boolean containsNode(String nodeId) {

        return nodes.containsKey(nodeId);
    }


    // 5. Retrieve direct outgoing neighbors

    public Set<String> getDependencies(String nodeId) {

        return Set.copyOf(
                forwardGraph.getOrDefault(
                        nodeId,
                        Set.of()
                )
        );
    }


    // 6. Retrieve direct incoming neighbors

    public Set<String> getDependents(String nodeId) {

        return Set.copyOf(
                reverseGraph.getOrDefault(
                        nodeId,
                        Set.of()
                )
        );
    }


    // 7. Check whether a typed edge exists

    public boolean containsEdge(
            String sourceId,
            String targetId,
            EdgeType type) {

        return edges.contains(
                new GraphEdge(
                        sourceId,
                        targetId,
                        type
                )
        );
    }


    // 8. Retrieve all nodes

    public Set<GraphNode> getAllNodes() {

        return Set.copyOf(nodes.values());
    }


    // 9. Retrieve all edges

    public Set<GraphEdge> getAllEdges() {

        return Set.copyOf(edges);
    }


    // 10. Count nodes

    public int getNodeCount() {

        return nodes.size();
    }


    // 11. Count edges

    public int getEdgeCount() {

        return edges.size();
    }


    // 12. Check whether graph is empty

    public boolean isEmpty() {

        return nodes.isEmpty();
    }
}