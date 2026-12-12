package com.blogsite.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BlogRequestDTO {
    
    @NotBlank(message = "Blog name is required")
    @Size(min = 20, message = "Blog name must be at least 20 characters")
    private String blogName;
    
    @NotBlank(message = "Category is required")
    @Size(min = 20, message = "Category must be at least 20 characters")
    private String category;
    
    @NotBlank(message = "Article is required")
    private String article;
    
    @NotBlank(message = "Author name is required")
    private String authorName;
    
    // Custom validation for minimum 100 words will be done in service layer
}

