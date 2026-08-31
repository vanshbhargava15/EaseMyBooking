package com.easemybooking.bookingservice.client;

import lombok.Data;
import java.math.BigDecimal;
import java.util.UUID;

@Data
public class PlaceRemoteResponse {
    private UUID placeId;
    private BigDecimal adultTicketPrice;
    private BigDecimal childTicketPrice;
    private BigDecimal seniorTicketPrice;
}
