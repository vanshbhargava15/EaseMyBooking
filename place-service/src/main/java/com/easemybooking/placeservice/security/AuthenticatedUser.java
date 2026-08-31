package com.easemybooking.placeservice.security;

public record AuthenticatedUser(Long userId, String username, String role) {
}
