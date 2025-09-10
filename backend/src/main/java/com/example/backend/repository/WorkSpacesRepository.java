package com.example.backend.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.backend.entity.WorkSpaces;

public interface WorkSpacesRepository extends JpaRepository<WorkSpaces, Long> {
    Optional<WorkSpaces> findByUsersId(Long ownerId);

    Optional<WorkSpaces> findByWorkspaceCode(String joinCode);
}