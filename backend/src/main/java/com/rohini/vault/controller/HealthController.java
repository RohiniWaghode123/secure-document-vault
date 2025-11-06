package com.rohini.vault.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * Health Check Controller
 * Simple endpoint to verify the backend is running
 */
@RestController
@RequestMapping("/")
public class HealthController {
    
    @GetMapping
    public Map<String, String> home() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "Backend is running successfully!");
        response.put("application", "Secure Document Vault");
        response.put("port", "8081");
        response.put("message", "API endpoints are available at /api/auth and /api/documents");
        return response;
    }
    
    @GetMapping("/health")
    public Map<String, String> health() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "UP");
        response.put("message", "Backend is healthy");
        return response;
    }
}


