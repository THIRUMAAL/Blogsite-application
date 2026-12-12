package com.blogsite.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

/**
 * DTO for Blog Response using Builder Pattern (Creational Design Pattern)
 * Used for date range query responses as per requirement
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BlogResponseDTO {
    
    private Long id;
    private String blogName;
    private String category;
    private String article;
    private String authorName;
    private LocalDateTime timestamp;
    
    /**
     * Static factory method to create BlogResponseDTO from Blog entity
     */
    public static BlogResponseDTO fromBlog(com.blogsite.model.Blog blog) {
        return BlogResponseDTO.builder()
                .id(blog.getId())
                .blogName(blog.getBlogName())
                .category(blog.getCategory())
                .article(blog.getArticle())
                .authorName(blog.getAuthorName())
                .timestamp(blog.getTimestamp())
                .build();
    }
}

