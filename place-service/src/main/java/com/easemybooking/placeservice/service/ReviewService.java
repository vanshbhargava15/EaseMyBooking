package com.easemybooking.placeservice.service;

import com.easemybooking.placeservice.dto.OwnerResponseRequest;
import com.easemybooking.placeservice.dto.ReviewRequest;
import com.easemybooking.placeservice.dto.ReviewResponse;
import com.easemybooking.placeservice.security.AuthenticatedUser;

import java.util.List;
import java.util.UUID;

public interface ReviewService {

    ReviewResponse addReview(UUID placeId, ReviewRequest request, AuthenticatedUser reviewer);

    List<ReviewResponse> getReviewsForPlace(UUID placeId);

    ReviewResponse respondToReview(Long reviewId, OwnerResponseRequest request, AuthenticatedUser owner);
}
