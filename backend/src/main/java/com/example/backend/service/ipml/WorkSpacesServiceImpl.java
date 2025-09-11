package com.example.backend.service.ipml;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;

import com.example.backend.dto.*;
import com.example.backend.dto.RequestDTO.AcceptInvitationDTO;
import com.example.backend.dto.RequestDTO.AssignRolesDTO;
import com.example.backend.dto.RequestDTO.InvitationRequest;
import com.example.backend.dto.RequestDTO.JoinRequestDTO;
import com.example.backend.dto.RequestDTO.WorkspaceRequestDTO;
import com.example.backend.dto.ResponseDTO.WorkSpacesResponseDTO;
import com.example.backend.dto.ResponseDTO.WorkspaceMembersDTO;
import com.example.backend.entity.*;
import com.example.backend.exception.*;
import com.example.backend.mapper.WorkSpacesMapper;
import com.example.backend.repository.*;
import com.example.backend.service.WorkSpacesService;

@Service
public class WorkSpacesServiceImpl implements WorkSpacesService {

        @Autowired
        private InvitationRepository invitationRepository;

        @Autowired
        private UsersRepository usersRepository;

        @Autowired
        private WorkSpacesMapper workSpacesMapper;

        @Autowired
        private RolesRepository rolesRepository;

        @Autowired
        private WorkspaceMembersRepository workspaceMembersRepository;

        @Autowired
        private WorkSpacesRepository workSpacesRepository;

        @Autowired
        private PermissionsRepository permissionsRepository;

        @Override
        public List<WorkSpacesResponseDTO> getWorkspaceByUser(Long usersId) {
                List<WorkSpaces> workSpacesList = workSpacesRepository.findByUsersId(usersId);
                if (workSpacesList.isEmpty()) {
                        throw new ResourceAccessException("Không có Workspace nào của UsersId: " + usersId);
                }

                return workSpacesMapper.toDtoList(workSpacesList);
        }

        @Override
        public WorkSpacesResponseDTO createWorkspace(Long ownerId, WorkspaceRequestDTO workSpacesDTO) {
                System.out.println(ownerId);
                if (!permissionsRepository.hasGlobalPermission(ownerId, "CREATE_WORKSPACE")) {
                        throw new AccessDeniedException("Bạn không có quyền tạo WorkSpace này");
                }

                Users users = usersRepository.findById(ownerId)
                                .orElseThrow(() -> new ResourceNotFoundException("Id user không tồn tại"));

                String workspaceCode = UUID.randomUUID().toString().substring(0, 8);
                WorkSpaces workSpaces = WorkSpaces.builder()
                                .name(workSpacesDTO.getName())
                                .createdAt(LocalDateTime.now())
                                .users(users)
                                .workspaceCode(workspaceCode)
                                .build();
                workSpacesRepository.save(workSpaces);

                Roles userRole = rolesRepository.findByName("OWNER")
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Vai trò OWNER không tồn tại trong hệ thông"));

                if (!workspaceMembersRepository.existsByUsersIdAndRolesIdAndWorkspacesId(users.getId(),
                                userRole.getId(),
                                workSpaces.getId())) {
                        WorkspaceMembers workspaceMembers = WorkspaceMembers.builder()
                                        .users(users)
                                        .roles(userRole)
                                        .workspaces(workSpaces)
                                        .build();
                        workspaceMembersRepository.save(workspaceMembers);
                }
                WorkSpacesResponseDTO saved = workSpacesMapper.toDto(workSpaces);
                return saved;
        }

