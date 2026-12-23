package com.edms.service;

import com.edms.model.Document;
import com.edms.model.DocumentPermission;
import com.edms.model.RoleType;
import com.edms.model.User;
import com.edms.repository.DocumentShareRepository;
import com.edms.repository.PermissionRepository;
import java.util.List;
import java.util.Optional;

/**
 * Phụ trách: Thành viên 1 (TV1)
 * Phân quyền 3 tầng ở tầng nghiệp vụ (không chỉ ẩn nút trên UI):
 *  - Tầng 1: Vai trò mặc định (ADMIN, MANAGER, EMPLOYEE, VIEWER)
 *  - Tầng 2: Quyền ACL chi tiết trong bảng `permissions`
 *  - Tầng 3: Chia sẻ còn hạn trong bảng `document_shares` (tự động cấp Xem & Tải)
 */
public class PermissionService {

    private final PermissionRepository permissionRepository;
    private final DocumentShareRepository shareRepository;
    private final ActivityLogService logService;

    public PermissionService(PermissionRepository permissionRepository,
                             DocumentShareRepository shareRepository,
                             ActivityLogService logService) {
        this.permissionRepository = permissionRepository;
        this.shareRepository = shareRepository;
        this.logService = logService;
    }

    public boolean canView(User user, Document doc) {
        if (user == null || doc == null) {
            return false;
        }
        RoleType role = RoleType.fromCode(user.getRoleName());
        if (role == RoleType.ADMIN) {
            return true;
        }
        if (doc.getCreatedBy() == user.getUserId()) {
            return true;
        }
        if (role == RoleType.MANAGER && user.getDepartmentId() != null
                && user.getDepartmentId().equals(doc.getDepartmentId())) {
            return true;
        }
        Optional<DocumentPermission> acl = permissionRepository.findByDocumentAndUser(doc.getDocumentId(), user.getUserId());
        if (acl.isPresent() && acl.get().isCanView()) {
            return true;
        }
        if (!shareRepository.findActiveSharesForUser(doc.getDocumentId(), user.getUserId()).isEmpty()) {
            return true;
        }
        return role == RoleType.EMPLOYEE && doc.getDepartmentId() != null
                && doc.getDepartmentId().equals(user.getDepartmentId());
    }

    public boolean canDownload(User user, Document doc) {
        if (user == null || doc == null) {
            return false;
        }
        RoleType role = RoleType.fromCode(user.getRoleName());
        if (role == RoleType.ADMIN || doc.getCreatedBy() == user.getUserId()) {
            return true;
        }
        if (role == RoleType.MANAGER && user.getDepartmentId() != null
                && user.getDepartmentId().equals(doc.getDepartmentId())) {
            return true;
        }
        Optional<DocumentPermission> acl = permissionRepository.findByDocumentAndUser(doc.getDocumentId(), user.getUserId());
        if (acl.isPresent() && acl.get().isCanDownload()) {
            return true;
        }
        return !shareRepository.findActiveSharesForUser(doc.getDocumentId(), user.getUserId()).isEmpty();
    }

    public boolean canEdit(User user, Document doc) {
        if (user == null || doc == null) {
            return false;
        }
        RoleType role = RoleType.fromCode(user.getRoleName());
        if (role == RoleType.ADMIN || doc.getCreatedBy() == user.getUserId()) {
            return true;
        }
        if (role == RoleType.MANAGER && user.getDepartmentId() != null
                && user.getDepartmentId().equals(doc.getDepartmentId())) {
            return true;
        }
        Optional<DocumentPermission> acl = permissionRepository.findByDocumentAndUser(doc.getDocumentId(), user.getUserId());
        return acl.isPresent() && acl.get().isCanEdit();
    }

    public boolean canManage(User user, Document doc) {
        if (user == null || doc == null) {
            return false;
        }
        RoleType role = RoleType.fromCode(user.getRoleName());
        if (role == RoleType.ADMIN) {
            return true;
        }
        if (role == RoleType.MANAGER && user.getDepartmentId() != null
                && user.getDepartmentId().equals(doc.getDepartmentId())) {
            return true;
        }
        Optional<DocumentPermission> acl = permissionRepository.findByDocumentAndUser(doc.getDocumentId(), user.getUserId());
        return acl.isPresent() && acl.get().isCanManage();
    }

    public boolean canApprove(User user) {
        if (user == null) {
            return false;
        }
        RoleType role = RoleType.fromCode(user.getRoleName());
        return role == RoleType.ADMIN || role == RoleType.MANAGER;
    }

    public boolean canManageUsers(User user) {
        return user != null && RoleType.fromCode(user.getRoleName()) == RoleType.ADMIN;
    }

    public boolean canManageCategories(User user) {
        if (user == null) {
            return false;
        }
        RoleType role = RoleType.fromCode(user.getRoleName());
        return role == RoleType.ADMIN || role == RoleType.MANAGER;
    }

    public List<DocumentPermission> findByDocumentId(int documentId) {
        return permissionRepository.findByDocumentId(documentId);
    }

    public List<DocumentPermission> findAll() {
        return permissionRepository.findAll();
    }

    public DocumentPermission saveOrUpdate(DocumentPermission permission) {
        DocumentPermission saved = permissionRepository.saveOrUpdate(permission);
        logService.log("UPDATE_PERMISSION", "DOCUMENT", saved.getDocumentId(),
                "Cập nhật quyền cho " + saved.getUserFullName() + " trên " + saved.getDocumentCode());
        return saved;
    }

    public boolean delete(int permissionId) {
        boolean ok = permissionRepository.deleteById(permissionId);
        if (ok) {
            logService.log("REVOKE_PERMISSION", "PERMISSION", permissionId,
                    "Thu hồi quyền truy cập #" + permissionId);
        }
        return ok;
    }
}
