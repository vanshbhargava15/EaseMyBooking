package com.easemybooking.placeservice.dto;

import lombok.Getter;
import lombok.Setter;

/** Local, minimal shape of what User Service returns — only the fields
 *  Place Service actually needs, not the full User entity. */
@Getter
@Setter
public class UserDTO {

    private Long userId;
    private String username;
    private String fullName;
    private String email;
}
