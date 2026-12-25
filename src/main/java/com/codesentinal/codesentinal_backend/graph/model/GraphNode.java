package com.codesentinal.codesentinal_backend.graph.model;

import java.util.Objects;

public record GraphNode(

        String id,

        String name,

        NodeType type

) {

    public GraphNode {

        Objects.requireNonNull(id, "Node ID cannot be null");

        Objects.requireNonNull(name, "Node name cannot be null");

        Objects.requireNonNull(type, "Node type cannot be null");

        if (id.isBlank()) {

            throw new IllegalArgumentException(
                    "Node ID cannot be empty"
            );
        }

        if (name.isBlank()) {

            throw new IllegalArgumentException(
                    "Node name cannot be empty"
            );
        }
    }
}