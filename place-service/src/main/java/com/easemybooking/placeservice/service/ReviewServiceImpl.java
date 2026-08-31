package com.easemybooking.placeservice.service;

import com.easemybooking.placeservice.dto.OwnerResponseRequest;
import com.easemybooking.placeservice.dto.ReviewRequest;
import com.easemybooking.placeservice.dto.ReviewResponse;
import com.easemybooking.placeservice.entity.Place;
import com.easemybooking.placeservice.entity.Review;
import com.easemybooking.placeservice.exception.NotPlaceOwnerException;
import com.easemybooking.placeservice.exception.PlaceNotFoundException;
import com.easemybooking.placeservice.exception.ReviewNotFoundException;
import com.easemybooking.placeservice.repository.PlaceRepository;
import com.easemybooking.placeservice.repository.ReviewRepository;
import com.easemybooking.placeservice.security.AuthenticatedUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ReviewServiceImpl implements ReviewService {

    private final ReviewRepository reviewRepository;
    private final PlaceRepository placeRepository;

    @Override
    public ReviewResponse addReview(UUID placeId, ReviewRequest request, AuthenticatedUser reviewer) {
        if (!placeRepository.existsById(placeId)) {
            throw new PlaceNotFoundException(placeId);
        }

        Review review = Review.builder()
                .placeId(placeId)
                .bookingId(request.getBookingId())
                .userId(reviewer.userId())
                .rating(request.getRating())
                .comment(request.getComment())
                .build();

        return toResponse(reviewRepository.save(review));
    }

    @Override
    public List<ReviewResponse> getReviewsForPlace(UUID placeId) {
        return reviewRepository.findByPlaceId(placeId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public ReviewResponse respondToReview(Long reviewId, OwnerResponseRequest request, AuthenticatedUser owner) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ReviewNotFoundException(reviewId));

        Place place = placeRepository.findById(review.getPlaceId())
                .orElseThrow(() -> new PlaceNotFoundException(review.getPlaceId()));

        if (!place.getOwnerId().equals(owner.userId())) {
            throw new NotPlaceOwnerException();
        }

        review.setOwnerResponse(request.getResponseText());
        return toResponse(reviewRepository.save(review));
    }

    private ReviewResponse toResponse(Review review) {
        return ReviewResponse.builder()
                .reviewId(review.getReviewId())
                .placeId(review.getPlaceId())
                .bookingId(review.getBookingId())
                .userId(review.getUserId())
                .rating(review.getRating())
                .comment(review.getComment())
                .ownerResponse(review.getOwnerResponse())
                .createdAt(review.getCreatedAt())
                .build();
    }
}
