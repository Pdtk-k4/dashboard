package com.example.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.example.backend.entity.Permissions;

public interface PermissionsRepository extends JpaRepository<Permissions, Long> {
  @Query("""
          SELECT CASE WHEN COUNT(p) > 0 THEN TRUE ELSE FALSE END
          FROM WorkspaceMembers wm
          JOIN wm.roles r
          JOIN r.rolePermissions rp
          JOIN rp.permissions p
          WHERE wm.users.id = :userId
            AND p.name = :permissionName
      """)
  boolean hasGlobalPermission(Long userId, String permissionName);

  @Query("""
          SELECT CASE WHEN COUNT(p) > 0 THEN TRUE ELSE FALSE END
          FROM WorkspaceMembers wm
          JOIN wm.roles r
          JOIN r.rolePermissions rp
          JOIN rp.permissions p
          WHERE wm.users.id = :userId
            AND wm.workspaces.id = :workspaceId
            AND p.name = :permissionName
      """)
  boolean hasPermission(Long userId, Long workspaceId, String permissionName);
}