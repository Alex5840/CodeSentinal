package com.codesentinal.codesentinal_backend.graph.builder;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import com.codesentinal.codesentinal_backend.analyzer.model.ClassInfo;
import com.codesentinal.codesentinal_backend.analyzer.model.MethodCallInfo;
import com.codesentinal.codesentinal_backend.analyzer.model.MethodInfo;
import com.codesentinal.codesentinal_backend.graph.core.DependencyGraph;
import com.codesentinal.codesentinal_backend.graph.model.EdgeType;
import com.codesentinal.codesentinal_backend.graph.model.GraphEdge;
import com.codesentinal.codesentinal_backend.graph.model.GraphNode;
import com.codesentinal.codesentinal_backend.graph.model.NodeType;

@Component
public class DependencyGraphBuilder {

    public DependencyGraph build(List<ClassInfo> classes) {

        DependencyGraph graph = new DependencyGraph();

        // Pass 1: Create all nodes
        createNodes(classes, graph);

        // Pass 2: Create relationships
        createEdges(classes, graph);

        return graph;
    }

    private String generateClassId(ClassInfo classInfo) {

        if (classInfo.packageName().isBlank()) {

            return classInfo.className();
        }

        return classInfo.packageName()
                + "."
                + classInfo.className();
    }

    private String generateMethodId(
            String classId,
            MethodInfo method) {

        if (method.resolved()
                && method.qualifiedSignature() != null
                && !method.qualifiedSignature().isBlank()) {

            return method.qualifiedSignature();
        }

        String parameters = method.parameters()
                .stream()
                .map(parameter -> parameter.type())
                .collect(Collectors.joining(", "));

        return "unresolved:"
                + classId
                + "."
                + method.name()
                + "("
                + parameters
                + ")";
    }

    private void createNodes(
            List<ClassInfo> classes,
            DependencyGraph graph) {

        for (ClassInfo classInfo : classes) {

            // Generate class ID
            String classId = generateClassId(classInfo);

            // Determine node type
            NodeType nodeType = classInfo.isInterface()
                    ? NodeType.INTERFACE
                    : NodeType.CLASS;

            // Create class node
            GraphNode classNode = new GraphNode(
                    classId,
                    classInfo.className(),
                    nodeType
            );

            // Insert class node
            graph.addNode(classNode);

            System.out.println(
                    "Class node added: " + classId
            );

            // Create method nodes
            for (MethodInfo method : classInfo.methods()) {

                String methodId =
                        generateMethodId(classId, method);

                GraphNode methodNode = new GraphNode(
                        methodId,
                        method.name(),
                        NodeType.METHOD
                );

                // Insert method node
                graph.addNode(methodNode);

                System.out.println(
                        "Method node added: " + methodId
                );
            }
        }
    }

    private void createEdges(
            List<ClassInfo> classes,
            DependencyGraph graph) {

        for (ClassInfo classInfo : classes) {

            String classId = generateClassId(classInfo);

            for (MethodInfo method : classInfo.methods()) {

                String methodId =
                        generateMethodId(classId, method);

                // Class contains method
                GraphEdge containsEdge = new GraphEdge(
                        classId,
                        methodId,
                        EdgeType.CONTAINS
                );

                graph.addEdge(containsEdge);

                // Extract method call relationships
                for (MethodCallInfo call :
                        method.methodCalls()) {

                    if (!call.resolved()
                            || call.qualifiedSignature() == null) {

                        continue;
                    }

                    String targetId =
                            call.qualifiedSignature();

                    // Ignore external dependencies for now
                    if (!graph.containsNode(targetId)) {

                        continue;
                    }

                    GraphEdge callsEdge = new GraphEdge(
                            methodId,
                            targetId,
                            EdgeType.CALLS
                    );

                    graph.addEdge(callsEdge);
                }
            }
        }
    }
}