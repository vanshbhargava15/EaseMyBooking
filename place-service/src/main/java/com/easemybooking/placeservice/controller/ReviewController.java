package com.easemybooking.placeservice.controller;

import com.easemybooking.placeservice.dto.OwnerResponseRequest;
import com.easemybooking.placeservice.dto.ReviewRequest;
import com.easemybooking.placeservice.dto.ReviewResponse;
import com.easemybooking.placeservice.security.AuthenticatedUser;
import com.easemybooking.placeservice.service.ReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    @PostMapping("/api/places/{placeId}/reviews")
    public ResponseEntity<ReviewResponse> addReview(
            @PathVariable UUID placeId,
            @Valid @RequestBody ReviewRequest request,
            @AuthenticationPrincipal AuthenticatedUser reviewer) {
        return new ResponseEntity<>(reviewService.addReview(placeId, request, reviewer), HttpStatus.CREATED);
    }

    @GetMapping("/api/places/{placeId}/reviews")
    public ResponseEntity<List<ReviewResponse>> getReviewsForPlace(@PathVariable UUID placeId) {
        return ResponseEntity.ok(reviewService.getReviewsForPlace(placeId));
    }

    @PatchMapping("/api/reviews/{reviewId}/response")
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<ReviewResponse> respondToReview(
            @PathVariable Long reviewId,
            @Valid @RequestBody OwnerResponseRequest request,
            @AuthenticationPrincipal AuthenticatedUser owner) {
        return ResponseEntity.ok(reviewService.respondToReview(reviewId, request, owner));
    }
}
