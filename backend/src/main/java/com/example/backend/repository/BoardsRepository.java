package com.example.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.backend.entity.Boards;

public interface BoardsRepository extends JpaRepository<Boards, Long> {

}
