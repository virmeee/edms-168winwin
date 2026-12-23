package com.edms.utils;

import com.edms.model.RoleType;
import com.edms.model.User;

/**
 * Lưu thông tin người dùng đang đăng nhập trong phiên làm việc hiện tại.
 */
public final class SessionManager {

    private static User currentUser;

    private SessionManager() {
    }

    public static void login(User user) {
        currentUser = user;
    }

    public static void logout() {
        currentUser = null;
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    public static boolean isLoggedIn() {
        return currentUser != null;
    }

    public static RoleType getCurrentRole() {
        if (currentUser == null || currentUser.getRoleName() == null) {
            return RoleType.VIEWER;
        }
        return RoleType.fromCode(currentUser.getRoleName());
    }

    public static boolean isAdmin() {
        return isLoggedIn() && getCurrentRole() == RoleType.ADMIN;
    }

    public static boolean isManager() {
        return isLoggedIn() && getCurrentRole() == RoleType.MANAGER;
    }

    public static boolean isEmployee() {
        return isLoggedIn() && getCurrentRole() == RoleType.EMPLOYEE;
    }

    public static boolean isViewer() {
        return isLoggedIn() && getCurrentRole() == RoleType.VIEWER;
    }
}
