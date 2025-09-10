package com.example.backend.dto.ResponseDTO;

import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LoginResponseDTO {
    private UsersResponseDTO usersResponseDTO;
    private String token;
}
