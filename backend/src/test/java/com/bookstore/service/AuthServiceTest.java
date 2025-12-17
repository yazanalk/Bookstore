package com.bookstore.service;

import com.bookstore.dto.*;
import com.bookstore.entity.Role;
import com.bookstore.entity.User;
import com.bookstore.repository.RoleRepository;
import com.bookstore.repository.UserRepository;
import com.bookstore.security.JwtTokenProvider;
import com.bookstore.security.UserPrincipal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {
    
    @Mock
    private AuthenticationManager authenticationManager;
    
    @Mock
    private UserRepository userRepository;
    
    @Mock
    private RoleRepository roleRepository;
    
    @Mock
    private PasswordEncoder passwordEncoder;
    
    @Mock
    private JwtTokenProvider tokenProvider;
    
    @Mock
    private EmailService emailService;
    
    @InjectMocks
    private AuthService authService;
    
    private User testUser;
    private Role userRole;
    
    @BeforeEach
    void setUp() {
        userRole = Role.builder()
                .id(1L)
                .name(Role.RoleName.ROLE_USER)
                .build();
        
        Set<Role> roles = new HashSet<>();
        roles.add(userRole);
        
        testUser = User.builder()
                .id(1L)
                .username("testuser")
                .email("test@example.com")
                .password("encodedPassword")
                .firstName("Test")
                .lastName("User")
                .roles(roles)
                .enabled(true)
                .build();
    }
    
    @Test
    void testLogin_Success() {
        // Arrange
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsername("testuser");
        loginRequest.setPassword("password123");
        
        Authentication authentication = mock(Authentication.class);
        UserPrincipal userPrincipal = UserPrincipal.create(testUser);
        
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(userPrincipal);
        when(tokenProvider.generateToken(authentication)).thenReturn("jwt-token");
        
        // Act
        JwtResponse response = authService.login(loginRequest);
        
        // Assert
        assertNotNull(response);
        assertEquals("jwt-token", response.getToken());
        assertEquals("Bearer", response.getType());
        assertEquals("testuser", response.getUsername());
        assertEquals("test@example.com", response.getEmail());
        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(tokenProvider).generateToken(authentication);
    }
    
    @Test
    void testSignup_Success() {
        // Arrange
        SignupRequest signupRequest = new SignupRequest();
        signupRequest.setUsername("newuser");
        signupRequest.setEmail("new@example.com");
        signupRequest.setPassword("password123");
        signupRequest.setFirstName("New");
        signupRequest.setLastName("User");
        
        when(userRepository.existsByUsername("newuser")).thenReturn(false);
        when(userRepository.existsByEmail("new@example.com")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("encodedPassword");
        when(roleRepository.findByName(Role.RoleName.ROLE_USER)).thenReturn(Optional.of(userRole));
        when(userRepository.save(any(User.class))).thenReturn(testUser);
        
        // Act
        MessageResponse response = authService.signup(signupRequest);
        
        // Assert
        assertNotNull(response);
        assertEquals("User registered successfully!", response.getMessage());
        verify(userRepository).existsByUsername("newuser");
        verify(userRepository).existsByEmail("new@example.com");
        verify(userRepository).save(any(User.class));
    }
    
    @Test
    void testSignup_UsernameAlreadyExists() {
        // Arrange
        SignupRequest signupRequest = new SignupRequest();
        signupRequest.setUsername("existinguser");
        signupRequest.setEmail("new@example.com");
        
        when(userRepository.existsByUsername("existinguser")).thenReturn(true);
        
        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            authService.signup(signupRequest);
        });
        assertEquals("Error: Username is already taken!", exception.getMessage());
        verify(userRepository).existsByUsername("existinguser");
        verify(userRepository, never()).save(any(User.class));
    }
    
    @Test
    void testSignup_EmailAlreadyExists() {
        // Arrange
        SignupRequest signupRequest = new SignupRequest();
        signupRequest.setUsername("newuser");
        signupRequest.setEmail("existing@example.com");
        
        when(userRepository.existsByUsername("newuser")).thenReturn(false);
        when(userRepository.existsByEmail("existing@example.com")).thenReturn(true);
        
        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            authService.signup(signupRequest);
        });
        assertEquals("Error: Email is already in use!", exception.getMessage());
        verify(userRepository).existsByEmail("existing@example.com");
        verify(userRepository, never()).save(any(User.class));
    }
    
    @Test
    void testRequestPasswordReset_Success() {
        // Arrange
        PasswordResetRequest request = new PasswordResetRequest();
        request.setEmail("test@example.com");
        
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenReturn(testUser);
        doNothing().when(emailService).sendPasswordResetEmail(anyString(), anyString());
        
        // Act
        MessageResponse response = authService.requestPasswordReset(request);
        
        // Assert
        assertNotNull(response);
        assertEquals("Password reset email sent successfully!", response.getMessage());
        verify(userRepository).findByEmail("test@example.com");
        verify(userRepository).save(any(User.class));
        verify(emailService).sendPasswordResetEmail(eq("test@example.com"), anyString());
    }
    
    @Test
    void testRequestPasswordReset_UserNotFound() {
        // Arrange
        PasswordResetRequest request = new PasswordResetRequest();
        request.setEmail("nonexistent@example.com");
        
        when(userRepository.findByEmail("nonexistent@example.com")).thenReturn(Optional.empty());
        
        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            authService.requestPasswordReset(request);
        });
        assertTrue(exception.getMessage().contains("User not found"));
        verify(userRepository).findByEmail("nonexistent@example.com");
        verify(emailService, never()).sendPasswordResetEmail(anyString(), anyString());
    }
    
    @Test
    void testResetPassword_Success() {
        // Arrange
        PasswordResetConfirm request = new PasswordResetConfirm();
        request.setToken("valid-token");
        request.setNewPassword("newPassword123");
        
        testUser.setResetToken("valid-token");
        testUser.setResetTokenExpiry(LocalDateTime.now().plusHours(1));
        
        when(userRepository.findByResetToken("valid-token")).thenReturn(Optional.of(testUser));
        when(passwordEncoder.encode("newPassword123")).thenReturn("encodedNewPassword");
        when(userRepository.save(any(User.class))).thenReturn(testUser);
        
        // Act
        MessageResponse response = authService.resetPassword(request);
        
        // Assert
        assertNotNull(response);
        assertEquals("Password reset successfully!", response.getMessage());
        verify(userRepository).findByResetToken("valid-token");
        verify(passwordEncoder).encode("newPassword123");
        verify(userRepository).save(any(User.class));
    }
    
    @Test
    void testResetPassword_InvalidToken() {
        // Arrange
        PasswordResetConfirm request = new PasswordResetConfirm();
        request.setToken("invalid-token");
        request.setNewPassword("newPassword123");
        
        when(userRepository.findByResetToken("invalid-token")).thenReturn(Optional.empty());
        
        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            authService.resetPassword(request);
        });
        assertEquals("Invalid reset token!", exception.getMessage());
        verify(userRepository).findByResetToken("invalid-token");
        verify(userRepository, never()).save(any(User.class));
    }
    
    @Test
    void testResetPassword_ExpiredToken() {
        // Arrange
        PasswordResetConfirm request = new PasswordResetConfirm();
        request.setToken("expired-token");
        request.setNewPassword("newPassword123");
        
        testUser.setResetToken("expired-token");
        testUser.setResetTokenExpiry(LocalDateTime.now().minusHours(1));
        
        when(userRepository.findByResetToken("expired-token")).thenReturn(Optional.of(testUser));
        
        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            authService.resetPassword(request);
        });
        assertEquals("Reset token has expired!", exception.getMessage());
        verify(userRepository).findByResetToken("expired-token");
        verify(userRepository, never()).save(any(User.class));
    }
}
