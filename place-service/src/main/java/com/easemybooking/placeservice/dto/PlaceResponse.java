package com.easemybooking.placeservice.dto;

import com.easemybooking.placeservice.entity.PlaceCategory;
import com.easemybooking.placeservice.entity.PlaceStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Getter
@Builder
@AllArgsConstructor
public class PlaceResponse {

    private UUID placeId;
    private Long ownerId;
    private String ownerName;
    private String name;
    private PlaceCategory category;
    private String description;
    private String address;
    private String city;
    private PlaceStatus status;
    private List<String> photoUrls;
    private BigDecimal adultTicketPrice;
    private BigDecimal childTicketPrice;
    private BigDecimal seniorTicketPrice;
    private BigDecimal avgRating;
    private Instant createdAt;
    private Instant updatedAt;
}
