package com.stydrops.backend.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class ApiController {
    
    @GetMapping
    public ResponseEntity<Map<String, Object>> getApiInfo() {
        Map<String, Object> info = new HashMap<>();
        info.put("message", "StyDrops API - Backend");
        info.put("version", "1.0.0");
        info.put("endpoints", Map.of(
            "users", "/api/users",
            "products", "/api/products",
            "swagger", "/swagger-ui.html"
        ));
        return ResponseEntity.ok(info);
    }
}

