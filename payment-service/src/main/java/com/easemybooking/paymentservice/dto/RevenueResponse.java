package com.easemybooking.paymentservice.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@Builder
public class RevenueResponse {
    private UUID placeId;
    private BigDecimal dailyRevenue;   // since start of today
    private BigDecimal weeklyRevenue;  // since start of this week (Monday)
    private BigDecimal monthlyRevenue; // since start of this month
}