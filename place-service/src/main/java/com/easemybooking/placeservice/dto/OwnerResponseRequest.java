package com.easemybooking.placeservice.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OwnerResponseRequest {

    @NotBlank(message = "Response text is required")
    private String responseText;
}
