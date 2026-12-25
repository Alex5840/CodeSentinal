package com.codesentinal.codesentinal_backend.analyzer.parser;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import org.springframework.stereotype.Service;

import com.codesentinal.codesentinal_backend.analyzer.model.ClassInfo;
import com.codesentinal.codesentinal_backend.analyzer.model.FieldInfo;
import com.codesentinal.codesentinal_backend.analyzer.model.MethodCallInfo;
import com.codesentinal.codesentinal_backend.analyzer.model.MethodInfo;
import com.codesentinal.codesentinal_backend.analyzer.model.ParameterInfo;
import com.github.javaparser.JavaParser;
import com.github.javaparser.ParserConfiguration;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.NodeList;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.expr.AnnotationExpr;
import com.github.javaparser.ast.expr.MethodCallExpr;
import com.github.javaparser.ast.type.ClassOrInterfaceType;
import com.github.javaparser.resolution.UnsolvedSymbolException;
import com.github.javaparser.resolution.declarations.ResolvedMethodDeclaration;
import com.github.javaparser.symbolsolver.JavaSymbolSolver;
import com.github.javaparser.symbolsolver.resolution.typesolvers.CombinedTypeSolver;
import com.github.javaparser.symbolsolver.resolution.typesolvers.JavaParserTypeSolver;
import com.github.javaparser.symbolsolver.resolution.typesolvers.ReflectionTypeSolver;
@Service
public class JavaSourceAnalyzer {

    public List<ClassInfo> analyze(String sourceCode) {

    JavaParser parser = createParser();

    var result = parser.parse(sourceCode);

    if (!result.isSuccessful()
            || result.getResult().isEmpty()) {

        throw new IllegalArgumentException(
                "Invalid or unsupported Java source code"
        );
    }

    CompilationUnit unit =
            result.getResult().orElseThrow();

    return extractClasses(unit);
}
public List<ClassInfo> analyzeProject(Path sourceRoot)
        throws IOException {

    JavaParser parser = createParser(sourceRoot);

    List<Path> javaFiles = discoverJavaFiles(sourceRoot);

    List<ClassInfo> allClasses = new ArrayList<>();

    for (Path file : javaFiles) {

        var result = parser.parse(file);

        if (!result.isSuccessful()
                || result.getResult().isEmpty()) {

            System.out.println(
                    "Failed to parse: " + file
            );

            continue;
        }

        CompilationUnit unit =
                result.getResult().orElseThrow();

        List<ClassInfo> extractedClasses =
                extractClasses(unit);

        // Add extracted classes here
        allClasses.addAll(extractedClasses);
    }

    return List.copyOf(allClasses);
}
    private List<String> extractTypes(NodeList<ClassOrInterfaceType> types) {
        List<String> names = new ArrayList<>();
        for (ClassOrInterfaceType type : types) {
            // Keep type arguments, e.g. Comparable<Employee>.
            names.add(type.asString());
        }
        return names;
    }
    // discover javaFiles

    private List<Path> discoverJavaFiles(Path sourceRoot)
        throws IOException {

    try (Stream<Path> paths = Files.walk(sourceRoot)) {

        return paths
                .filter(Files::isRegularFile)
                .filter(path ->
                        path.toString().endsWith(".java"))
                .sorted()
                .toList();
    }
}
  private JavaParser createParser() {

    return createParser(null);
}
private JavaParser createParser(Path sourceRoot) {

    CombinedTypeSolver typeSolver =
            new CombinedTypeSolver();

    // Resolve standard Java classes
    typeSolver.add(new ReflectionTypeSolver());

    // Resolve classes from project source files
    if (sourceRoot != null) {

        if (!Files.isDirectory(sourceRoot)) {
            throw new IllegalArgumentException(
                    "Invalid source directory: " + sourceRoot
            );
        }

        typeSolver.add(
                new JavaParserTypeSolver(sourceRoot)
        );
    }

    JavaSymbolSolver symbolSolver =
            new JavaSymbolSolver(typeSolver);

    ParserConfiguration configuration =
            new ParserConfiguration();

    configuration.setLanguageLevel(
            ParserConfiguration.LanguageLevel.JAVA_21
    );

    configuration.setSymbolResolver(symbolSolver);

    return new JavaParser(configuration);
}

