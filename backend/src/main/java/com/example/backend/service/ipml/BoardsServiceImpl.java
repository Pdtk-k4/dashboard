package com.example.backend.service.ipml;

import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.backend.dto.RequestDTO.BoardsRequestDTO;
import com.example.backend.dto.ResponseDTO.BoardsResponseDTO;
import com.example.backend.entity.Boards;
import com.example.backend.entity.WorkSpaces;
import com.example.backend.exception.AccessDeniedException;
import com.example.backend.exception.ResourceNotFoundException;
import com.example.backend.mapper.BoardsMapper;
import com.example.backend.repository.BoardsRepository;
import com.example.backend.repository.PermissionsRepository;
import com.example.backend.repository.WorkSpacesRepository;
import com.example.backend.service.BoardsService;

@Service
public class BoardsServiceImpl implements BoardsService {

    @Autowired
    private BoardsRepository boardsRepository;

    @Autowired
    private BoardsMapper boardsMapper;

    @Autowired
    private WorkSpacesRepository workSpacesRepository;

    @Autowired
    private PermissionsRepository permissionsRepository;

    @Override
    public BoardsResponseDTO createBoard(Long usersId, BoardsRequestDTO boardsRequestDTO) {
        System.out.println(boardsRequestDTO.getWorkspaceId());
        if (!permissionsRepository.hasPermission(usersId, boardsRequestDTO.getWorkspaceId(), "CREATE_BOARD")) {
            throw new AccessDeniedException("Bạn không có quyền tạo board này");
        }

        WorkSpaces workSpaces = workSpacesRepository.findById(boardsRequestDTO.getWorkspaceId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "WorkSpace với ID " + boardsRequestDTO.getWorkspaceId() + " không tồn tại"));

        Boards boards = Boards.builder()
                .name(boardsRequestDTO.getName())
                .craetedAt(LocalDateTime.now())
                .workspaces(workSpaces)
                .build();
        boardsRepository.save(boards);
        BoardsResponseDTO boardsResponseDTO = boardsMapper.toDto(boards);
        return boardsResponseDTO;
    }

    @Override
    public BoardsResponseDTO updateBoard(Long usersId, Long boardId, BoardsRequestDTO boardsRequestDTO) {
        if (!permissionsRepository.hasPermission(usersId, boardsRequestDTO.getWorkspaceId(), "UPDATE_BOARD")) {
            throw new AccessDeniedException("Bạn không có quyền sửa board này");
        }

        Boards boards = boardsRepository.findById(boardId).orElseThrow(() -> new ResourceNotFoundException(
                "Boards với ID " + boardId + " không tồn tại"));
        boards.setName(boardsRequestDTO.getName());
        boardsRepository.save(boards);
        BoardsResponseDTO boardsResponseDTO = boardsMapper.toDto(boards);
        return boardsResponseDTO;
    }

}
