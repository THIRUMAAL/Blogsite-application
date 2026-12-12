package com.blogsite.service;

import com.blogsite.dto.BlogRequestDTO;
import com.blogsite.exception.ResourceAlreadyExistsException;
import com.blogsite.exception.ResourceNotFoundException;
import com.blogsite.exception.ValidationException;
import com.blogsite.model.Blog;
import com.blogsite.repository.BlogRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BlogServiceTest {

    @Mock
    private BlogRepository blogRepository;

    @InjectMocks
    private BlogService blogService;

    private BlogRequestDTO validBlogRequest;
    private String valid100Words;

    @BeforeEach
    void setUp() {
        // Create a valid 100+ words article
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 150; i++) {
            sb.append("word ");
        }
        valid100Words = sb.toString();

        validBlogRequest = new BlogRequestDTO();
        validBlogRequest.setBlogName("This is a valid blog post title with more than 20 characters");
        validBlogRequest.setCategory("Technology and Innovation in Modern World");
        validBlogRequest.setArticle(valid100Words);
        validBlogRequest.setAuthorName("Test Author");
    }

    @Test
    void addBlog_Success() {
        // Arrange
        when(blogRepository.existsByBlogName(anyString())).thenReturn(false);
        Blog savedBlog = new Blog();
        savedBlog.setId(1L);
        savedBlog.setBlogName(validBlogRequest.getBlogName());
        savedBlog.setCategory(validBlogRequest.getCategory());
        when(blogRepository.save(any(Blog.class))).thenReturn(savedBlog);

        // Act
        Blog result = blogService.addBlog(
                validBlogRequest.getBlogName(),
                validBlogRequest,
                "test@example.com"
        );

        // Assert
        assertNotNull(result);
        assertEquals(validBlogRequest.getBlogName(), result.getBlogName());
        verify(blogRepository, times(1)).save(any(Blog.class));
    }

    @Test
    void addBlog_DuplicateBlogName_ThrowsException() {
        // Arrange
        when(blogRepository.existsByBlogName(anyString())).thenReturn(true);

        // Act & Assert
        assertThrows(ResourceAlreadyExistsException.class, () -> {
            blogService.addBlog(
                    validBlogRequest.getBlogName(),
                    validBlogRequest,
                    "test@example.com"
            );
        });
        verify(blogRepository, never()).save(any(Blog.class));
    }

    @Test
    void addBlog_InsufficientWords_ThrowsException() {
        // Arrange
        validBlogRequest.setArticle("Short article with less than 100 words");
        when(blogRepository.existsByBlogName(anyString())).thenReturn(false);

        // Act & Assert
        assertThrows(ValidationException.class, () -> {
            blogService.addBlog(
                    validBlogRequest.getBlogName(),
                    validBlogRequest,
                    "test@example.com"
            );
        });
        verify(blogRepository, never()).save(any(Blog.class));
    }

    @Test
    void addBlog_MismatchedBlogName_ThrowsException() {
        // Arrange
        when(blogRepository.existsByBlogName(anyString())).thenReturn(false);

        // Act & Assert
        assertThrows(ValidationException.class, () -> {
            blogService.addBlog(
                    "Different Blog Name",
                    validBlogRequest,
                    "test@example.com"
            );
        });
        verify(blogRepository, never()).save(any(Blog.class));
    }

    @Test
    void deleteBlog_Success() {
        // Arrange
        Blog existingBlog = new Blog();
        existingBlog.setBlogName("Test Blog");
        existingBlog.setUserEmail("test@example.com");
        when(blogRepository.findByBlogName(anyString())).thenReturn(Optional.of(existingBlog));

        // Act
        assertDoesNotThrow(() -> {
            blogService.deleteBlog("Test Blog", "test@example.com");
        });

        // Assert
        verify(blogRepository, times(1)).deleteByBlogName("Test Blog");
    }

    @Test
    void deleteBlog_NotFound_ThrowsException() {
        // Arrange
        when(blogRepository.findByBlogName(anyString())).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> {
            blogService.deleteBlog("Non Existent Blog", "test@example.com");
        });
    }

    @Test
    void deleteBlog_WrongUser_ThrowsException() {
        // Arrange
        Blog existingBlog = new Blog();
        existingBlog.setBlogName("Test Blog");
        existingBlog.setUserEmail("owner@example.com");
        when(blogRepository.findByBlogName(anyString())).thenReturn(Optional.of(existingBlog));

        // Act & Assert
        assertThrows(ValidationException.class, () -> {
            blogService.deleteBlog("Test Blog", "other@example.com");
        });
        verify(blogRepository, never()).deleteByBlogName(anyString());
    }
}

