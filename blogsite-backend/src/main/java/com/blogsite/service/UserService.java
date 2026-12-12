package com.blogsite.service;

import com.blogsite.dto.UserRegistrationDTO;
import com.blogsite.exception.ResourceAlreadyExistsException;
import com.blogsite.model.User;
import com.blogsite.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    /**
     * Register a new user
     * US_01: User Registration
     */
    public User registerUser(UserRegistrationDTO registrationDTO) {
        // Check if user already exists
        if (userRepository.existsByUserEmail(registrationDTO.getUserEmail())) {
            throw new ResourceAlreadyExistsException("User with email " + registrationDTO.getUserEmail() + " already exists");
        }

        // Create new user
        User user = new User();
        user.setUserName(registrationDTO.getUserName());
        user.setUserEmail(registrationDTO.getUserEmail());
        user.setPassword(registrationDTO.getPassword()); // In production, hash the password

        return userRepository.save(user);
    }

    /**
     * Find user by email
     */
    public User findByEmail(String email) {
        return userRepository.findByUserEmail(email)
                .orElse(null);
    }
}