    private List<FieldInfo> extractFields(
        ClassOrInterfaceDeclaration declaration) {

    List<FieldInfo> fields = new ArrayList<>();

    for (var field : declaration.getFields()) {

        // Extract annotations belonging to this field
        List<String> annotations =
                extractAnnotations(field.getAnnotations());

        for (var variable : field.getVariables()) {

            // Extract variable name
            String name = variable.getNameAsString();

            // Extract variable type
            String type = variable.getTypeAsString();

            // Create a structured field object
            FieldInfo fieldInfo = new FieldInfo(
                    name,
                    type,
                    annotations
            );

            // Store the extracted field
            fields.add(fieldInfo);
        }
    }

    return fields;
}

private List<MethodInfo> extractMethods(
        ClassOrInterfaceDeclaration declaration) {

    List<MethodInfo> methods = new ArrayList<>();

    for (MethodDeclaration method :
            declaration.getMethods()) {

        List<String> annotations =
                extractAnnotations(method.getAnnotations());

        List<MethodCallInfo> methodCalls =
                extractMethodCalls(method);

        List<ParameterInfo> parameters =
                new ArrayList<>();

        for (var parameter : method.getParameters()) {

            parameters.add(
                    new ParameterInfo(
                            parameter.getNameAsString(),
                            parameter.getTypeAsString(),
                            extractAnnotations(
                                    parameter.getAnnotations()
                            )
                    )
            );
        }

        int startLine = method.getBegin()
                .map(position -> position.line)
                .orElse(-1);

        int endLine = method.getEnd()
                .map(position -> position.line)
                .orElse(-1);

        String qualifiedSignature = null;

        boolean resolved = false;

        try {

            ResolvedMethodDeclaration resolvedMethod =
                    method.resolve();

            qualifiedSignature =
                    resolvedMethod.getQualifiedSignature();

            resolved = true;

        } catch (UnsolvedSymbolException exception) {

            resolved = false;
        }

        MethodInfo methodInfo = new MethodInfo(
                method.getNameAsString(),
                method.getTypeAsString(),
                parameters,
                annotations,
                methodCalls,
                qualifiedSignature,
                resolved,
                startLine,
                endLine
        );

        methods.add(methodInfo);
    }

    return methods;
}
   private List<MethodCallInfo> extractMethodCalls(
        MethodDeclaration method) {

    List<MethodCallInfo> calls = new ArrayList<>();

    for (MethodCallExpr call :
            method.findAll(MethodCallExpr.class)) {

        String methodName = call.getNameAsString();

        String scope = call.getScope()
                .map(expression -> expression.toString())
                .orElse(null);

        int argumentCount =
                call.getArguments().size();

        int lineNumber = call.getBegin()
                .map(position -> position.line)
                .orElse(-1);

        try {

            ResolvedMethodDeclaration resolvedMethod =
                    call.resolve();

            String declaringClass =
                    resolvedMethod
                            .declaringType()
                            .getQualifiedName();

            String qualifiedSignature =
                    resolvedMethod
                            .getQualifiedSignature();

            String returnType =
                    resolvedMethod
                            .getReturnType()
                            .describe();

            MethodCallInfo callInfo =
                    new MethodCallInfo(
                            methodName,
                            scope,
                            argumentCount,
                            lineNumber,
                            declaringClass,
                            qualifiedSignature,
                            returnType,
                            true
                    );

            calls.add(callInfo);

        } catch (UnsolvedSymbolException exception) {

            MethodCallInfo unresolvedCall =
                    new MethodCallInfo(
                            methodName,
                            scope,
                            argumentCount,
                            lineNumber,
                            null,
                            null,
                            null,
                            false
                    );

            calls.add(unresolvedCall);
        }
    }

    return calls;
}
    private List<String> extractAnnotations(
        NodeList<AnnotationExpr> annotations) {

    List<String> annotationNames = new ArrayList<>();

    for (AnnotationExpr annotation : annotations) {

        String annotationName =
                annotation.getNameAsString();

        annotationNames.add(annotationName);
    }

    return annotationNames;
}
private List<ClassInfo> extractClasses(CompilationUnit unit) {

    String packageName = unit.getPackageDeclaration()
            .map(pkg -> pkg.getNameAsString())
            .orElse("");

    List<ClassInfo> classes = new ArrayList<>();

    for (ClassOrInterfaceDeclaration declaration :
            unit.findAll(ClassOrInterfaceDeclaration.class)) {

        List<String> annotations =
                extractAnnotations(declaration.getAnnotations());

        List<String> extendedTypes =
                extractTypes(declaration.getExtendedTypes());

        List<String> implementedTypes =
                extractTypes(declaration.getImplementedTypes());

        List<FieldInfo> fields =
                extractFields(declaration);

        List<MethodInfo> methods =
                extractMethods(declaration);

        ClassInfo classInfo = new ClassInfo(
                packageName,
                declaration.getNameAsString(),
                declaration.isInterface(),
                annotations,
                extendedTypes,
                implementedTypes,
                fields,
                methods
        );

        classes.add(classInfo);
    }

    return List.copyOf(classes);
}
}