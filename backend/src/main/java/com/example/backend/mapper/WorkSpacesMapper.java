package com.example.backend.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.example.backend.dto.ResponseDTO.WorkSpacesResponseDTO;
import com.example.backend.entity.WorkSpaces;

@Mapper(componentModel = "spring")
public interface WorkSpacesMapper {

    WorkSpacesResponseDTO toDto(WorkSpaces workSpaces);

    WorkSpaces toEntity(WorkSpacesResponseDTO workSpacesDTO);
}
