package com.example.backend.dto.ResponseDTO;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class WorkSpacesResponseDTO {
    private Long id;
    private String name;
    private LocalDateTime createdAt;
    private String workspaceCode;
}
