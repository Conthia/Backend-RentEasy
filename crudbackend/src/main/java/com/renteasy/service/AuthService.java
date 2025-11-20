package com.renteasy.service;

import com.renteasy.dto.JwtResponseDTO;
import com.renteasy.dto.LoginRequestDTO;
import com.renteasy.dto.RegisterRequestDTO;

public interface AuthService {
    JwtResponseDTO authenticateUser(LoginRequestDTO loginRequest);
    String registerUser(RegisterRequestDTO registerRequest);
    boolean isUsernameAvailable(String username);
    boolean isEmailAvailable(String email);
}






