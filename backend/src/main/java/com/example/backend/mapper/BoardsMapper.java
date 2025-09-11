package com.example.backend.mapper;

import java.util.List;

import org.mapstruct.Mapper;

import com.example.backend.dto.RequestDTO.BoardsRequestDTO;
import com.example.backend.dto.ResponseDTO.BoardsResponseDTO;
import com.example.backend.entity.Boards;

@Mapper(componentModel = "spring")
public interface BoardsMapper {

    BoardsResponseDTO toDto(Boards boards);

    Boards toEntity(BoardsResponseDTO boardsResponseDTO);

    List<BoardsResponseDTO> toDtoList(List<Boards> boards);

    List<Boards> toEntityList(List<BoardsRequestDTO> boardsResponseDTO);

}
