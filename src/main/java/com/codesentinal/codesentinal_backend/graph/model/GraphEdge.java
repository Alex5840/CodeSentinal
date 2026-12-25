package com.codesentinal.codesentinal_backend.graph.model;

import java.util.Objects;

public record GraphEdge(

        String sourceId,

        String targetId,

        EdgeType type

) {

    public GraphEdge {

        Objects.requireNonNull(
                sourceId,
                "Source ID cannot be null"
        );

        Objects.requireNonNull(
                targetId,
                "Target ID cannot be null"
        );

        Objects.requireNonNull(
                type,
                "Edge type cannot be null"
        );

        if (sourceId.isBlank() || targetId.isBlank()) {

            throw new IllegalArgumentException(
                    "Source and target IDs cannot be empty"
            );
        }
    }
}