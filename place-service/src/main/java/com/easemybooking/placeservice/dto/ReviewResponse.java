package com.easemybooking.placeservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Builder
@AllArgsConstructor
public class ReviewResponse {

    private Long reviewId;
    private UUID placeId;
    private Long bookingId;
    private Long userId;
    private int rating;
    private String comment;
    private String ownerResponse;
    private Instant createdAt;
}
