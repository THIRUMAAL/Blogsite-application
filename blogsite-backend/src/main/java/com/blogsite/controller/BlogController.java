package com.blogsite.controller;

import com.blogsite.dto.BlogRequestDTO;
import com.blogsite.dto.BlogResponseDTO;
import com.blogsite.model.Blog;
import com.blogsite.service.BlogService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1.0/blogsite")
@CrossOrigin(origins = "http://localhost:3000")
public class BlogController {

    @Autowired
    private BlogService blogService;

    /**
     * US_02: Add New Blog
     * POST /api/v1.0/blogsite/user/blogs/add/{blogname}
     */
    @PostMapping("/user/blogs/add/{blogname}")
    public ResponseEntity<Map<String, String>> addBlog(
            @PathVariable String blogname,
            @Valid @RequestBody BlogRequestDTO blogRequest,
            @RequestHeader(value = "User-Email", required = false, defaultValue = "test@example.com") String userEmail) {
        
        Blog blog = blogService.addBlog(blogname, blogRequest, userEmail);
        
        Map<String, String> response = new HashMap<>();
        response.put("message", "Blog added successfully");
        response.put("blogName", blog.getBlogName());
        response.put("category", blog.getCategory());
        
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    /**
     * US_03: Get All Blogs by User
     * GET /api/v1.0/blogsite/user/getall
     */
    @GetMapping("/user/getall")
    public ResponseEntity<List<Blog>> getAllUserBlogs(
            @RequestHeader(value = "User-Email", required = false, defaultValue = "test@example.com") String userEmail) {
        
        List<Blog> blogs = blogService.getUserBlogs(userEmail);
        return new ResponseEntity<>(blogs, HttpStatus.OK);
    }

    /**
     * US_03: Delete Blog
     * DELETE /api/v1.0/blogsite/user/delete/{blogname}
     */
    @DeleteMapping("/user/delete/{blogname}")
    public ResponseEntity<Map<String, String>> deleteBlog(
            @PathVariable String blogname,
            @RequestHeader(value = "User-Email", required = false, defaultValue = "test@example.com") String userEmail) {
        
        blogService.deleteBlog(blogname, userEmail);
        
        Map<String, String> response = new HashMap<>();
        response.put("message", "Blog deleted successfully");
        response.put("blogName", blogname);
        
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    /**
     * US_04: Get Blogs by Category
     * GET /api/v1.0/blogsite/blogs/info/{category}
     */
    @GetMapping("/blogs/info/{category}")
    public ResponseEntity<List<BlogResponseDTO>> getBlogsByCategory(@PathVariable String category) {
        List<BlogResponseDTO> blogs = blogService.getBlogsByCategory(category);
        return new ResponseEntity<>(blogs, HttpStatus.OK);
    }

    /**
     * US_04: Get Blogs by Category and Date Range
     * GET /api/v/1.0/blogsite/blogs/get/{category}/{durationFromRange}/{durationToRange}
     * Uses Creational Design Pattern (Builder Pattern) for response composition
     */
    @GetMapping("/blogs/get/{category}/{durationFromRange}/{durationToRange}")
    public ResponseEntity<List<BlogResponseDTO>> getBlogsByCategoryAndDateRange(
            @PathVariable String category,
            @PathVariable String durationFromRange,
            @PathVariable String durationToRange) {
        
        List<BlogResponseDTO> blogs = blogService.getBlogsByCategoryAndDateRange(
                category, durationFromRange, durationToRange);
        
        return new ResponseEntity<>(blogs, HttpStatus.OK);
    }
}
