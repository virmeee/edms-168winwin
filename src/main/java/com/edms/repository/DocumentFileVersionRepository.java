package com.edms.repository;

import com.edms.model.DocumentFile;
import com.edms.model.DocumentVersion;
import java.util.List;
import java.util.Optional;

/**
 * Phụ trách: Thành viên 3 (TV3)
 */
public interface DocumentFileVersionRepository {
    List<DocumentVersion> findVersionsByDocumentId(int documentId);
    Optional<DocumentVersion> findLatestVersion(int documentId);
    Optional<DocumentVersion> findVersionById(int versionId);
    DocumentVersion saveFileAndVersion(DocumentFile file, int updatedBy, String changeNote);
    int getNextVersionNumber(int documentId);
}
