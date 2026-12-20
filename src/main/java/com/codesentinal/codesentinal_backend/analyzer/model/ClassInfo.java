package com.codesentinal.codesentinal_backend.analyzer.model;

import java.util.List;

public record ClassInfo(
        String packageName,
        String className,
        boolean isInterface,
        List<String> annotations,
        List<String> extendedTypes,
        List<String> implementedTypes,
        List<FieldInfo> fields,
        List<MethodInfo> methods
) {

    public ClassInfo {
        annotations = List.copyOf(annotations);
        extendedTypes = List.copyOf(extendedTypes);
        implementedTypes = List.copyOf(implementedTypes);
        fields = List.copyOf(fields);
        methods = List.copyOf(methods);
    }
}