package com.easemybooking.placeservice.dto;

import com.easemybooking.placeservice.entity.PlaceCategory;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
public class PlaceRequest {

    @NotBlank(message = "Place name is required")
    @Size(max = 200)
    private String name;

    @NotNull(message = "Category is required")
    private PlaceCategory category;

    private String description;

    @NotBlank(message = "Address is required")
    private String address;

    @NotBlank(message = "City is required")
    private String city;

    @Size(max = 4, message = "Maximum 4 photos allowed")
    private List<String> photoUrls;

    @NotNull(message = "Adult ticket price is required")
    @PositiveOrZero(message = "Adult ticket price cannot be negative")
    private BigDecimal adultTicketPrice;

    @PositiveOrZero(message = "Child ticket price cannot be negative")
    private BigDecimal childTicketPrice;

    @PositiveOrZero(message = "Senior ticket price cannot be negative")
    private BigDecimal seniorTicketPrice;
}
