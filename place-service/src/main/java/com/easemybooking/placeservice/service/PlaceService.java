package com.easemybooking.placeservice.service;

import com.easemybooking.placeservice.dto.PlaceRequest;
import com.easemybooking.placeservice.dto.PlaceResponse;
import com.easemybooking.placeservice.entity.PlaceStatus;
import com.easemybooking.placeservice.security.AuthenticatedUser;

import java.util.List;
import org.springframework.web.multipart.MultipartFile;
import java.util.UUID;

public interface PlaceService {

    PlaceResponse createPlace(PlaceRequest request, List<MultipartFile> images, AuthenticatedUser owner);

    List<PlaceResponse> getAllPlaces();

    List<PlaceResponse> getOwnerPlaces(Long ownerId);

    List<PlaceResponse> getAdminPlaces();

    PlaceResponse getPlaceById(UUID placeId);

    PlaceResponse updatePlace(UUID placeId, PlaceRequest request, AuthenticatedUser owner);

    void deletePlace(UUID placeId, AuthenticatedUser owner);

    PlaceResponse updateStatus(UUID placeId, PlaceStatus status);
}
