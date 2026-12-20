package com.codesentinal.codesentinal_backend.analyzer.parser;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.nio.file.Files;
import java.io.IOException;
import java.util.List;

import com.codesentinal.codesentinal_backend.analyzer.model.ClassInfo;
class JavaSourceAnalyzerTest {

    private final JavaSourceAnalyzer analyzer =
            new JavaSourceAnalyzer();

    @TempDir
    Path tempDirectory;

    @Test
    void shouldExtractClassName() {

        String source = """
                public class Calculator {
                }
                """;

        var result = analyzer.analyze(source);

        assertEquals(1, result.size());
        assertEquals("Calculator", result.get(0).className());
    }

    @Test
    void shouldExtractMultipleFields() {

        String source = """
                public class Point {
                    private int x, y, z;
                }
                """;

        var result = analyzer.analyze(source);

        assertEquals(3, result.get(0).fields().size());
    }

    @Test
    void shouldExtractMethodsAndParameters() {

        String source = """
                public class Calculator {

                    public int add(int a, int b) {
                        return a + b;
                    }
                }
                """;

        var result = analyzer.analyze(source);

        var method = result.get(0).methods().get(0);

        assertEquals("add", method.name());
        assertEquals("int", method.returnType());
        assertEquals(2, method.parameters().size());
        assertEquals(3, method.startLine());
        assertEquals(5, method.endLine());
    }

    @Test
    void shouldRecognizeInterface() {

        String source = """
                public interface PaymentService {
                    void pay();
                }
                """;

        var result = analyzer.analyze(source);

        assertTrue(result.get(0).isInterface());
    }

    @Test
    void shouldRejectInvalidJavaCode() {

        String source = "public class Broken {";

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> analyzer.analyze(source)
        );

        assertTrue(exception.getMessage().contains("Invalid or unsupported Java source code"));
    }
    @Test
void shouldExtractClassAnnotations() {

    String source = """
            @Service
            @Transactional
            public class PaymentService {
            }
            """;

    var result = analyzer.analyze(source);

    var annotations = result.get(0).annotations();

    assertEquals(2, annotations.size());

    assertTrue(annotations.contains("Service"));

    assertTrue(annotations.contains("Transactional"));
}
@Test
void shouldExtractFieldAnnotations() {

    String source = """
            @Service
            public class PaymentService {

                @Autowired
                private PaymentRepository repository;

                @Value("${payment.timeout}")
                private int timeout;

                private String status;
            }
            """;

    var result = analyzer.analyze(source);

    var fields = result.get(0).fields();

    assertEquals(3, fields.size());

    assertEquals("repository", fields.get(0).name());

    assertEquals(
            "Autowired",
            fields.get(0).annotations().get(0)
    );

    assertEquals(
            "Value",
            fields.get(1).annotations().get(0)
    );

    assertTrue(fields.get(2).annotations().isEmpty());
}
@Test
void shouldExtractMethodAnnotations() {

    String source = """
            public class PaymentController {

                @GetMapping("/status")
                public String getStatus() {
                    return "SUCCESS";
                }
            }
            """;

    var result = analyzer.analyze(source);

    var method = result.get(0)
            .methods()
            .get(0);

    assertEquals(1, method.annotations().size());

    assertEquals(
            "GetMapping",
            method.annotations().get(0)
    );
}
@Test
void shouldResolveOverloadedMethods() {

    String source = """
            public class Calculator {

                public int add(int a, int b) {
                    return a + b;
                }

                public double add(double a, double b) {
                    return a + b;
                }

                public void execute() {
                    add(10, 20);
                    add(10.5, 20.5);
                }
            }
            """;

    var result = analyzer.analyze(source);

    var executeMethod = result.get(0)
            .methods()
            .stream()
            .filter(method -> method.name().equals("execute"))
            .findFirst()
            .orElseThrow();

    var calls = executeMethod.methodCalls();

    assertEquals(2, calls.size());

    assertTrue(calls.get(0).resolved());

    assertTrue(calls.get(1).resolved());

    assertEquals(
            "int",
            calls.get(0).returnType()
    );

    assertEquals(
            "double",
            calls.get(1).returnType()
    );

    assertNotEquals(
            calls.get(0).qualifiedSignature(),
            calls.get(1).qualifiedSignature()
    );
}
@Test
void shouldReturnEmptyAnnotationsWhenAbsent() {

    String source = """
            public class Calculator {

                public int add(int a, int b) {
                    return a + b;
                }
            }
            """;

    var result = analyzer.analyze(source);

    var classInfo = result.get(0);

    assertTrue(classInfo.annotations().isEmpty());

    assertTrue(
            classInfo.methods()
                    .get(0)
                    .annotations()
                    .isEmpty()
    );
}
private Path createSampleProject() throws IOException {

    Path sourceRoot = tempDirectory.resolve(
            "src/main/java"
    );

    Path packageDirectory = sourceRoot.resolve(
            "com/example"
    );

    Files.createDirectories(packageDirectory);

    Files.writeString(
            packageDirectory.resolve("PaymentRepository.java"),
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
            packageDirectory.resolve("PaymentService.java"),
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
                        throw new IllegalArgumentException(
                            "Invalid amount"
                        );
                    }
                }
            }
            """
    );

    Files.writeString(
            packageDirectory.resolve("PaymentController.java"),
            """
            package com.example;

            public class PaymentController {

                private PaymentService paymentService =
                        new PaymentService();

                public void makePayment(double amount) {

                    paymentService.processPayment(amount);
                }
            }
            """
    );

    return sourceRoot;
}
@Test
void shouldResolveCrossFileMethodCalls() throws IOException {

    Path sourceRoot = createSampleProject();

    List<ClassInfo> result =
            analyzer.analyzeProject(sourceRoot);

    System.out.println("========== DEBUG START ==========");

    System.out.println("Source Root: " + sourceRoot);

    System.out.println("Total Classes: " + result.size());

    for (var classInfo : result) {

        System.out.println(
                "Class: " + classInfo.className()
        );

        for (var methodInfo : classInfo.methods()) {

            System.out.println(
                    "  Method: " + methodInfo.name()
            );

            for (var callInfo : methodInfo.methodCalls()) {

                System.out.println(
                        "    Method Call: " + callInfo.methodName()
                );

                System.out.println(
                        "    Declaring Class: " + callInfo.declaringClass()
                );

                System.out.println(
                        "    Resolved: " + callInfo.resolved()
                );
            }
        }
    }

    System.out.println("========== DEBUG END ==========");

    var controller = result.stream()
            .filter(c ->
                    c.className().equals("PaymentController"))
            .findFirst()
            .orElseThrow(() -> new AssertionError(
                    "PaymentController was not found"
            ));

    var method = controller.methods()
            .stream()
            .filter(m ->
                    m.name().equals("makePayment"))
            .findFirst()
            .orElseThrow(() -> new AssertionError(
                    "makePayment method was not found"
            ));

    var call = method.methodCalls()
            .stream()
            .filter(c ->
                    c.methodName().equals("processPayment"))
            .findFirst()
            .orElseThrow(() -> new AssertionError(
                    "processPayment method call was not found"
            ));

    assertTrue(
            call.resolved(),
            "processPayment exists but could not be resolved"
    );

    assertEquals(
            "com.example.PaymentService",
            call.declaringClass()
    );

    assertEquals(
            "com.example.PaymentService.processPayment(double)",
            call.qualifiedSignature()
    );

    assertEquals(
            "void",
            call.returnType()
    );
}
}