package com.edms.service;

import com.edms.model.RoleType;
import com.edms.model.User;
import com.edms.repository.UserRepository;
import com.edms.utils.PasswordUtils;
import com.edms.utils.SessionManager;
import com.edms.utils.ValidationUtils;
import java.util.Optional;

/**
 * Phụ trách: Thành viên 1 (TV1) - Đăng nhập, đăng xuất, đổi mật khẩu.
 */
public class AuthService {

    private final UserRepository userRepository;
    private final ActivityLogService logService;

    public AuthService(UserRepository userRepository, ActivityLogService logService) {
        this.userRepository = userRepository;
        this.logService = logService;
    }

    public User login(String username, String password) {
        if (ValidationUtils.isBlank(username) || ValidationUtils.isBlank(password)) {
            throw new IllegalArgumentException("Vui lòng nhập đầy đủ tên đăng nhập và mật khẩu.");
        }
        Optional<User> opt = userRepository.findByUsername(username.trim());
        if (opt.isEmpty()) {
            throw new IllegalArgumentException("Tên đăng nhập hoặc mật khẩu không chính xác.");
        }
        User user = opt.get();
        if (!user.isActive()) {
            throw new IllegalStateException("Tài khoản đã bị khóa. Vui lòng liên hệ Quản trị viên.");
        }
        if (!PasswordUtils.verify(password, user.getPasswordHash())) {
            throw new IllegalArgumentException("Tên đăng nhập hoặc mật khẩu không chính xác.");
        }
        userRepository.updateLastLogin(user.getUserId());
        SessionManager.login(user);
        logService.log("LOGIN", "USER", user.getUserId(),
                user.getFullName() + " đăng nhập hệ thống");
        return user;
    }

    public User quickLogin(RoleType roleType) {
        String demoUsername = switch (roleType) {
            case ADMIN -> "admin";
            case MANAGER -> "manager";
            case EMPLOYEE -> "employee";
            case VIEWER -> "viewer";
        };
        return login(demoUsername, "123456");
    }

    public void changePassword(String oldPassword, String newPassword, String confirmPassword) {
        User current = SessionManager.getCurrentUser();
        if (current == null) {
            throw new IllegalStateException("Bạn chưa đăng nhập.");
        }
        if (ValidationUtils.isBlank(oldPassword) || ValidationUtils.isBlank(newPassword)) {
            throw new IllegalArgumentException("Vui lòng nhập đầy đủ mật khẩu cũ và mật khẩu mới.");
        }
        if (!PasswordUtils.verify(oldPassword, current.getPasswordHash())) {
            throw new IllegalArgumentException("Mật khẩu hiện tại không đúng.");
        }
        if (newPassword.length() < 6) {
            throw new IllegalArgumentException("Mật khẩu mới phải có ít nhất 6 ký tự.");
        }
        if (!newPassword.equals(confirmPassword)) {
            throw new IllegalArgumentException("Xác nhận mật khẩu mới không khớp.");
        }
        String newHash = PasswordUtils.hash(newPassword);
        userRepository.updatePassword(current.getUserId(), newHash);
        current.setPasswordHash(newHash);
        logService.log("CHANGE_PASSWORD", "USER", current.getUserId(), "Đổi mật khẩu tài khoản");
    }

    public void logout() {
        User current = SessionManager.getCurrentUser();
        if (current != null) {
            logService.log("LOGOUT", "USER", current.getUserId(),
                    current.getFullName() + " đăng xuất");
        }
        SessionManager.logout();
    }
}
