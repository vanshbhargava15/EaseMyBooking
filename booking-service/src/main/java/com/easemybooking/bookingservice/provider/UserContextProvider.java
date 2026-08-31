package com.easemybooking.bookingservice.provider;

import java.util.UUID;

public interface UserContextProvider {
    UUID getCurrentUserId();
}