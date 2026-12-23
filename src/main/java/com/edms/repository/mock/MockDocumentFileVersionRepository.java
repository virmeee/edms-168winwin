package com.edms.repository.mock;

import com.edms.model.DocumentFile;
import com.edms.model.DocumentVersion;
import com.edms.repository.DocumentFileVersionRepository;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class MockDocumentFileVersionRepository implements DocumentFileVersionRepository {

    private final MockDatabase db = MockDatabase.getInstance();

    private DocumentVersion enrich(DocumentVersion v) {
        v.setUpdatedByName(db.getUserFullName(v.getUpdatedBy()));
        return v;
    }

    @Override
    public List<DocumentVersion> findVersionsByDocumentId(int documentId) {
        return db.versions.stream()
                .filter(v -> v.getDocumentId() == documentId)
                .map(this::enrich)
                .sorted(Comparator.comparingInt(DocumentVersion::getVersionNumber).reversed())
                .toList();
    }

    @Override
    public Optional<DocumentVersion> findLatestVersion(int documentId) {
        return db.versions.stream()
                .filter(v -> v.getDocumentId() == documentId)
                .map(this::enrich)
                .max(Comparator.comparingInt(DocumentVersion::getVersionNumber));
    }

    @Override
    public Optional<DocumentVersion> findVersionById(int versionId) {
        return db.versions.stream()
                .filter(v -> v.getVersionId() == versionId)
                .map(this::enrich)
                .findFirst();
    }

    @Override
    public DocumentVersion saveFileAndVersion(DocumentFile file, int updatedBy, String changeNote) {
        LocalDateTime now = LocalDateTime.now();
        file.setFileId(db.fileSeq.getAndIncrement());
        file.setUploadedAt(now);
        db.files.add(file);

        DocumentVersion v = new DocumentVersion();
        v.setVersionId(db.versionSeq.getAndIncrement());
        v.setDocumentId(file.getDocumentId());
        v.setVersionNumber(getNextVersionNumber(file.getDocumentId()));
        v.setFileId(file.getFileId());
        v.setFileName(file.getFileName());
        v.setFilePath(file.getFilePath());
        v.setFileType(file.getFileType());
        v.setFileSize(file.getFileSize());
        v.setFileHash(file.getFileHash());
        v.setUpdatedBy(updatedBy);
        v.setChangeNote(changeNote);
        v.setCreatedAt(now);
        db.versions.add(v);

        db.documents.stream()
                .filter(d -> d.getDocumentId() == file.getDocumentId())
                .findFirst()
                .ifPresent(d -> d.setUpdatedAt(now));

        return enrich(v);
    }

    @Override
    public int getNextVersionNumber(int documentId) {
        return db.versions.stream()
                .filter(v -> v.getDocumentId() == documentId)
                .mapToInt(DocumentVersion::getVersionNumber)
                .max()
                .orElse(0) + 1;
    }
}
