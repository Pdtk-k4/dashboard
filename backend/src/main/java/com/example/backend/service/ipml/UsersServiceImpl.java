package com.example.backend.service.ipml;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.backend.dto.*;
import com.example.backend.dto.RequestDTO.LoginRequestDTO;
import com.example.backend.dto.RequestDTO.RegisterRequestDTO;
import com.example.backend.dto.ResponseDTO.LoginResponseDTO;
import com.example.backend.dto.ResponseDTO.UsersResponseDTO;
import com.example.backend.entity.*;
import com.example.backend.repository.*;
import com.example.backend.service.UsersService;
import com.example.backend.util.JwtUtil;
import com.example.backend.exception.*;
import com.example.backend.mapper.UsersMapper;

import org.springframework.transaction.annotation.Transactional;

@Service
public class UsersServiceImpl implements UsersService {

        @Autowired
        private WorkspaceMembersRepository workspaceMembersRepository;

        @Autowired
        private RolesRepository rolesRepository;

        @Autowired
        private WorkSpacesRepository workSpacesRepository;
        @Autowired
        private BCryptPasswordEncoder passwordEncoder;

        @Autowired
        private UsersMapper usersMapper;

        @Autowired
        private JwtUtil jwtUtil;

        @Autowired
        private UsersRepository usersRepository;

        @Autowired
        private UserAuthProviderRepository userAuthProviderRepository;

        @Override
        @Transactional(readOnly = true)
        public LoginResponseDTO login(LoginRequestDTO loginRequestDTO) {
                Users users = usersRepository.findByEmail(loginRequestDTO.getEmail())
                                .orElseThrow(() -> new ResourceNotFoundException("Sai email hoặc email chưa tồn tại"));

                UserAuthProvider authProvider = userAuthProviderRepository.findByUsersAndAuthProvider(users, "LOCAL")
                                .orElseThrow(() -> new BadRequestException(
                                                "Tài khoản chưa được đăng ký với phương thức LOCAL"));

                if (!passwordEncoder.matches(loginRequestDTO.getPassword(), users.getPasswordHash())) {
                        throw new BadRequestException("Mật khẩu không đúng");
                }

                String token = jwtUtil.generateToken(users.getId(), users.getEmail());

                UsersResponseDTO usersResponseDTO = usersMapper.toDto(users);
                usersResponseDTO.setDisplayName(authProvider.getDisplayName());
                return new LoginResponseDTO(usersResponseDTO, token);
        }

        @Override
        public LoginResponseDTO register(RegisterRequestDTO registerRequestDTO) {
                Users users = usersRepository.findByEmail(registerRequestDTO.getEmail())
                                .map(existingUser -> {
                                        boolean hasLocal = userAuthProviderRepository
                                                        .findByUsersAndAuthProvider(existingUser, "LOCAL")
                                                        .isPresent();
                                        if (hasLocal) {
                                                throw new ConflictException("Email đã tồn tại trong hệ thống");
                                        }
                                        return existingUser;
                                }).orElseGet(() -> {
                                        Users newUsers = Users.builder()
                                                        .email(registerRequestDTO.getEmail())
                                                        .createdAt(LocalDateTime.now())
                                                        .passwordHash(passwordEncoder
                                                                        .encode(registerRequestDTO.getPassword()))
                                                        .build();
                                        return usersRepository.save(newUsers);

                                        // Users newUsers = new Users();
                                        // newUsers.setEmail(registerRequestDTO.getEmail());
                                        // newUsers.setPasswordHash(passwordEncoder.encode(registerRequestDTO.getPassword()));
                                        // newUsers.setCreatedAt(LocalDateTime.now());
                                        // return usersRepository.save(newUsers);
                                });
                UserAuthProvider provider = userAuthProviderRepository.findByUsersAndAuthProvider(users, "LOCAL")
                                .orElseGet(() -> {
                                        UserAuthProvider userAuthProvider = UserAuthProvider.builder()
                                                        .authProvider("LOCAL")
                                                        .displayName(registerRequestDTO.getDisplayName())
                                                        .users(users)
                                                        .build();
                                        // userAuthProvider.setUsers(users);
                                        // userAuthProvider.setDisplayName(registerRequestDTO.getDisplayName());
                                        // userAuthProvider.setAuthProvider("LOCAL");
                                        return userAuthProviderRepository.save(userAuthProvider);
                                });

                String workspaceCode = UUID.randomUUID().toString().substring(0, 8);
                WorkSpaces workSpaces = WorkSpaces.builder()
                                .name("New WorkSpaces")
                                .users(users)
                                .createdAt(LocalDateTime.now())
                                .workspaceCode(workspaceCode)
                                .build();
                // workSpaces.setName("New WorkSpaces");
                // workSpaces.setUsers(users);
                // workSpaces.setCreatedAt(LocalDateTime.now());
                workSpacesRepository.save(workSpaces);

                Roles userRole = rolesRepository.findByName("OWNER")
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Vai trò OWNER không tồn tại trong hệ thống"));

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

                String token = jwtUtil.generateToken(users.getId(), users.getEmail());

                UsersResponseDTO usersDTO = usersMapper.toDto(users);
                usersDTO.setDisplayName(provider.getDisplayName());
                return new LoginResponseDTO(usersDTO, token);
        }
}
