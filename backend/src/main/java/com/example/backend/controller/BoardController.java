package com.example.backend.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.backend.dto.RequestDTO.BoardsRequestDTO;
import com.example.backend.dto.ResponseDTO.BoardsResponseDTO;
import com.example.backend.service.BoardsService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.example.backend.util.SecurityUtil;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;

@RestController
@RequestMapping("/api/boards")
public class BoardController {

    @Autowired
    private BoardsService boardsService;

    @PostMapping
    public ResponseEntity<BoardsResponseDTO> create(@RequestBody BoardsRequestDTO boardsRequestDTO) {
        UserDetails userDetails = SecurityUtil.getUserDetails();
        Long usersId = SecurityUtil.getUsersIdFromPrincipal(userDetails);
        BoardsResponseDTO create = boardsService.createBoard(usersId, boardsRequestDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(create);
    }

    @PutMapping("/{boardsId}")
    public ResponseEntity<BoardsResponseDTO> update(@PathVariable Long boardsId,
            @RequestBody BoardsRequestDTO boardsRequestDTO) {
        UserDetails userDetails = SecurityUtil.getUserDetails();
        Long usersId = SecurityUtil.getUsersIdFromPrincipal(userDetails);
        BoardsResponseDTO update = boardsService.updateBoard(usersId, boardsId, boardsRequestDTO);
        return ResponseEntity.ok(update);
    }

}
