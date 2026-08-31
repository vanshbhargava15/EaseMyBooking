package com.easemybooking.userservice.service;

import com.easemybooking.userservice.dto.AuthResponse;
import com.easemybooking.userservice.dto.LoginRequest;
import com.easemybooking.userservice.dto.RegisterRequest;
import com.easemybooking.userservice.dto.AdminRegisterRequest;

public interface AuthService {

    AuthResponse register(RegisterRequest request);

    AuthResponse registerAdmin(AdminRegisterRequest request);

    AuthResponse login(LoginRequest request);
}
