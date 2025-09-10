package com.example.backend.service;

import com.example.backend.dto.RequestDTO.BoardsRequestDTO;
import com.example.backend.dto.ResponseDTO.BoardsResponseDTO;

public interface BoardsService {
    BoardsResponseDTO createBoard(Long usersId, BoardsRequestDTO boardsRequestDTO);

    BoardsResponseDTO updateBoard(Long usersId, Long boardId, BoardsRequestDTO boardsRequestDTO);
}