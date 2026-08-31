package com.easemybooking.placeservice.service;

import com.easemybooking.placeservice.client.UserServiceClient;
import com.easemybooking.placeservice.dto.PlaceRequest;
import com.easemybooking.placeservice.dto.PlaceResponse;
import com.easemybooking.placeservice.dto.UserDTO;
import com.easemybooking.placeservice.entity.Place;
import com.easemybooking.placeservice.entity.PlaceStatus;
import com.easemybooking.placeservice.exception.NotPlaceOwnerException;
import com.easemybooking.placeservice.exception.PlaceNotFoundException;
import com.easemybooking.placeservice.repository.PlaceRepository;
import com.easemybooking.placeservice.security.AuthenticatedUser;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PlaceServiceImpl implements PlaceService {

    private final PlaceRepository placeRepository;
    private final UserServiceClient userServiceClient;
    private final ImageStorageService imageStorageService;

    @Override
    public PlaceResponse createPlace(PlaceRequest request, List<MultipartFile> images, AuthenticatedUser owner) {
        Place place = Place.builder()
                .ownerId(owner.userId())
                .name(request.getName())
                .category(request.getCategory())
                .description(request.getDescription())
                .address(request.getAddress())
                .city(request.getCity())
                .photoUrls(storeImages(images))
                .adultTicketPrice(request.getAdultTicketPrice())
                .childTicketPrice(request.getChildTicketPrice())
                .seniorTicketPrice(request.getSeniorTicketPrice())
                .build();

        return toResponse(placeRepository.save(place));
    }

    private String[] storeImages(List<MultipartFile> images) {
        if (images == null || images.isEmpty()) {
            return new String[0];
        }
        if (images.size() > 4) {
            throw new IllegalArgumentException("Maximum 4 photos allowed");
        }
        return images.stream()
                .filter(file -> file != null && !file.isEmpty())
                .map(imageStorageService::store)
                .toArray(String[]::new);
    }

    @Override
    public List<PlaceResponse> getAllPlaces() {
        // Public listing contains only approved places.
        return placeRepository.findByStatus(PlaceStatus.APPROVED).stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public List<PlaceResponse> getOwnerPlaces(Long ownerId) {
        return placeRepository.findByOwnerId(ownerId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public List<PlaceResponse> getAdminPlaces() {
        return placeRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public PlaceResponse getPlaceById(UUID placeId) {
        Place place = placeRepository.findById(placeId)
                .filter(p -> p.getStatus() == PlaceStatus.APPROVED)
                .orElseThrow(() -> new PlaceNotFoundException(placeId));
        return toResponse(place);
    }

    @Override
    public PlaceResponse updatePlace(UUID placeId, PlaceRequest request, AuthenticatedUser owner) {
        Place place = findPlaceOrThrow(placeId);
        assertOwnership(place, owner);

//        place.setName(request.getName());
        place.setCategory(request.getCategory());
        place.setDescription(request.getDescription());
        place.setAddress(request.getAddress());
        place.setCity(request.getCity());
        place.setPhotoUrls(request.getPhotoUrls() != null ? request.getPhotoUrls().toArray(new String[0]) : null);
        place.setAdultTicketPrice(request.getAdultTicketPrice());
        place.setChildTicketPrice(request.getChildTicketPrice());
        place.setSeniorTicketPrice(request.getSeniorTicketPrice());

        return toResponse(placeRepository.save(place));
    }

    @Override
    public PlaceResponse updateStatus(UUID placeId, PlaceStatus status) {
        Place place = findPlaceOrThrow(placeId);
        place.setStatus(status);
        return toResponse(placeRepository.save(place));
    }

    @Override
    public void deletePlace(UUID placeId, AuthenticatedUser owner) {
        Place place = findPlaceOrThrow(placeId);
        assertOwnership(place, owner);
        placeRepository.delete(place);
    }

    private Place findPlaceOrThrow(UUID placeId) {
        return placeRepository.findById(placeId)
                .orElseThrow(() -> new PlaceNotFoundException(placeId));
    }

    private void assertOwnership(Place place, AuthenticatedUser user) {
        if (!place.getOwnerId().equals(user.userId())) {
            throw new NotPlaceOwnerException();
        }
    }

    private PlaceResponse toResponse(Place place) {
        return PlaceResponse.builder()
                .placeId(place.getPlaceId())
                .ownerId(place.getOwnerId())
                .ownerName(fetchOwnerName(place.getOwnerId()))
                .name(place.getName())
                .category(place.getCategory())
                .description(place.getDescription())
                .address(place.getAddress())
                .city(place.getCity())
                .status(place.getStatus())
                .photoUrls(place.getPhotoUrls() != null ? List.of(place.getPhotoUrls()) : List.of())
                .adultTicketPrice(place.getAdultTicketPrice())
                .childTicketPrice(place.getChildTicketPrice())
                .seniorTicketPrice(place.getSeniorTicketPrice())
                .avgRating(place.getAvgRating())
                .createdAt(place.getCreatedAt())
                .updatedAt(place.getUpdatedAt())
                .build();
    }

    private String fetchOwnerName(Long ownerId) {
        try {
            UserDTO owner = userServiceClient.getUserById(ownerId);
            return owner.getFullName();
        } catch (FeignException ex) {
            return null;
        }
    }
}
