package com.blogsite.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "blogs")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Blog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Blog name is required")
    @Size(min = 20, message = "Blog name must be at least 20 characters")
    @Column(nullable = false, unique = true)
    private String blogName;

    @NotBlank(message = "Category is required")
    @Size(min = 20, message = "Category must be at least 20 characters")
    @Column(nullable = false)
    private String category;

    @NotBlank(message = "Article is required")
    @Column(nullable = false, length = 10000)
    private String article;

    @NotBlank(message = "Author name is required")
    @Column(nullable = false)
    private String authorName;

    @Column(nullable = false)
    private LocalDateTime timestamp;

    @Column(nullable = false)
    private String userEmail; // Link to the user who created the blog

    @PrePersist
    public void prePersist() {
        if (timestamp == null) {
            timestamp = LocalDateTime.now();
        }
    }
}
