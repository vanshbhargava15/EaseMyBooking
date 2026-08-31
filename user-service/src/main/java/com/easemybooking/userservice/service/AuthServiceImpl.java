package com.easemybooking.userservice.service;

import com.easemybooking.userservice.dto.AuthResponse;
import com.easemybooking.userservice.dto.AdminRegisterRequest;
import com.easemybooking.userservice.dto.LoginRequest;
import com.easemybooking.userservice.dto.RegisterRequest;
import com.easemybooking.userservice.dto.UserResponse;
import com.easemybooking.userservice.entity.User;
import com.easemybooking.userservice.exception.DuplicateUserException;
import com.easemybooking.userservice.exception.InvalidCredentialsException;
import com.easemybooking.userservice.repository.UserRepository;
import com.easemybooking.userservice.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Value;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    @Value("${app.admin.creation-password}")
    private String adminCreationPassword;

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new DuplicateUserException(
                    "Username '" + request.getUsername() + "' is already taken"
            );
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateUserException(
                    "An account with email '" + request.getEmail() + "' already exists"
            );
        }
        if (request.getUserRole() == com.easemybooking.userservice.entity.UserRole.ADMIN) {
            if (request.getAdminCreationPassword() == null
                    || !adminCreationPassword.equals(
                    request.getAdminCreationPassword())) {
                throw new InvalidCredentialsException();
            }
        }
        User user = User.builder()
                .username(request.getUsername())
                .userRole(request.getUserRole())
                .email(request.getEmail())
                .phone(request.getPhone())
                .passwordHash(
                        passwordEncoder.encode(
                                request.getPassword()
                        )
                )
                .fullName(request.getFullName())
                .build();

        User saved = userRepository.save(user);
        return buildAuthResponse(saved);
    }

    @Override
    @Transactional
    public AuthResponse registerAdmin(AdminRegisterRequest request) {
        if (!adminCreationPassword.equals(request.getAdminCreationPassword())) {
            throw new InvalidCredentialsException();
        }
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new DuplicateUserException("Username '" + request.getUsername() + "' is already taken");
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateUserException("An account with email '" + request.getEmail() + "' already exists");
        }

        User admin = User.builder()
                .username(request.getUsername())
                .userRole(com.easemybooking.userservice.entity.UserRole.ADMIN)
                .email(request.getEmail())
                .phone(request.getPhone())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .fullName(request.getFullName())
                .build();

        return buildAuthResponse(userRepository.save(admin));
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(InvalidCredentialsException::new);

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new InvalidCredentialsException();
        }

        return buildAuthResponse(user);
    }

    private AuthResponse buildAuthResponse(User user) {
        String token = jwtTokenProvider.generateToken(user);

        UserResponse userResponse = UserResponse.builder()
                .userId(user.getUserId())
                .username(user.getUsername())
                .userRole(user.getUserRole())
                .email(user.getEmail())
                .phone(user.getPhone())
                .fullName(user.getFullName())
                .createdAt(user.getCreatedAt())
                .build();

        return AuthResponse.builder()
                .accessToken(token)
                .user(userResponse)
                .build();
    }
}
