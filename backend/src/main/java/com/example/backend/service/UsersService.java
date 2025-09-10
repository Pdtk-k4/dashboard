package com.example.backend.service;

import com.example.backend.dto.RequestDTO.LoginRequestDTO;
import com.example.backend.dto.RequestDTO.RegisterRequestDTO;
import com.example.backend.dto.ResponseDTO.LoginResponseDTO;

public interface UsersService {
    LoginResponseDTO login(LoginRequestDTO loginRequestDTO);

    LoginResponseDTO register(RegisterRequestDTO registerRequestDTO);
}
