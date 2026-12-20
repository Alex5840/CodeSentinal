package com.codesentinal.codesentinal_backend.analyzer.model;

import java.util.List;

public record FieldInfo(
        String name,
        String type,
        List<String> annotations
) {

    public FieldInfo {
        annotations = List.copyOf(annotations);
    }
}