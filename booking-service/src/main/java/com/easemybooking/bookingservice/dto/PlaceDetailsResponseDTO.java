package com.easemybooking.bookingservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlaceDetailsResponseDTO {
    private UUID placeId;
    private BigDecimal adultPrice;
    private BigDecimal childrenPrice;
    private BigDecimal seniorCitizenPrice;
}
