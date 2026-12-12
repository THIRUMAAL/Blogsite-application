package com.blogsite.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "User name is required")
    @Column(nullable = false)
    private String userName;

    @NotBlank(message = "Email is required")
    @Pattern(regexp = ".*@.*\\.com$", message = "Email must contain @ and .com")
    @Column(nullable = false, unique = true)
    private String userEmail;

    @NotBlank(message = "Password is required")
    @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d]{8,}$", 
             message = "Password must be alphanumeric and at least 8 characters")
    @Column(nullable = false)
    private String password;
}
