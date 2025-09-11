package com.example.backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.backend.entity.Boards;

public interface BoardsRepository extends JpaRepository<Boards, Long> {
    List<Boards> findByWorkspacesId(Long workspacesId);
}
