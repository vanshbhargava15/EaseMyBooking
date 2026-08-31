package com.easemybooking.placeservice.controller;

import com.easemybooking.placeservice.dto.PlaceRequest;
import com.easemybooking.placeservice.dto.PlaceResponse;
import com.easemybooking.placeservice.entity.PlaceStatus;
import com.easemybooking.placeservice.security.AuthenticatedUser;
import com.easemybooking.placeservice.service.ImageStorageService;
import com.easemybooking.placeservice.service.PlaceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/places")
@RequiredArgsConstructor
public class PlaceController {

    private final PlaceService placeService;
    private final ImageStorageService imageStorageService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<PlaceResponse> createPlace(
            @Valid @ModelAttribute PlaceRequest request,
            @RequestPart(value = "images", required = false) List<MultipartFile> images,
            @AuthenticationPrincipal AuthenticatedUser owner) {
        return new ResponseEntity<>(placeService.createPlace(request, images, owner), HttpStatus.CREATED);
    }

    @GetMapping("/images/{filename:.+}")
    public ResponseEntity<Resource> getImage(@PathVariable String filename) {
        Resource resource = imageStorageService.load(filename);
        if (resource == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(imageStorageService.contentType(filename)))
                .header(HttpHeaders.CACHE_CONTROL, "public, max-age=86400")
                .body(resource);
    }

    @GetMapping
    public ResponseEntity<List<PlaceResponse>> getAllPlaces() {
        return ResponseEntity.ok(placeService.getAllPlaces());
    }

    @GetMapping("/owner")
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<List<PlaceResponse>> getOwnerPlaces(
            @AuthenticationPrincipal AuthenticatedUser owner) {
        return ResponseEntity.ok(placeService.getOwnerPlaces(owner.userId()));
    }

    @GetMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<PlaceResponse>> getAdminPlaces() {
        return ResponseEntity.ok(placeService.getAdminPlaces());
    }

    @GetMapping("/{placeId}")
    public ResponseEntity<PlaceResponse> getPlaceById(@PathVariable UUID placeId) {
        return ResponseEntity.ok(placeService.getPlaceById(placeId));
    }

    @PutMapping("/{placeId}")
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<PlaceResponse> updatePlace(
            @PathVariable UUID placeId,
            @Valid @RequestBody PlaceRequest request,
            @AuthenticationPrincipal AuthenticatedUser owner) {
        return ResponseEntity.ok(placeService.updatePlace(placeId, request, owner));
    }

    @PatchMapping("/{placeId}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PlaceResponse> updateStatus(
            @PathVariable UUID placeId,
            @RequestParam PlaceStatus status) {
        return ResponseEntity.ok(placeService.updateStatus(placeId, status));
    }

    @DeleteMapping("/{placeId}")
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<Void> deletePlace(
            @PathVariable UUID placeId,
            @AuthenticationPrincipal AuthenticatedUser owner) {
        placeService.deletePlace(placeId, owner);
        return ResponseEntity.noContent().build();
    }
}
