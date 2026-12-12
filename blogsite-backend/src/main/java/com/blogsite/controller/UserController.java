package com.blogsite.controller;

import com.blogsite.dto.UserRegistrationDTO;
import com.blogsite.model.User;
import com.blogsite.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1.0/blogsite/user")
@CrossOrigin(origins = "http://localhost:3000")
public class UserController {

    @Autowired
    private UserService userService;

    /**
     * GET endpoint to show registration API information
     * Useful for browser access
     */
    @GetMapping("/register")
    public ResponseEntity<Map<String, Object>> getRegisterInfo() {
        Map<String, Object> info = new HashMap<>();
        info.put("endpoint", "POST /api/v1.0/blogsite/user/register");
        info.put("description", "Register a new user");
        info.put("method", "POST");
        info.put("contentType", "application/json");
        
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("userName", "string (required)");
        requestBody.put("userEmail", "string (required, must contain @ and .com)");
        requestBody.put("password", "string (required, alphanumeric, min 8 characters)");
        
        info.put("requestBody", requestBody);
        info.put("message", "This endpoint only accepts POST requests. Use the frontend or API client to register.");
        
        return new ResponseEntity<>(info, HttpStatus.OK);
    }

    /**
     * US_01: User Registration
     * POST /api/v1.0/blogsite/user/register
     */
    @PostMapping("/register")
    public ResponseEntity<Map<String, String>> registerUser(@Valid @RequestBody UserRegistrationDTO registrationDTO) {
        User user = userService.registerUser(registrationDTO);
        
        Map<String, String> response = new HashMap<>();
        response.put("message", "User registered successfully");
        response.put("userName", user.getUserName());
        response.put("userEmail", user.getUserEmail());
        
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }
}
