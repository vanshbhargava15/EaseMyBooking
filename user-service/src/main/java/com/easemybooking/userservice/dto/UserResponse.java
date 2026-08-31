package com.easemybooking.userservice.dto;

import com.easemybooking.userservice.entity.UserRole;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;

@Getter
@Builder
@AllArgsConstructor
public class UserResponse {

    private Long userId;
    private String username;
    private UserRole userRole;
    private String email;
    private String phone;
    private String fullName;
    private Instant createdAt;
}
