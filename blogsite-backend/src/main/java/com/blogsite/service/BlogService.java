package com.blogsite.service;

import com.blogsite.dto.BlogRequestDTO;
import com.blogsite.dto.BlogResponseDTO;
import com.blogsite.exception.ResourceAlreadyExistsException;
import com.blogsite.exception.ResourceNotFoundException;
import com.blogsite.exception.ValidationException;
import com.blogsite.model.Blog;
import com.blogsite.repository.BlogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class BlogService {

    @Autowired
    private BlogRepository blogRepository;

    /**
     * Add a new blog
     * US_02: Add New Blog
     */
    public Blog addBlog(String blogName, BlogRequestDTO blogRequest, String userEmail) {
        // Check if blog already exists
        if (blogRepository.existsByBlogName(blogName)) {
            throw new ResourceAlreadyExistsException("Blog with name '" + blogName + "' already exists");
        }

        // Validate blog name matches path parameter
        if (!blogName.equals(blogRequest.getBlogName())) {
            throw new ValidationException("Blog name in path must match blog name in request body");
        }

        // Validate article has minimum 100 words
        String[] words = blogRequest.getArticle().trim().split("\\s+");
        if (words.length < 100) {
            throw new ValidationException("Article must contain at least 100 words. Current word count: " + words.length);
        }

        // Create new blog
        Blog blog = new Blog();
        blog.setBlogName(blogRequest.getBlogName());
        blog.setCategory(blogRequest.getCategory());
        blog.setArticle(blogRequest.getArticle());
        blog.setAuthorName(blogRequest.getAuthorName());
        blog.setTimestamp(LocalDateTime.now());
        blog.setUserEmail(userEmail);

        return blogRepository.save(blog);
    }

    /**
     * Get all blogs by user email
     * US_03: View Blogs
     */
    public List<Blog> getUserBlogs(String userEmail) {
        return blogRepository.findByUserEmail(userEmail);
    }

    /**
     * Delete blog by name
     * US_03: Delete Blog
     */
    @Transactional
    public void deleteBlog(String blogName, String userEmail) {
        Blog blog = blogRepository.findByBlogName(blogName)
                .orElseThrow(() -> new ResourceNotFoundException("Blog with name '" + blogName + "' not found"));

        // Verify the blog belongs to the user
        if (!blog.getUserEmail().equals(userEmail)) {
            throw new ValidationException("You can only delete your own blogs");
        }

        blogRepository.deleteByBlogName(blogName);
    }

    /**
     * Get blogs by category
     * US_04: View Blog Details by Category
     */
    public List<BlogResponseDTO> getBlogsByCategory(String category) {
        List<Blog> blogs = blogRepository.findByCategory(category);
        
        // Use Builder Pattern (Creational Design Pattern) to create response DTOs
        return blogs.stream()
                .map(BlogResponseDTO::fromBlog)
                .collect(Collectors.toList());
    }

    /**
     * Get blogs by category and date range
     * US_04: View Blog Details by Category and Date Range
     * Uses Builder Pattern (Creational Design Pattern) for response composition
     */
    public List<BlogResponseDTO> getBlogsByCategoryAndDateRange(
            String category, String durationFrom, String durationTo) {
        
        // Parse dates (format: yyyy-MM-dd)
        LocalDateTime startDate;
        LocalDateTime endDate;
        
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            startDate = LocalDate.parse(durationFrom, formatter).atStartOfDay();
            endDate = LocalDate.parse(durationTo, formatter).atTime(23, 59, 59);
        } catch (Exception e) {
            throw new ValidationException("Invalid date format. Expected format: yyyy-MM-dd");
        }

        // Validate date range
        if (startDate.isAfter(endDate)) {
            throw new ValidationException("Start date must be before or equal to end date");
        }

        List<Blog> blogs = blogRepository.findByCategoryAndTimestampBetween(category, startDate, endDate);
        
        // Use Builder Pattern (Creational Design Pattern) to create response DTOs
        return blogs.stream()
                .map(BlogResponseDTO::fromBlog)
                .collect(Collectors.toList());
    }

    /**
     * Get blog by name
     */
    public Blog getBlogByName(String blogName) {
        return blogRepository.findByBlogName(blogName)
                .orElseThrow(() -> new ResourceNotFoundException("Blog with name '" + blogName + "' not found"));
    }
}
