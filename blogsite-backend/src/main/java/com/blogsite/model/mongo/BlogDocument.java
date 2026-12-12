package com.blogsite.model.mongo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

/**
 * MongoDB Document for Blog Storage
 * Provides better scalability for large blog content
 */
@Document(collection = "blogs")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BlogDocument {

    @Id
    private String id;

    @Indexed(unique = true)
    private String blogName;

    @Indexed
    private String category;

    private String article;

    private String authorName;

    @Indexed
    private LocalDateTime timestamp;

    @Indexed
    private String userEmail;

    // Index for optimized category + date range queries
    @Indexed
    private String categoryTimestampIndex; // Format: "category_timestamp"

    public void generateCategoryTimestampIndex() {
        this.categoryTimestampIndex = category + "_" + timestamp.toString();
    }
}

