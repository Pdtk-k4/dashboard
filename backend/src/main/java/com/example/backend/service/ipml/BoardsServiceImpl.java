package com.example.backend.service.ipml;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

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
    public List<BoardsResponseDTO> getBoardByWorkspace(Long workspaceId) {
        WorkSpaces workSpaces = workSpacesRepository.findById(workspaceId)
                .orElseThrow(() -> new ResourceNotFoundException("WorkSpace với ID " +
                        workspaceId + " không tồn tại"));

        List<Boards> boardsList = boardsRepository.findByWorkspacesId(workSpaces.getId());
        if (boardsList.isEmpty()) {
            throw new ResourceNotFoundException("Không có Board nào trong Workspace này");
        }
        return boardsMapper.toDtoList(boardsList);

    }

    @Override
    public BoardsResponseDTO createBoard(Long usersId, Long workspaceId, BoardsRequestDTO boardsRequestDTO) {
        if (!permissionsRepository.hasPermission(usersId, workspaceId, "CREATE_BOARD")) {
            throw new AccessDeniedException("Bạn không có quyền tạo board này");
        }

        WorkSpaces workSpaces = workSpacesRepository.findById(workspaceId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "WorkSpace với ID " + workspaceId + " không tồn tại"));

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
    public BoardsResponseDTO updateBoard(Long usersId, Long boardId, Long workspaceId,
            BoardsRequestDTO boardsRequestDTO) {
        if (!permissionsRepository.hasPermission(usersId, workspaceId, "UPDATE_BOARD")) {
            throw new AccessDeniedException("Bạn không có quyền sửa board này");
        }

        Boards boards = boardsRepository.findById(boardId).orElseThrow(() -> new ResourceNotFoundException(
                "Boards với ID " + boardId + " không tồn tại"));
        boards.setName(boardsRequestDTO.getName());
        boardsRepository.save(boards);
        BoardsResponseDTO boardsResponseDTO = boardsMapper.toDto(boards);
        return boardsResponseDTO;
    }

    @Override
    public void deleteBoard(Long usersId, Long boardId, Long workspaceId) {
        if (!permissionsRepository.hasPermission(usersId, workspaceId, "DELETE_BOARD")) {
            throw new AccessDeniedException("Bạn không có quyền xóa board này");
        }

        Boards boards = boardsRepository.findById(boardId)
                .orElseThrow(() -> new ResourceNotFoundException("Boards với ID " + boardId + " không tồn tại"));
        boardsRepository.delete(boards);
    }

}
