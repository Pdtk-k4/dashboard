package com.example.backend.dto.RequestDTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class JoinWorkspaceRequestDTO {
    private String code; // workspaceCode
    private Long memberId; // id member đang join
}
