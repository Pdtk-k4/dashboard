package com.example.backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.backend.entity.WorkSpaces;

public interface WorkSpacesRepository extends JpaRepository<WorkSpaces, Long> {
    List<WorkSpaces> findByUsersId(Long usersId);

    Optional<WorkSpaces> findByWorkspaceCode(String joinCode);
}