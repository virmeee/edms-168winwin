package com.edms.repository;

import com.edms.model.User;
import java.util.List;
import java.util.Optional;

/**
 * Phụ trách: Thành viên 1 (TV1)
 */
public interface UserRepository {
    List<User> findAll();
    Optional<User> findById(int userId);
    Optional<User> findByUsername(String username);
    User save(User user);
    boolean update(User user);
    boolean updatePassword(int userId, String passwordHash);
    boolean updateStatus(int userId, String status);
    void updateLastLogin(int userId);
}
