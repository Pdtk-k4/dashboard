package com.example.backend.dto.ResponseDTO;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UsersResponseDTO {
    private Long id;
    private String email;
    private LocalDateTime createdAt;
    private String avatarUrl;
    private String displayName;
}
