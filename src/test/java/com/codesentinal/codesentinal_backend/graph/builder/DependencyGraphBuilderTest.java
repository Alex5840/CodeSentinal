package com.codesentinal.codesentinal_backend.graph.builder;

import com.codesentinal.codesentinal_backend.analyzer.parser.JavaSourceAnalyzer;

import com.codesentinal.codesentinal_backend.graph.core.DependencyGraph;

import com.codesentinal.codesentinal_backend.graph.model.EdgeType;

import org.junit.jupiter.api.Test;

import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;

import java.nio.file.Path;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

class DependencyGraphBuilderTest {

    private final JavaSourceAnalyzer analyzer =
            new JavaSourceAnalyzer();

    private final DependencyGraphBuilder builder =
            new DependencyGraphBuilder();

    @TempDir
    Path tempDirectory;

    private Path createSampleProject() throws IOException {

        Path root = tempDirectory.resolve(
                "src/main/java"
        );

        Path pkg = root.resolve("com/example");

        Files.createDirectories(pkg);

        Files.writeString(
                pkg.resolve("PaymentRepository.java"),
                """
                package com.example;

                public class PaymentRepository {

                    public void save(double amount) {

                        System.out.println(amount);
                    }
                }
                """
        );

        Files.writeString(
                pkg.resolve("PaymentService.java"),
                """
                package com.example;

                public class PaymentService {

                    private PaymentRepository repository =
                            new PaymentRepository();

                    public void processPayment(double amount) {

                        validatePayment(amount);

                        repository.save(amount);
                    }

                    private void validatePayment(double amount) {

                        if (amount <= 0) {

                            throw new IllegalArgumentException();
                        }
                    }
                }
                """
        );

        Files.writeString(
                pkg.resolve("PaymentController.java"),
                """
                package com.example;

                public class PaymentController {

                    private PaymentService service =
                            new PaymentService();

                    public void makePayment(double amount) {

                        service.processPayment(amount);
                    }
                }
                """
        );

        return root;
    }

    @Test
    void shouldBuildDependencyGraph() throws IOException {

        Path root = createSampleProject();

        var classes = analyzer.analyzeProject(root);

        DependencyGraph graph = builder.build(classes);

        System.out.println(
                "Total Nodes: " + graph.getNodeCount()
        );

        System.out.println(
                "Total Edges: " + graph.getEdgeCount()
        );

        assertEquals(7, graph.getNodeCount());

        assertEquals(7, graph.getEdgeCount());
    }

    @Test
    void shouldCreateClassNodes() throws IOException {

        Path root = createSampleProject();

        DependencyGraph graph =
                builder.build(analyzer.analyzeProject(root));

        assertTrue(
                graph.containsNode(
                        "com.example.PaymentController"
                )
        );

        assertTrue(
                graph.containsNode(
                        "com.example.PaymentService"
                )
        );

        assertTrue(
                graph.containsNode(
                        "com.example.PaymentRepository"
                )
        );
    }

    @Test
    void shouldCreateContainsRelationship()
            throws IOException {

        Path root = createSampleProject();

        DependencyGraph graph =
                builder.build(analyzer.analyzeProject(root));

        assertTrue(
                graph.containsEdge(
                        "com.example.PaymentService",
                        "com.example.PaymentService.processPayment(double)",
                        EdgeType.CONTAINS
                )
        );
    }

    @Test
    void shouldCreateCrossFileCallRelationship()
            throws IOException {

        Path root = createSampleProject();

        DependencyGraph graph =
                builder.build(analyzer.analyzeProject(root));

        assertTrue(
                graph.containsEdge(
                        "com.example.PaymentController.makePayment(double)",
                        "com.example.PaymentService.processPayment(double)",
                        EdgeType.CALLS
                )
        );
    }

    @Test
    void shouldConnectServiceAndRepository()
            throws IOException {

        Path root = createSampleProject();

        DependencyGraph graph =
                builder.build(analyzer.analyzeProject(root));

        assertTrue(
                graph.containsEdge(
                        "com.example.PaymentService.processPayment(double)",
                        "com.example.PaymentRepository.save(double)",
                        EdgeType.CALLS
                )
        );
    }

    @Test
    void shouldConnectInternalMethodCalls()
            throws IOException {

        Path root = createSampleProject();

        DependencyGraph graph =
                builder.build(analyzer.analyzeProject(root));

        assertTrue(
                graph.containsEdge(
                        "com.example.PaymentService.processPayment(double)",
                        "com.example.PaymentService.validatePayment(double)",
                        EdgeType.CALLS
                )
        );
    }
}