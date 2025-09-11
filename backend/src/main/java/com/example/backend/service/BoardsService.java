package com.example.backend.service;

import java.util.List;
import java.util.Optional;

import com.example.backend.dto.RequestDTO.BoardsRequestDTO;
import com.example.backend.dto.ResponseDTO.BoardsResponseDTO;

public interface BoardsService {

    List<BoardsResponseDTO> getBoardByWorkspace(Long workspaceId);

    BoardsResponseDTO createBoard(Long usersId, Long workspaceId, BoardsRequestDTO boardsRequestDTO);

    BoardsResponseDTO updateBoard(Long usersId, Long boardId, Long workspaceId, BoardsRequestDTO boardsRequestDTO);

    void deleteBoard(Long usersId, Long boardId, Long workspaceId);
}