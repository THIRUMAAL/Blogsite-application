package com.blogsite.service;

import com.blogsite.dto.UserRegistrationDTO;
import com.blogsite.exception.ResourceAlreadyExistsException;
import com.blogsite.model.User;
import com.blogsite.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    private UserRegistrationDTO validRegistrationDTO;

    @BeforeEach
    void setUp() {
        validRegistrationDTO = new UserRegistrationDTO();
        validRegistrationDTO.setUserName("Test User");
        validRegistrationDTO.setUserEmail("test@example.com");
        validRegistrationDTO.setPassword("Test1234");
    }

    @Test
    void registerUser_Success() {
        // Arrange
        when(userRepository.existsByUserEmail(anyString())).thenReturn(false);
        User savedUser = new User();
        savedUser.setId(1L);
        savedUser.setUserName("Test User");
        savedUser.setUserEmail("test@example.com");
        savedUser.setPassword("Test1234");
        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        // Act
        User result = userService.registerUser(validRegistrationDTO);

        // Assert
        assertNotNull(result);
        assertEquals("Test User", result.getUserName());
        assertEquals("test@example.com", result.getUserEmail());
        verify(userRepository, times(1)).existsByUserEmail("test@example.com");
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    void registerUser_DuplicateEmail_ThrowsException() {
        // Arrange
        when(userRepository.existsByUserEmail(anyString())).thenReturn(true);

        // Act & Assert
        assertThrows(ResourceAlreadyExistsException.class, () -> {
            userService.registerUser(validRegistrationDTO);
        });
        verify(userRepository, times(1)).existsByUserEmail("test@example.com");
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void findByEmail_Success() {
        // Arrange
        User user = new User();
        user.setUserEmail("test@example.com");
        when(userRepository.findByUserEmail(anyString())).thenReturn(java.util.Optional.of(user));

        // Act
        User result = userService.findByEmail("test@example.com");

        // Assert
        assertNotNull(result);
        assertEquals("test@example.com", result.getUserEmail());
    }

    @Test
    void findByEmail_NotFound() {
        // Arrange
        when(userRepository.findByUserEmail(anyString())).thenReturn(java.util.Optional.empty());

        // Act
        User result = userService.findByEmail("notfound@example.com");

        // Assert
        assertNull(result);
    }
}

