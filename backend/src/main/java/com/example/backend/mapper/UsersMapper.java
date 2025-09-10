package com.example.backend.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.example.backend.dto.ResponseDTO.UsersResponseDTO;
import com.example.backend.entity.Users;

@Mapper(componentModel = "spring")
public interface UsersMapper {
    UsersResponseDTO toDto(Users users);

    @Mapping(target = "passwordHash", ignore = true)
    Users toEntity(UsersResponseDTO usersResponseDTO);
}
