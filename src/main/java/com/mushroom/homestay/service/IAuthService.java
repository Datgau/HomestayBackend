package com.mushroom.homestay.service;

import com.mushroom.homestay.dto.request.LoginRequest;
import com.mushroom.homestay.dto.request.RegisterRequest;
import com.mushroom.homestay.dto.response.AuthResponse;

public interface IAuthService {
    AuthResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
    AuthResponse refreshToken(String refreshToken);
}
