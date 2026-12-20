package com.codesentinal.codesentinal_backend.analyzer.model;

import java.util.List;

public record ClassInfo(
        String packageName,
        String className,
        boolean isInterface,
        List<String> annotations,
        List<FieldInfo> fields,
        List<MethodInfo> methods
) {

    public ClassInfo {
        annotations = List.copyOf(annotations);
        fields = List.copyOf(fields);
        methods = List.copyOf(methods);
    }
}