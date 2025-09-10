package com.example.backend.dto.RequestDTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AssignRolesDTO {
    private Long roles; // vai trò owner/admin
    private Long memberId; // id member
}