        @Override
        public WorkSpacesResponseDTO updateWorkSpace(Long ownerId, Long workspaceId,
                        WorkspaceRequestDTO workspaceRequestDTO) {
                System.out.println(ownerId);
                System.out.println(workspaceId);
                System.out.println(workspaceRequestDTO);
                if (!permissionsRepository.hasPermission(ownerId, workspaceId, "UPDATE_WORKSPACE")) {
                        throw new AccessDeniedException("Bạn không có quyền sửa WorkSpace này");
                }

                WorkSpaces workSpaces = workSpacesRepository.findById(workspaceId)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "WorkSpace với ID " + workspaceId + " không tồn tại"));
                workSpaces.setName(workspaceRequestDTO.getName());
                workSpacesRepository.save(workSpaces);
                WorkSpacesResponseDTO update = workSpacesMapper.toDto(workSpaces);
                return update;
        }

        @Override
        public void deleteWorkSpace(Long workspaceId, Long ownerId) {
                WorkSpaces workSpaces = workSpacesRepository.findById(workspaceId)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "WorkSpace với ID " + workspaceId + " không tồn tại"));

                if (!permissionsRepository.hasPermission(ownerId, workSpaces.getId(), "DELETE_WORKSPACE")) {
                        throw new AccessDeniedException("Bạn không có quyền xóa WorkSpace này");
                }

                WorkspaceMembers workspaceMembers = workspaceMembersRepository
                                .findByWorkspacesIdAndUsersId(workSpaces.getId(), workSpaces.getUsers().getId())
                                .orElseThrow(() -> new ResourceNotFoundException("WorkSpaceMember không tồn tại"));
                workspaceMembersRepository.delete(workspaceMembers);
                workSpacesRepository.delete(workSpaces);
        }

        // @Override
        // public void addMember(Long workspaceId, Long usersId, WorkspaceMembersDTO
        // workspaceMembersDTO) {
        // WorkSpaces workSpaces = workSpacesRepository.findById(workspaceId)
        // .orElseThrow(() -> new ResourceNotFoundException(
        // "WorkSpace với ID " + workspaceId + " không tồn tại"));

        // if (!permissionsRepository.hasPermission(usersId, workSpaces.getId(),
        // "INVITE_MEMBER")) {
        // throw new AccessDeniedException("Bạn không có quyền thêm thành viên vào
        // WorkSpace này");
        // }

        // Users users = usersRepository.findById(workspaceMembersDTO.getUsersId())
        // .orElseThrow(() -> new ResourceNotFoundException("Id user không tồn tại"));

        // if
        // (workspaceMembersRepository.existsByUsersIdAndWorkspacesId(workspaceMembersDTO.getUsersId(),
        // workspaceId)) {
        // throw new ConflictException("Người dùng đã là thành viên của WorkSpace này");
        // }

        // Roles roles = rolesRepository.findByName("MEMBER")
        // .orElseThrow(() -> new ResourceNotFoundException(
        // "Vai trò MEMBER không tồn tại trong hệ thống"));

        // WorkspaceMembers workspaceMembers = WorkspaceMembers.builder()
        // .users(users)
        // .workspaces(workSpaces)
        // .roles(roles)
        // .build();
        // workspaceMembersRepository.save(workspaceMembers);
        // }

        @Override
        public void updateMemberRole(Long workspacdeId, Long ownerId, Long memberId, Long roleId) {
                System.out.println(workspacdeId);
                if (!permissionsRepository.hasPermission(ownerId, workspacdeId, "MANAGE_ROLES")) {
                        throw new AccessDeniedException("Bạn không có quyền cập nhật vai trò trong WorkSpace này");
                }

                WorkspaceMembers workspaceMembers = workspaceMembersRepository
                                .findByWorkspacesIdAndUsersId(workspacdeId, memberId)
                                .orElseThrow(
                                                () -> new ResourceNotFoundException(
                                                                "Người dùng không phải là thành viên của WorkSpace này"));

                Roles roles = rolesRepository.findById(roleId)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Vai trò với ID " + roleId + " không tồn tại"));

                if (!roles.getName().equalsIgnoreCase("ADMIN") && !roles.getName().equalsIgnoreCase("MEMBER")) {
                        throw new AccessDeniedException("Vai trò không hợp lệ. Chỉ được phép gán ADMIN hoặc MEMBER");
                }

                workspaceMembers.setRoles(roles);
                workspaceMembersRepository.save(workspaceMembers);

        }

        @Override
        public String createInvitation(Long workspaceId, Long usersId, InvitationRequest invitationRequest) {
                WorkSpaces workSpaces = workSpacesRepository.findById(workspaceId)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "WorkSpace với ID " + workspaceId + " không tồn tại"));

                if (!permissionsRepository.hasPermission(usersId, workSpaces.getId(),
                                "INVITE_MEMBER")) {
                        throw new AccessDeniedException("Bạn không có quyền gửi lời mời cho WorkSpace này");
                }

                if (invitationRepository.existsByInviteEmailAndWorkspacesAndStatus(invitationRequest.getInviteEmail(),
                                workSpaces, "PENDING")) {
                        throw new ConflictException("Lời mời cho email này đã tồn tại và đang chờ xử lý");
                }

                String inviteCode = UUID.randomUUID().toString();

                Invitations invitations = Invitations.builder()
                                .workspaces(workSpaces)
                                .inviteEmail(invitationRequest.getInviteEmail())
                                .inviteCode(inviteCode)
                                .status("PENDING")
                                .createdAt(LocalDateTime.now())
                                .expiresaAt(LocalDateTime.now().plusDays(7))
                                .build();
                invitationRepository.save(invitations);

                return inviteCode;
        }

        @Override
        public void acceptInvitation(String inviteCode, Long usersId) {

                Invitations invitations = invitationRepository.findByInviteCodeAndStatus(inviteCode, "PENDING")
                                .orElseThrow(() -> new ResourceNotFoundException("Lời mời không tồn tại"));

                if (invitations.getExpiresaAt().isBefore(LocalDateTime.now())) {
                        invitations.setStatus("EXPIRED");
                        invitationRepository.save(invitations);
                        throw new IllegalStateException("Lời mời đã hết hạn");
                }

                Users users = usersRepository.findById(usersId)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Người dùng với ID: " + usersId + " không tồn tại"));
                System.out.println("id member:" + usersId);
                System.out.println(users.getEmail());
                System.out.println(invitations.getInviteEmail());
                if (!users.getEmail().equals(invitations.getInviteEmail())) {
                        throw new IllegalStateException("Email người dùng không khớp với lời mời");
                }

                if (workspaceMembersRepository.existsByUsersIdAndWorkspacesId(users.getId(),
                                invitations.getWorkspaces().getId())) {
                        invitations.setStatus("EXPIRED");
                        invitationRepository.save(invitations);
                        throw new ConflictException("Người dùng đã tồn tại trong workspace này.");
                }

                Roles roles = rolesRepository.findByName("MEMBER")
                                .orElseThrow(() -> new ResourceNotFoundException("Vai trò MENBER không tôn tại"));

                WorkspaceMembers workspaceMembers = WorkspaceMembers.builder()
                                .users(users)
                                .roles(roles)
                                .workspaces(invitations.getWorkspaces())
                                .build();

                workspaceMembersRepository.save(workspaceMembers);

                invitations.setStatus("ACCEPTED");
                invitationRepository.save(invitations);

        }

        @Override
        public void joinWorkspaceByCode(JoinRequestDTO joinRequestDTO, Long usersId) {
                System.out.println(joinRequestDTO);
                WorkSpaces workSpaces = workSpacesRepository.findByWorkspaceCode(joinRequestDTO.getJoinCode())
                                .orElseThrow(() -> new ResourceNotFoundException("Lời mời không tồn tại"));
                Users users = usersRepository.findById(usersId)
                                .orElseThrow(() -> new ResourceNotFoundException("Người dùng không tồn tại"));

                if (workspaceMembersRepository.existsByUsersIdAndWorkspacesId(users.getId(), workSpaces.getId())) {
                        throw new ConflictException("Bạn đã là thành viên của workspace này");
                }

                Roles roles = rolesRepository.findByName("MEMBER")
                                .orElseThrow(() -> new ResourceNotFoundException("Vai trò MEMBER không tồn tại"));

                WorkspaceMembers workspaceMembers = WorkspaceMembers.builder()
                                .users(users)
                                .workspaces(workSpaces)
                                .roles(roles)
                                .build();
                workspaceMembersRepository.save(workspaceMembers);
        }

        @Override
        public void removeMember(Long workspaceId, Long userId, Long memberId) {
                if (!permissionsRepository.hasPermission(userId, workspaceId, "REMOVE_MEMBER")) {
                        throw new AccessDeniedException("Bạn không có quyền xóa thành viên này");
                }
                WorkSpaces workSpaces = workSpacesRepository.findById(workspaceId)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "WorkSpace với ID " + workspaceId + "không tồn tại"));
                WorkspaceMembers workspaceMembers = workspaceMembersRepository
                                .findByWorkspacesIdAndUsersId(workSpaces.getId(), memberId).orElseThrow(
                                                () -> new ResourceNotFoundException(
                                                                "Người dùng không tồn tại"));
                workspaceMembersRepository.delete(workspaceMembers);
        }

}
