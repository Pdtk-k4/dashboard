package com.example.backend.service;

import com.example.backend.dto.RequestDTO.AcceptInvitationDTO;
import com.example.backend.dto.RequestDTO.InvitationRequest;
import com.example.backend.dto.RequestDTO.JoinRequestDTO;
import com.example.backend.dto.RequestDTO.WorkspaceRequestDTO;
import com.example.backend.dto.ResponseDTO.WorkSpacesResponseDTO;

public interface WorkSpacesService {
    WorkSpacesResponseDTO createWorkspace(Long ownerId, WorkspaceRequestDTO workspaceRequestDTO);

    WorkSpacesResponseDTO updateWorkSpace(Long ownerId, Long workspaceId, WorkspaceRequestDTO workSpacesDTO);

    void deleteWorkSpace(Long workspaceId, Long usersId);

    // void addMember(Long workspaceId, Long usersId, WorkspaceMembersDTO
    // workspaceMembersDTO);

    void updateMemberRole(Long workspacdeId, Long ownerId, Long memberId, Long roleId);

    String createInvitation(Long workspaceId, Long usersId, InvitationRequest invitationRequest);

    void acceptInvitation(String inviteCode, Long usersId);

    void joinWorkspaceByCode(JoinRequestDTO joinRequestDTO, Long usersId);

    void removeMember(Long workspaceId, Long userId, Long memberId);
}