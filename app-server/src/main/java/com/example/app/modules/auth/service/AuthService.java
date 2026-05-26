package com.example.app.modules.auth.service;

import com.example.app.modules.auth.dto.LoginRequest;
import com.example.app.modules.auth.dto.LoginResponse;

public interface AuthService {

    LoginResponse login(LoginRequest request);
}
