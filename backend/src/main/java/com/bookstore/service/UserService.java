package com.bookstore.service;

import com.bookstore.dto.UserProfileDto;
import com.bookstore.entity.User;
import com.bookstore.repository.UserRepository;
import com.bookstore.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {
    
    private final UserRepository userRepository;
    
    public UserProfileDto getCurrentUserProfile() {
        User user = getCurrentUser();
        return mapToDto(user);
    }
    
    @Transactional
    public UserProfileDto updateUserProfile(UserProfileDto profileDto) {
        User user = getCurrentUser();
        
        user.setFirstName(profileDto.getFirstName());
        user.setLastName(profileDto.getLastName());
        user.setPhoneNumber(profileDto.getPhoneNumber());
        user.setAddress(profileDto.getAddress());
        
        // Email and username updates could be restricted or require verification
        if (!user.getEmail().equals(profileDto.getEmail())) {
            if (userRepository.existsByEmail(profileDto.getEmail())) {
                throw new RuntimeException("Email is already in use!");
            }
            user.setEmail(profileDto.getEmail());
        }
        
        User updatedUser = userRepository.save(user);
        return mapToDto(updatedUser);
    }
    
    public User getCurrentUser() {
        UserPrincipal userPrincipal = (UserPrincipal) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();
        return userRepository.findById(userPrincipal.getId())
                .orElseThrow(() -> new RuntimeException("User not found!"));
    }
    
    private UserProfileDto mapToDto(User user) {
        return UserProfileDto.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .phoneNumber(user.getPhoneNumber())
                .address(user.getAddress())
                .build();
    }
}
