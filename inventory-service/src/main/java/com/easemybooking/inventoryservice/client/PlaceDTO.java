package com.easemybooking.inventoryservice.client;

import lombok.Data;

// Local, minimal shape of what Place Service returns -- only the fields
// this service actually needs (ownership verification), same pattern as
// place-service's own UserDTO for its call to user-service.
@Data
public class PlaceDTO {

    private String placeId;
    private Long ownerId;
    private String status;
}
