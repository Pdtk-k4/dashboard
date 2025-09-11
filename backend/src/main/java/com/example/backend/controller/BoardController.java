package com.example.backend.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.backend.dto.RequestDTO.BoardsRequestDTO;
import com.example.backend.dto.ResponseDTO.BoardsResponseDTO;
import com.example.backend.service.BoardsService;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.example.backend.util.SecurityUtil;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.GetMapping;

@RestController
@RequestMapping("/api/boards")
public class BoardController {

    @Autowired
    private BoardsService boardsService;

    @GetMapping("/workspaces/{workspaceId}")
    public ResponseEntity<List<BoardsResponseDTO>> getBoardListByWorkspace(@PathVariable Long workspaceId) {
        List<BoardsResponseDTO> boardList = boardsService.getBoardByWorkspace(workspaceId);
        return ResponseEntity.ok(boardList);
    }

    @PostMapping("/workspaces/{workspaceId}")
    public ResponseEntity<BoardsResponseDTO> create(@PathVariable Long workspaceId,
            @RequestBody BoardsRequestDTO boardsRequestDTO) {
        UserDetails userDetails = SecurityUtil.getUserDetails();
        Long usersId = SecurityUtil.getUsersIdFromPrincipal(userDetails);
        BoardsResponseDTO create = boardsService.createBoard(usersId, workspaceId, boardsRequestDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(create);
    }

    @PutMapping("/{boardsId}/workspaces/{workspaceId}")
    public ResponseEntity<BoardsResponseDTO> update(@PathVariable Long boardsId, @PathVariable Long workspaceId,
            @RequestBody BoardsRequestDTO boardsRequestDTO) {
        UserDetails userDetails = SecurityUtil.getUserDetails();
        Long usersId = SecurityUtil.getUsersIdFromPrincipal(userDetails);
        BoardsResponseDTO update = boardsService.updateBoard(usersId, boardsId, workspaceId, boardsRequestDTO);
        return ResponseEntity.ok(update);
    }

    @DeleteMapping("/{boardsId}/workspaces/{workspaceId}")
    public ResponseEntity<Void> delete(@PathVariable Long boardsId, @PathVariable Long workspaceId) {
        UserDetails userDetails = SecurityUtil.getUserDetails();
        Long usersId = SecurityUtil.getUsersIdFromPrincipal(userDetails);
        boardsService.deleteBoard(usersId, boardsId, workspaceId);
        return ResponseEntity.noContent().build();
    }

}
