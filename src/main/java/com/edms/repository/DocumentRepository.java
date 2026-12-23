package com.edms.repository;

import com.edms.model.Document;
import com.edms.model.DocumentStatus;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Phụ trách: Thành viên 2 (TV2)
 */
public interface DocumentRepository {
    List<Document> findAll();
    Optional<Document> findById(int documentId);
    Optional<Document> findByCode(String documentCode);
    List<Document> search(String keyword, Integer categoryId, Integer departmentId,
                          DocumentStatus status, LocalDate fromDate, LocalDate toDate);
    Document save(Document document);
    boolean update(Document document);
    boolean updateStatus(int documentId, DocumentStatus status);
}
