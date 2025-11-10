package com.digitaltolk.service;

import com.digitaltolk.dto.LoginRequest;
import com.digitaltolk.dto.LoginResponse;

public interface AuthService {
    LoginResponse login(LoginRequest request);
    boolean validateToken(String token);
}

