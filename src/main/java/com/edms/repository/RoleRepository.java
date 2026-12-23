package com.edms.repository;

import com.edms.model.Role;
import java.util.List;
import java.util.Optional;

/**
 * Phụ trách: Thành viên 1 (TV1)
 */
public interface RoleRepository {
    List<Role> findAll();
    Optional<Role> findById(int roleId);
    Optional<Role> findByName(String roleName);
}
