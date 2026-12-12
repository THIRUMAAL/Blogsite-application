package com.blogsite.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
public class WelcomeController {

    @GetMapping("/")
    public Map<String, Object> welcome() {
        Map<String, Object> response = new HashMap<>();
        response.put("application", "Blog Site Backend API");
        response.put("version", "1.0.0");
        response.put("status", "Running");
        response.put("message", "Welcome to Blog Site RESTful API");
        
        Map<String, String> endpoints = new HashMap<>();
        endpoints.put("User Registration", "POST /api/v1.0/blogsite/user/register");
        endpoints.put("Add Blog", "POST /api/v1.0/blogsite/user/blogs/add/{blogname}");
        endpoints.put("Get User Blogs", "GET /api/v1.0/blogsite/user/getall");
        endpoints.put("Delete Blog", "DELETE /api/v1.0/blogsite/user/delete/{blogname}");
        endpoints.put("Get by Category", "GET /api/v1.0/blogsite/blogs/info/{category}");
        endpoints.put("Get by Category & Date", "GET /api/v/1.0/blogsite/blogs/get/{category}/{from}/{to}");
        endpoints.put("H2 Console", "GET /h2-console");
        
        response.put("endpoints", endpoints);
        response.put("documentation", "See README.md for full API documentation");
        
        return response;
    }
    
    @GetMapping("/health")
    public Map<String, String> health() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "UP");
        response.put("message", "Blog Site Backend is running!");
        return response;
    }
}

