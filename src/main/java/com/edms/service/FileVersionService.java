package com.edms.service;

import com.edms.model.Document;
import com.edms.model.DocumentFile;
import com.edms.model.DocumentVersion;
import com.edms.model.User;
import com.edms.repository.DocumentFileVersionRepository;
import com.edms.repository.DocumentRepository;
import com.edms.utils.FileUtils;
import com.edms.utils.SessionManager;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

/**
 * Phụ trách: Thành viên 3 (TV3) - Tải lên, tải xuống, mở tệp và quản lý phiên bản.
 */
public class FileVersionService {

    private final DocumentFileVersionRepository versionRepository;
    private final DocumentRepository documentRepository;
    private final PermissionService permissionService;
    private final ActivityLogService logService;

    public FileVersionService(DocumentFileVersionRepository versionRepository,
                              DocumentRepository documentRepository,
                              PermissionService permissionService,
                              ActivityLogService logService) {
        this.versionRepository = versionRepository;
        this.documentRepository = documentRepository;
        this.permissionService = permissionService;
        this.logService = logService;
    }

    public List<DocumentVersion> findVersions(int documentId) {
        return versionRepository.findVersionsByDocumentId(documentId);
    }

    public Optional<DocumentVersion> findLatestVersion(int documentId) {
        return versionRepository.findLatestVersion(documentId);
    }

    public DocumentVersion uploadNewVersion(int documentId, Path sourceFile, String changeNote) throws IOException {
        Document doc = documentRepository.findById(documentId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy tài liệu."));
        User current = SessionManager.getCurrentUser();
        if (current != null && !permissionService.canEdit(current, doc)) {
            throw new SecurityException("Bạn không có quyền tải tệp mới cho tài liệu này.");
        }

        int nextVer = versionRepository.getNextVersionNumber(documentId);
        FileUtils.StoredFileInfo info = FileUtils.storeFile(sourceFile, nextVer);

        DocumentFile file = new DocumentFile();
        file.setDocumentId(documentId);
        file.setFileName(info.originalFileName());
        file.setFilePath(info.relativePath());
        file.setFileType(info.fileType());
        file.setFileSize(info.fileSize());
        file.setFileHash(info.fileHash());

        int userId = current == null ? doc.getCreatedBy() : current.getUserId();
        String note = (changeNote == null || changeNote.isBlank())
                ? "Tải lên phiên bản v" + nextVer : changeNote.trim();
        DocumentVersion created = versionRepository.saveFileAndVersion(file, userId, note);

        logService.log("UPLOAD_VERSION", "DOCUMENT", documentId,
                "Tải lên phiên bản v" + created.getVersionNumber() + " (" + created.getFileName() + ") cho " + doc.getDocumentCode());
        return created;
    }

    public void downloadVersion(int documentId, DocumentVersion version, Path destination) throws IOException {
        Document doc = documentRepository.findById(documentId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy tài liệu."));
        User current = SessionManager.getCurrentUser();
        if (current != null && !permissionService.canDownload(current, doc)) {
            throw new SecurityException("Bạn không có quyền tải xuống tài liệu này.");
        }
        FileUtils.downloadFile(version.getFilePath(), destination);
        logService.log("DOWNLOAD", "DOCUMENT", documentId,
                "Tải xuống phiên bản v" + version.getVersionNumber() + " của " + doc.getDocumentCode());
    }

    public DocumentVersion restoreVersion(int documentId, int versionId) {
        Document doc = documentRepository.findById(documentId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy tài liệu."));
        User current = SessionManager.getCurrentUser();
        if (current != null && !permissionService.canEdit(current, doc)) {
            throw new SecurityException("Bạn không có quyền khôi phục phiên bản tài liệu này.");
        }
        DocumentVersion old = versionRepository.findVersionById(versionId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy phiên bản cần khôi phục."));

        DocumentFile file = new DocumentFile();
        file.setDocumentId(documentId);
        file.setFileName(old.getFileName());
        file.setFilePath(old.getFilePath());
        file.setFileType(old.getFileType());
        file.setFileSize(old.getFileSize());
        file.setFileHash(old.getFileHash());

        int userId = current == null ? doc.getCreatedBy() : current.getUserId();
        DocumentVersion restored = versionRepository.saveFileAndVersion(
                file, userId, "Khôi phục từ phiên bản v" + old.getVersionNumber());
        logService.log("RESTORE_VERSION", "DOCUMENT", documentId,
                "Khôi phục v" + old.getVersionNumber() + " thành v" + restored.getVersionNumber() + " cho " + doc.getDocumentCode());
        return restored;
    }
}
