package com.codesentinal.codesentinal_backend.analyzer.model;

import java.util.List;

public record MethodInfo(

        String name,

        String returnType,

        List<ParameterInfo> parameters,

        List<String> annotations,

        List<MethodCallInfo> methodCalls,

        String qualifiedSignature,

        boolean resolved,

        int startLine,

        int endLine

) {

    public MethodInfo {

        parameters = List.copyOf(parameters);

        annotations = List.copyOf(annotations);

        methodCalls = List.copyOf(methodCalls);
    }
}