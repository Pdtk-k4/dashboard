package com.example.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.backend.entity.RolePermissions;

public interface RolePermissionsRepository extends JpaRepository<RolePermissions, Long> {

}
