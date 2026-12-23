package com.edms.service;

import com.edms.model.Role;
import com.edms.model.User;
import com.edms.repository.RoleRepository;
import com.edms.repository.UserRepository;
import com.edms.utils.PasswordUtils;
import com.edms.utils.ValidationUtils;
import java.util.List;

/**
 * Phụ trách: Thành viên 1 (TV1) - Quản lý tài khoản và vai trò.
 */
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final ActivityLogService logService;

    public UserService(UserRepository userRepository, RoleRepository roleRepository, ActivityLogService logService) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.logService = logService;
    }

    public List<User> findAll() {
        return userRepository.findAll();
    }

    public List<Role> findAllRoles() {
        return roleRepository.findAll();
    }

    public User create(User user, String rawPassword) {
        validate(user, true);
        if (ValidationUtils.isBlank(rawPassword) || rawPassword.length() < 6) {
            throw new IllegalArgumentException("Mật khẩu phải có ít nhất 6 ký tự.");
        }
        if (userRepository.findByUsername(user.getUsername().trim()).isPresent()) {
            throw new IllegalArgumentException("Tên đăng nhập đã tồn tại.");
        }
        user.setUsername(user.getUsername().trim());
        user.setPasswordHash(PasswordUtils.hash(rawPassword));
        user.setStatus("ACTIVE");
        User saved = userRepository.save(user);
        logService.log("CREATE_USER", "USER", saved.getUserId(), "Tạo tài khoản " + saved.getUsername());
        return saved;
    }

    public boolean update(User user) {
        validate(user, false);
        boolean ok = userRepository.update(user);
        if (ok) {
            logService.log("UPDATE_USER", "USER", user.getUserId(), "Cập nhật tài khoản " + user.getUsername());
        }
        return ok;
    }

    public boolean toggleLock(int userId, boolean lock) {
        String newStatus = lock ? "LOCKED" : "ACTIVE";
        boolean ok = userRepository.updateStatus(userId, newStatus);
        if (ok) {
            logService.log(lock ? "LOCK_USER" : "UNLOCK_USER", "USER", userId,
                    (lock ? "Khóa" : "Mở khóa") + " tài khoản #" + userId);
        }
        return ok;
    }

    public boolean resetPassword(int userId, String newPassword) {
        if (ValidationUtils.isBlank(newPassword) || newPassword.length() < 6) {
            throw new IllegalArgumentException("Mật khẩu đặt lại phải có ít nhất 6 ký tự.");
        }
        boolean ok = userRepository.updatePassword(userId, PasswordUtils.hash(newPassword));
        if (ok) {
            logService.log("RESET_PASSWORD", "USER", userId, "Đặt lại mật khẩu tài khoản #" + userId);
        }
        return ok;
    }

    private void validate(User user, boolean isNew) {
        if (isNew && ValidationUtils.isBlank(user.getUsername())) {
            throw new IllegalArgumentException("Tên đăng nhập không được để trống.");
        }
        if (ValidationUtils.isBlank(user.getFullName())) {
            throw new IllegalArgumentException("Họ tên không được để trống.");
        }
        if (!ValidationUtils.isValidEmail(user.getEmail())) {
            throw new IllegalArgumentException("Email không hợp lệ.");
        }
        if (!ValidationUtils.isValidPhone(user.getPhone())) {
            throw new IllegalArgumentException("Số điện thoại không hợp lệ.");
        }
    }
}
