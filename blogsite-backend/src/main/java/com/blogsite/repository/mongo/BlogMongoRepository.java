package com.blogsite.repository.mongo;

import com.blogsite.model.mongo.BlogDocument;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * MongoDB Repository for Blog Documents
 * Uses Spring Data MongoRepository for CRUD operations
 */
@Repository
public interface BlogMongoRepository extends MongoRepository<BlogDocument, String> {

    // Find by blog name
    Optional<BlogDocument> findByBlogName(String blogName);

    // Find by category - indexed search
    List<BlogDocument> findByCategory(String category);

    // Find by category and date range - indexed search
    @Query("{ 'category': ?0, 'timestamp': { $gte: ?1, $lte: ?2 } }")
    List<BlogDocument> findByCategoryAndTimestampBetween(
            String category, 
            LocalDateTime start, 
            LocalDateTime end
    );

    // Find by user email - indexed search
    @Query("{ 'userEmail': ?0 }")
    List<BlogDocument> findByUserEmail(String userEmail);

    // Delete by blog name
    void deleteByBlogName(String blogName);

    // Check if blog exists
    boolean existsByBlogName(String blogName);

    // Custom aggregation query for complex searches
    @Query("{ $and: [ { 'category': ?0 }, { 'timestamp': { $gte: ?1 } } ] }")
    List<BlogDocument> findRecentBlogsByCategory(String category, LocalDateTime since);

    // Count blogs by category
    long countByCategory(String category);

    // Find top N blogs by category ordered by timestamp
    List<BlogDocument> findTop10ByCategoryOrderByTimestampDesc(String category);
}

