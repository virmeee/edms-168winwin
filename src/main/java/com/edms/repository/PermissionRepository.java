package com.edms.repository;

import com.edms.model.DocumentPermission;
import java.util.List;
import java.util.Optional;

/**
 * Phụ trách: Thành viên 1 (TV1)
 */
public interface PermissionRepository {
    List<DocumentPermission> findByDocumentId(int documentId);
    List<DocumentPermission> findAll();
    Optional<DocumentPermission> findByDocumentAndUser(int documentId, int userId);
    DocumentPermission saveOrUpdate(DocumentPermission permission);
    boolean deleteById(int permissionId);
}
