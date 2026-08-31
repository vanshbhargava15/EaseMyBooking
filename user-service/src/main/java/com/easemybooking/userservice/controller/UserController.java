package com.easemybooking.userservice.controller;

import com.easemybooking.userservice.dto.AuthResponse;
import com.easemybooking.userservice.dto.UpdateProfileRequest;
import com.easemybooking.userservice.dto.UserResponse;
import com.easemybooking.userservice.entity.User;
import com.easemybooking.userservice.exception.DuplicateUserException;
import com.easemybooking.userservice.exception.UserNotFoundException;
import com.easemybooking.userservice.repository.UserRepository;
import com.easemybooking.userservice.security.JwtTokenProvider;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.bind.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserRepository userRepository;
    private final JwtTokenProvider jwtTokenProvider;

    @GetMapping("/{userId}")
    public ResponseEntity<UserResponse> getUserById(@PathVariable Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));

        UserResponse response = UserResponse.builder()
                .userId(user.getUserId())
                .username(user.getUsername())
                .userRole(user.getUserRole())
                .email(user.getEmail())
                .phone(user.getPhone())
                .fullName(user.getFullName())
                .createdAt(user.getCreatedAt())
                .build();

        return ResponseEntity.ok(response);
    }

    @PutMapping("/me")
    public ResponseEntity<AuthResponse> updateProfile(
            Authentication authentication,
            @Valid @RequestBody UpdateProfileRequest request) {

        Long userId = Long.valueOf(authentication.getName());

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));

        boolean usernameChanged = !user.getUsername().equalsIgnoreCase(request.getUsername());
        if (usernameChanged && userRepository.existsByUsername(request.getUsername())) {
            throw new DuplicateUserException(
                    "Username '" + request.getUsername() + "' is already taken");
        }

        if (!user.getEmail().equalsIgnoreCase(request.getEmail())
                && userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateUserException(
                    "An account with email '" + request.getEmail() + "' already exists");
        }

        if (request.getPhone() != null
                && !request.getPhone().equals(user.getPhone())
                && userRepository.existsByPhone(request.getPhone())) {
            throw new DuplicateUserException(
                    "An account with phone '" + request.getPhone() + "' already exists");
        }

        user.setUsername(request.getUsername());
        user.setFullName(request.getFullName());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());

        User saved = userRepository.save(user);

        String token = jwtTokenProvider.generateToken(saved);

        UserResponse userResponse = UserResponse.builder()
                .userId(saved.getUserId())
                .username(saved.getUsername())
                .userRole(saved.getUserRole())
                .email(saved.getEmail())
                .phone(saved.getPhone())
                .fullName(saved.getFullName())
                .createdAt(saved.getCreatedAt())
                .build();

        return ResponseEntity.ok(
                AuthResponse.builder()
                        .accessToken(token)
                        .user(userResponse)
                        .build());
    }
}
