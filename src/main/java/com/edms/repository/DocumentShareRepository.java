package com.edms.repository;

import com.edms.model.DocumentShare;
import java.util.List;

/**
 * Phụ trách: Thành viên 4 (TV4)
 */
public interface DocumentShareRepository {
    List<DocumentShare> findAll();
    List<DocumentShare> findByDocumentId(int documentId);
    List<DocumentShare> findActiveSharesForUser(int documentId, int userId);
    DocumentShare save(DocumentShare share);
    boolean deleteById(int shareId);
}
