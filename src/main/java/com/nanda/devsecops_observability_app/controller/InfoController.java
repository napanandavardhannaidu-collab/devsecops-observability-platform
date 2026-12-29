package com.nanda.devsecops_observability_app.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class InfoController {

    @GetMapping("/")
    public Map<String, String> home() {
        return Map.of(
            "project", "DevSecOps Observability Platform",
            "status", "Running",
            "technology", "Spring Boot",
            "purpose", "CI/CD, Security and Observability"
        );
    }
}
