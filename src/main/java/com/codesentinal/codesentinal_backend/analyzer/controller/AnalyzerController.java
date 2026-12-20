package com.codesentinal.codesentinal_backend.analyzer.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.codesentinal.codesentinal_backend.analyzer.dto.AnalyzeRequest;
import com.codesentinal.codesentinal_backend.analyzer.model.ClassInfo;
import com.codesentinal.codesentinal_backend.analyzer.parser.JavaSourceAnalyzer;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/analyzer")
public class AnalyzerController {

    private final JavaSourceAnalyzer analyzer;

    public AnalyzerController(JavaSourceAnalyzer analyzer) {
        this.analyzer = analyzer;
    }

    @PostMapping("/java")
    public List<ClassInfo> analyzeJava(
            @Valid @RequestBody AnalyzeRequest request) {

        try {

            return analyzer.analyze(request.sourceCode());

        } catch (IllegalArgumentException exception) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    exception.getMessage()
            );
        }
    }
}