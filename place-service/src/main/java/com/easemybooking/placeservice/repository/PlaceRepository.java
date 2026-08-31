package com.easemybooking.placeservice.repository;

import com.easemybooking.placeservice.entity.Place;
import com.easemybooking.placeservice.entity.PlaceStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;
import java.util.List;

public interface PlaceRepository extends JpaRepository<Place, UUID> {
    List<Place> findByStatus(PlaceStatus status);

    List<Place> findByOwnerId(Long ownerId);
}
