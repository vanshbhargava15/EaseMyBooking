package com.easemybooking.bookingservice.provider;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class MockUserContextProvider implements UserContextProvider {

    private static final String USER_ID_HEADER = "X-User-Id";

    private final HttpServletRequest request;

    @Override
    public UUID getCurrentUserId() {
        String userId = request.getHeader(USER_ID_HEADER);

        if (userId == null || userId.isBlank()) {
            throw new IllegalArgumentException("X-User-Id header is required");
        }

        try {
            return UUID.fromString(userId);
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("Invalid user ID");
        }
    }
}