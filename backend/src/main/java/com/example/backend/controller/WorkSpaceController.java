package com.example.backend.controller;

import com.example.backend.config.AppProperties;
import com.example.backend.dto.RequestDTO.InvitationRequest;
import com.example.backend.dto.RequestDTO.JoinRequestDTO;
import com.example.backend.dto.RequestDTO.UpdateMemberRoleRequestDTO;
import com.example.backend.dto.RequestDTO.WorkspaceRequestDTO;
import com.example.backend.dto.ResponseDTO.WorkSpacesResponseDTO;
import com.example.backend.service.WorkSpacesService;
import com.example.backend.util.SecurityUtil;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/workspaces")
public class WorkSpaceController {
    @Autowired
    private AppProperties appProperties;

    @Autowired
    private WorkSpacesService workSpacesService;

    @GetMapping
    public ResponseEntity<List<WorkSpacesResponseDTO>> getWorkspaceByUser() {
        UserDetails userDetails = SecurityUtil.getUserDetails();
        Long usersId = SecurityUtil.getUsersIdFromPrincipal(userDetails);
        List<WorkSpacesResponseDTO> workSpaceList = workSpacesService.getWorkspaceByUser(usersId);
        return ResponseEntity.ok(workSpaceList);
    }

    @PostMapping
    public ResponseEntity<WorkSpacesResponseDTO> create(@RequestBody WorkspaceRequestDTO workSpacesDTO) {
        UserDetails userDetails = SecurityUtil.getUserDetails();
        Long ownerId = SecurityUtil.getUsersIdFromPrincipal(userDetails);
        WorkSpacesResponseDTO created = workSpacesService.createWorkspace(ownerId, workSpacesDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{workspaceId}")
    public ResponseEntity<WorkSpacesResponseDTO> update(@PathVariable Long workspaceId,
            @RequestBody WorkspaceRequestDTO workSpacesDTO) {
        UserDetails userDetails = SecurityUtil.getUserDetails();
        Long ownerId = SecurityUtil.getUsersIdFromPrincipal(userDetails);
        WorkSpacesResponseDTO updated = workSpacesService.updateWorkSpace(ownerId, workspaceId, workSpacesDTO);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{workspaceId}")
    public ResponseEntity<Void> deleted(@PathVariable Long workspaceId) {
        UserDetails userDetails = SecurityUtil.getUserDetails();
        Long ownerId = SecurityUtil.getUsersIdFromPrincipal(userDetails);
        workSpacesService.deleteWorkSpace(workspaceId, ownerId);
        return ResponseEntity.noContent().build();
    }

    // @PostMapping("/{workspaceId}/members")
    // public ResponseEntity<Void> addMember(@PathVariable Long workspaceId,
    // @RequestBody Long usersId,
    // @RequestBody WorkspaceMembersDTO workspaceMembersDTO) {
    // workSpacesService.addMember(workspaceId, usersId, workspaceMembersDTO);
    // return ResponseEntity.status(HttpStatus.CREATED).build();
    // }

    @PutMapping("/{workspaceId}/members/{memberId}")
    public ResponseEntity<Void> updateMemberRole(@PathVariable Long workspaceId, @PathVariable Long memberId,
            @RequestBody UpdateMemberRoleRequestDTO updateMemberRoleRequestDTO) {
        UserDetails userDetails = SecurityUtil.getUserDetails();
        Long usersId = SecurityUtil.getUsersIdFromPrincipal(userDetails);
        workSpacesService.updateMemberRole(workspaceId, usersId, memberId, updateMemberRoleRequestDTO.getRoleId());
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{workspaceId}/invitations")
    public ResponseEntity<String> createInvitation(@PathVariable Long workspaceId,
            @RequestBody InvitationRequest invitationRequest) {
        UserDetails userDetails = SecurityUtil.getUserDetails();
        Long usersId = SecurityUtil.getUsersIdFromPrincipal(userDetails);
        String inviteCode = workSpacesService.createInvitation(workspaceId, usersId, invitationRequest);
        String inviteLink = appProperties.getBaseUrl() + "/api/workspaces/invitations/accept/" + inviteCode;
        return ResponseEntity.status(HttpStatus.CREATED).body(inviteLink);
    }

    @PostMapping("/invitations/accept/{inviteCode}")
    public ResponseEntity<Void> acceptInvitation(@PathVariable String inviteCode) {
        UserDetails userDetails = SecurityUtil.getUserDetails();
        Long usersId = SecurityUtil.getUsersIdFromPrincipal(userDetails);
        workSpacesService.acceptInvitation(inviteCode, usersId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/join")
    public ResponseEntity<Void> joinByCode(@RequestBody JoinRequestDTO joinRequestDTO) {
        UserDetails userDetails = SecurityUtil.getUserDetails();
        Long usersId = SecurityUtil.getUsersIdFromPrincipal(userDetails);
        workSpacesService.joinWorkspaceByCode(joinRequestDTO, usersId);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{workspaceId}/members/{memberId}")
    public ResponseEntity<Void> removeMember(@PathVariable Long workspaceId, @PathVariable Long memberId) {
        UserDetails userDetails = SecurityUtil.getUserDetails();
        Long usersId = SecurityUtil.getUsersIdFromPrincipal(userDetails);
        workSpacesService.removeMember(workspaceId, usersId, memberId);
        return ResponseEntity.noContent().build();
    }

}
