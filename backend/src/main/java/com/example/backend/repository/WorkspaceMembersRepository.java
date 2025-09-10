package com.example.backend.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.backend.entity.WorkspaceMembers;

public interface WorkspaceMembersRepository extends JpaRepository<WorkspaceMembers, Long> {

    boolean existsByUsersIdAndRolesIdAndWorkspacesId(Long usersId, Long rolesId, Long workspacesId);

    boolean existsByUsersIdAndWorkspacesId(Long usersId, Long workspacesId);

    Optional<WorkspaceMembers> findByWorkspacesIdAndUsersId(Long workspacesId, Long usersId);
}
