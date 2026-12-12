package com.blogsite.repository;

import com.blogsite.model.Blog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface BlogRepository extends JpaRepository<Blog, Long> {
    
    List<Blog> findByCategory(String category);
    
    List<Blog> findByCategoryAndTimestampBetween(String category, LocalDateTime start, LocalDateTime end);
    
    List<Blog> findByUserEmail(String userEmail);
    
    Optional<Blog> findByBlogName(String blogName);
    
    void deleteByBlogName(String blogName);
    
    boolean existsByBlogName(String blogName);
}
