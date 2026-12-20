package com.codesentinal.codesentinal_backend.analyzer.model;

import java.util.List;

public record MethodInfo(
        String name,
        String returnType,
        List<ParameterInfo> parameters,
        List<String> annotations,
        List<MethodCallInfo> methodCalls,
        int startLine,
        int endLine
) {

    public MethodInfo {
        parameters = List.copyOf(parameters);
        annotations = List.copyOf(annotations);
        methodCalls = List.copyOf(methodCalls);
    }
}