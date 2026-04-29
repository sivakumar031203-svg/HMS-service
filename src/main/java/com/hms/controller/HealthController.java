package com.hms.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;

@RestController
// Combines @Controller + @ResponseBody
// Every method return value is automatically serialized to JSON

@RequestMapping("/api")
// All endpoints in this controller are prefixed with /api
public class HealthController {

    @GetMapping("/health")
    // Maps HTTP GET /api/health to this method
    public ResponseEntity<Map<String, String>> healthCheck() {

        // ResponseEntity = full control over HTTP response
        // You control: status code, headers, body
        // Map.of() creates an immutable map — serialized to JSON object

        return ResponseEntity.ok(Map.of(
                "status", "UP",
                "service", "HMS Backend",
                "version", "1.0.0"
        ));
        // Returns: HTTP 200 with body:
        // { "status": "UP", "service": "HMS Backend", "version": "1.0.0" }
    }
}