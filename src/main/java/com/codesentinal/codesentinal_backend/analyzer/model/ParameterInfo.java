package com.codesentinal.codesentinal_backend.analyzer.model;
import java.util.List;
public record ParameterInfo(
        String name,
        String type,
        List<String> annotations
) {
        public ParameterInfo {
                annotations = List.copyOf(annotations);
        }
}