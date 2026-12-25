package com.codesentinal.codesentinal_backend.graph.core;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.codesentinal.codesentinal_backend.graph.model.EdgeType;
import com.codesentinal.codesentinal_backend.graph.model.GraphEdge;
import com.codesentinal.codesentinal_backend.graph.model.GraphNode;
import com.codesentinal.codesentinal_backend.graph.model.NodeType;

class DependencyGraphTest {

    private DependencyGraph graph;

    @BeforeEach
    void setUp() {

        graph = new DependencyGraph();

        graph.addNode(
                new GraphNode(
                        "A",
                        "checkout",
                        NodeType.METHOD
                )
        );

        graph.addNode(
                new GraphNode(
                        "B",
                        "processPayment",
                        NodeType.METHOD
                )
        );

        graph.addNode(
                new GraphNode(
                        "C",
                        "updateInventory",
                        NodeType.METHOD
                )
        );

        graph.addNode(
                new GraphNode(
                        "D",
                        "saveTransaction",
                        NodeType.METHOD
                )
        );
    }


    @Test
    void shouldAddNodes() {

        assertEquals(4, graph.getNodeCount());

        assertTrue(graph.containsNode("A"));

        assertTrue(graph.containsNode("B"));
    }


    @Test
    void shouldPreventDuplicateNodes() {

        graph.addNode(
                new GraphNode(
                        "A",
                        "checkout",
                        NodeType.METHOD
                )
        );

        assertEquals(4, graph.getNodeCount());
    }


    @Test
    void shouldAddDirectedEdge() {

        graph.addEdge(
                new GraphEdge("A", "B", EdgeType.CALLS)
        );

        assertTrue(
                graph.containsEdge("A", "B", EdgeType.CALLS)
        );

        assertFalse(
                graph.containsEdge("B", "A", EdgeType.CALLS)
        );

        assertEquals(1, graph.getEdgeCount());
    }


    @Test
    void shouldPreventDuplicateEdges() {

        graph.addEdge(
                new GraphEdge("A", "B", EdgeType.CALLS)
        );

        graph.addEdge(
                new GraphEdge("A", "B", EdgeType.CALLS)
        );

        assertEquals(1, graph.getEdgeCount());
    }


    @Test
    void shouldReturnDependencies() {

        graph.addEdge(
                new GraphEdge("A", "B", EdgeType.CALLS)
        );

        graph.addEdge(
                new GraphEdge("A", "C", EdgeType.CALLS)
        );

        Set<String> dependencies =
                graph.getDependencies("A");

        assertEquals(
                Set.of("B", "C"),
                dependencies
        );
    }


    @Test
    void shouldReturnDependents() {

        graph.addEdge(
                new GraphEdge("B", "D", EdgeType.CALLS)
        );

        graph.addEdge(
                new GraphEdge("C", "D", EdgeType.CALLS)
        );

        Set<String> dependents =
                graph.getDependents("D");

        assertEquals(
                Set.of("B", "C"),
                dependents
        );
    }


    @Test
    void shouldRejectMissingTargetNode() {

        assertThrows(
                IllegalArgumentException.class,
                () -> graph.addEdge(
                        new GraphEdge(
                                "A",
                                "Z",
                                EdgeType.CALLS
                        )
                )
        );

        assertEquals(0, graph.getEdgeCount());

        assertTrue(
                graph.getDependencies("A").isEmpty()
        );
    }


    @Test
    void shouldRejectMissingSourceNode() {

        assertThrows(
                IllegalArgumentException.class,
                () -> graph.addEdge(
                        new GraphEdge(
                                "Z",
                                "A",
                                EdgeType.CALLS
                        )
                )
        );

        assertEquals(0, graph.getEdgeCount());
    }


    @Test
    void shouldReturnEmptySetForUnknownNode() {

        assertTrue(
                graph.getDependencies("UNKNOWN").isEmpty()
        );

        assertTrue(
                graph.getDependents("UNKNOWN").isEmpty()
        );
    }


    @Test
    void shouldProtectInternalCollections() {

        graph.addEdge(
                new GraphEdge("A", "B", EdgeType.CALLS)
        );

        Set<String> dependencies =
                graph.getDependencies("A");

        assertThrows(
                UnsupportedOperationException.class,
                dependencies::clear
        );
    }


    @Test
    void shouldPreserveDifferentEdgeTypes() {

        graph.addEdge(
                new GraphEdge("A", "B", EdgeType.CALLS)
        );

        graph.addEdge(
                new GraphEdge("A", "B", EdgeType.DEPENDS_ON)
        );

        assertEquals(2, graph.getEdgeCount());

        assertEquals(
                Set.of("B"),
                graph.getDependencies("A")
        );
    }


    @Test
    void shouldSupportRecursiveMethodCalls() {

        graph.addEdge(
                new GraphEdge("A", "A", EdgeType.CALLS)
        );

        assertTrue(
                graph.getDependencies("A").contains("A")
        );

        assertTrue(
                graph.getDependents("A").contains("A")
        );
    }


    @Test
    void shouldRejectConflictingNodeIds() {

        assertThrows(
                IllegalArgumentException.class,
                () -> graph.addNode(
                        new GraphNode(
                                "A",
                                "differentMethod",
                                NodeType.METHOD
                        )
                )
        );
    }


    @Test
    void shouldPreserveEdgesWhenNodeIsAddedAgain() {

        graph.addEdge(
                new GraphEdge("A", "B", EdgeType.CALLS)
        );

        graph.addNode(
                new GraphNode(
                        "A",
                        "checkout",
                        NodeType.METHOD
                )
        );

        assertEquals(
                Set.of("B"),
                graph.getDependencies("A")
        );
    }
}