package com.example.backend.dto.ResponseDTO;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserAuthProviderDTO {
    private Long id;
    private String authProvider;
    private String avatarUrl;
    private String displayName;
}
