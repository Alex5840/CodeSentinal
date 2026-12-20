package com.codesentinal.codesentinal_backend.analyzer.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AnalyzeRequest(

        @NotBlank(message = "Source code cannot be empty")
        @Size(
            max = 100000,
            message = "Source code exceeds the allowed limit"
        )
        String sourceCode

) {
}