package com.example.backend.entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "invitations")
@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class Invitations {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "workspace_id", nullable = false)
    private WorkSpaces workspaces;

    @Column(length = 100, nullable = false)
    private String inviteEmail;

    @Column(length = 50, nullable = false, unique = true)
    private String inviteCode;

    @Column(nullable = false)
    private String status;

    @Column
    private LocalDateTime createdAt;

    @Column
    private LocalDateTime expiresaAt;
}
