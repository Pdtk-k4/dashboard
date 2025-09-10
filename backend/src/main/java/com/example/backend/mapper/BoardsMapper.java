package com.example.backend.mapper;

import org.mapstruct.Mapper;

import com.example.backend.dto.ResponseDTO.BoardsResponseDTO;
import com.example.backend.entity.Boards;

@Mapper(componentModel = "spring")
public interface BoardsMapper {

    BoardsResponseDTO toDto(Boards boards);

    Boards toEntity(BoardsResponseDTO boardsResponseDTO);

}
