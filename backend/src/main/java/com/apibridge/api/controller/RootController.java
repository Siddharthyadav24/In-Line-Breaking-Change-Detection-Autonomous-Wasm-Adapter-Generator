package com.apibridge.api.controller;

import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class RootController {
    @GetMapping("/")
    public Map<String, String> home() {
        return Map.of(
                "name", "APIBridge AI",
                "status", "running",
                "frontend", "http://127.0.0.1:5173",
                "swagger", "http://localhost:8080/swagger-ui.html",
                "demo", "POST /api/analyses/demo");
    }
}