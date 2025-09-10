package com.example.backend.entity;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "workspaces")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WorkSpaces {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 100, nullable = false)
    private String name;

    @ManyToOne
    @JoinColumn(name = "owner_id")
    private Users users;

    @Column
    private LocalDateTime createdAt;

    @Column(length = 15, unique = true, nullable = false)
    private String workspaceCode;

    @OneToMany(mappedBy = "workspaces", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<WorkspaceMembers> workspaceMembers = new HashSet<>();

    @OneToMany(mappedBy = "workspaces", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Invitations> invitations = new HashSet<>();

    @OneToMany(mappedBy = "workspaces", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Boards> boards = new HashSet<>();

}
