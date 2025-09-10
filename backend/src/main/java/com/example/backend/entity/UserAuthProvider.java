package com.example.backend.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "user_auth_provider", uniqueConstraints = @UniqueConstraint(name = "uk_user_provider", columnNames = {
        "user_id", "auth_provider" }))
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserAuthProvider {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 255, nullable = false)
    private String authProvider;

    @Column(length = 255)
    private String avatarUrl;

    @Column(length = 50, nullable = false)
    private String displayName;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private Users users;
}
