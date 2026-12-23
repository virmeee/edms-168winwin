package com.edms.service;

import com.edms.model.Document;
import com.edms.model.DocumentStatus;
import com.edms.model.User;
import com.edms.repository.DocumentRepository;
import com.edms.utils.SessionManager;
import com.edms.utils.ValidationUtils;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Phụ trách: Thành viên 2 (TV2) - Quản lý tài liệu điện tử.
 */
public class DocumentService {

    private final DocumentRepository documentRepository;
    private final PermissionService permissionService;
    private final ActivityLogService logService;

    public DocumentService(DocumentRepository documentRepository,
                           PermissionService permissionService,
                           ActivityLogService logService) {
        this.documentRepository = documentRepository;
        this.permissionService = permissionService;
        this.logService = logService;
    }

    public List<Document> findVisibleDocuments() {
        User current = SessionManager.getCurrentUser();
        return documentRepository.findAll().stream()
                .filter(d -> current == null || permissionService.canView(current, d))
                .toList();
    }

    public List<Document> findAll() {
        return documentRepository.findAll();
    }

    public Optional<Document> findById(int documentId) {
        return documentRepository.findById(documentId);
    }

    public List<Document> search(String keyword, Integer categoryId, Integer departmentId,
                                 DocumentStatus status, LocalDate fromDate, LocalDate toDate) {
        User current = SessionManager.getCurrentUser();
        return documentRepository.search(keyword, categoryId, departmentId, status, fromDate, toDate).stream()
                .filter(d -> current == null || permissionService.canView(current, d))
                .toList();
    }

    public Document create(Document doc) {
        validate(doc, true);
        if (documentRepository.findByCode(doc.getDocumentCode().trim()).isPresent()) {
            throw new IllegalArgumentException("Mã tài liệu \"" + doc.getDocumentCode() + "\" đã tồn tại.");
        }
        User current = SessionManager.getCurrentUser();
        if (current != null) {
            doc.setCreatedBy(current.getUserId());
            if (doc.getDepartmentId() == null) {
                doc.setDepartmentId(current.getDepartmentId());
            }
        }
        doc.setDocumentCode(doc.getDocumentCode().trim().toUpperCase());
        if (doc.getStatus() == null) {
            doc.setStatus(DocumentStatus.DRAFT);
        }
        Document saved = documentRepository.save(doc);
        logService.log("CREATE_DOCUMENT", "DOCUMENT", saved.getDocumentId(),
                "Thêm tài liệu " + saved.getDocumentCode() + " - " + saved.getTitle());
        return saved;
    }

    public boolean update(Document doc) {
        User current = SessionManager.getCurrentUser();
        if (current != null && !permissionService.canEdit(current, doc)) {
            throw new SecurityException("Bạn không có quyền chỉnh sửa tài liệu này.");
        }
        validate(doc, false);
        boolean ok = documentRepository.update(doc);
        if (ok) {
            logService.log("UPDATE_DOCUMENT", "DOCUMENT", doc.getDocumentId(),
                    "Cập nhật thông tin tài liệu " + doc.getDocumentCode());
        }
        return ok;
    }

    public boolean archive(int documentId) {
        Document doc = documentRepository.findById(documentId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy tài liệu."));
        User current = SessionManager.getCurrentUser();
        if (current != null && !permissionService.canManage(current, doc) && doc.getCreatedBy() != current.getUserId()) {
            throw new SecurityException("Bạn không có quyền ngừng sử dụng tài liệu này.");
        }
        boolean ok = documentRepository.updateStatus(documentId, DocumentStatus.ARCHIVED);
        if (ok) {
            logService.log("ARCHIVE_DOCUMENT", "DOCUMENT", documentId,
                    "Ngừng sử dụng tài liệu " + doc.getDocumentCode());
        }
        return ok;
    }

    public boolean updateStatus(int documentId, DocumentStatus status) {
        return documentRepository.updateStatus(documentId, status);
    }

    private void validate(Document doc, boolean isNew) {
        if (isNew && ValidationUtils.isBlank(doc.getDocumentCode())) {
            throw new IllegalArgumentException("Mã tài liệu không được để trống.");
        }
        if (ValidationUtils.isBlank(doc.getTitle())) {
            throw new IllegalArgumentException("Tiêu đề tài liệu không được để trống.");
        }
    }
}
