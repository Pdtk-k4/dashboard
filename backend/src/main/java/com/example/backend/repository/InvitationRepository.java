package com.example.backend.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.backend.entity.Invitations;
import com.example.backend.entity.WorkSpaces;

public interface InvitationRepository extends JpaRepository<Invitations, Long> {
    Optional<Invitations> findByInviteCodeAndStatus(String inviteCode, String status);

    boolean existsByInviteEmailAndWorkspacesAndStatus(String inviteEmail, WorkSpaces workSpaces, String status);
}
