package com.codesentinal.codesentinal_backend.analyzer.parser;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.codesentinal.codesentinal_backend.analyzer.model.ClassInfo;
import com.codesentinal.codesentinal_backend.analyzer.model.FieldInfo;
import com.codesentinal.codesentinal_backend.analyzer.model.MethodInfo;
import com.codesentinal.codesentinal_backend.analyzer.model.ParameterInfo;
import com.github.javaparser.JavaParser;
import com.github.javaparser.ParserConfiguration;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.NodeList;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.expr.AnnotationExpr;

@Service
public class JavaSourceAnalyzer {

    public List<ClassInfo> analyze(String sourceCode) {

        ParserConfiguration configuration =
                new ParserConfiguration()
                        .setLanguageLevel(
                                ParserConfiguration.LanguageLevel.JAVA_21
                        );

        JavaParser parser = new JavaParser(configuration);

        var result = parser.parse(sourceCode);

        if (!result.isSuccessful()
                || result.getResult().isEmpty()) {

            throw new IllegalArgumentException(
                    "Invalid or unsupported Java source code"
            );
        }

        CompilationUnit unit = result.getResult().orElseThrow();

        String packageName = unit.getPackageDeclaration()
                .map(pkg -> pkg.getNameAsString())
                .orElse("");

        List<ClassInfo> classes = new ArrayList<>();

        for (ClassOrInterfaceDeclaration declaration :
                unit.findAll(ClassOrInterfaceDeclaration.class)) {

            List<FieldInfo> fields =
                    extractFields(declaration);

            List<MethodInfo> methods =
                    extractMethods(declaration);

            List<String> annotations =
                    extractAnnotations(declaration.getAnnotations());

            ClassInfo classInfo = new ClassInfo(
                    packageName,
                    declaration.getNameAsString(),
                    declaration.isInterface(),
                    annotations,
                    fields,
                    methods
            );

            classes.add(classInfo);
        }

        return List.copyOf(classes);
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

            List<ParameterInfo> parameters =
                    new ArrayList<>();
                    List<String> annotations =
        extractAnnotations(method.getAnnotations());

            for (var parameter : method.getParameters()) {

                parameters.add(
                        new ParameterInfo(
                                parameter.getNameAsString(),
                                parameter.getTypeAsString()
                        )
                );
            }

            int startLine = method.getBegin()
                    .map(position -> position.line)
                    .orElse(-1);

            int endLine = method.getEnd()
                    .map(position -> position.line)
                    .orElse(-1);

            MethodInfo methodInfo = new MethodInfo(
                    method.getNameAsString(),
                    method.getTypeAsString(),
                    parameters,
                    annotations,
                    startLine,
                    endLine
            );

            methods.add(methodInfo);
        }
        

        return methods;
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
}