package com.codesentinal.codesentinal_backend.analyzer.model;

public record MethodCallInfo(

        String methodName,

        String scope,

        int argumentCount,

        int lineNumber,

        String declaringClass,

        String qualifiedSignature,

        String returnType,

        boolean resolved

) {
}