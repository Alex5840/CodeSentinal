package com.codesentinal.codesentinal_backend.analyzer.parser;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class JavaSourceAnalyzerTest {

    private final JavaSourceAnalyzer analyzer =
            new JavaSourceAnalyzer();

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

        assertThrows(
                IllegalArgumentException.class,
                () -> analyzer.analyze(source)
        );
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
}