package com.edms.service;

import com.edms.model.Approval;
import com.edms.model.Document;
import com.edms.model.DocumentStatus;
import com.edms.model.User;
import com.edms.repository.ApprovalRepository;
import com.edms.repository.DocumentRepository;
import com.edms.utils.SessionManager;
import com.edms.utils.ValidationUtils;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Phụ trách: Thành viên 5 (TV5) - Quy trình phê duyệt tài liệu.
 */
public class ApprovalService {

    private final ApprovalRepository approvalRepository;
    private final DocumentRepository documentRepository;
    private final PermissionService permissionService;
    private final ActivityLogService logService;

    public ApprovalService(ApprovalRepository approvalRepository,
                           DocumentRepository documentRepository,
                           PermissionService permissionService,
                           ActivityLogService logService) {
        this.approvalRepository = approvalRepository;
        this.documentRepository = documentRepository;
        this.permissionService = permissionService;
        this.logService = logService;
    }

    public List<Approval> findAll() {
        return approvalRepository.findAll();
    }

    public List<Approval> findByStatus(String status) {
        if (status == null || status.isBlank() || "Tất cả".equalsIgnoreCase(status)) {
            return approvalRepository.findAll();
        }
        return approvalRepository.findByStatus(status);
    }

    public Approval submitForApproval(int documentId, String note) {
        Document doc = documentRepository.findById(documentId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy tài liệu."));
        if (doc.getStatus() == DocumentStatus.PENDING) {
            throw new IllegalStateException("Tài liệu đang ở trạng thái Chờ phê duyệt.");
        }
        if (doc.getStatus() == DocumentStatus.ARCHIVED) {
            throw new IllegalStateException("Không thể gửi duyệt tài liệu đã ngừng sử dụng.");
        }
        User current = SessionManager.getCurrentUser();
        Approval a = new Approval();
        a.setDocumentId(documentId);
        a.setSubmittedBy(current == null ? doc.getCreatedBy() : current.getUserId());
        a.setStatus("PENDING");
        a.setComments(ValidationUtils.isBlank(note) ? "Gửi yêu cầu phê duyệt." : note.trim());
        a.setCreatedAt(LocalDateTime.now());
        Approval saved = approvalRepository.save(a);
        documentRepository.updateStatus(documentId, DocumentStatus.PENDING);

        logService.log("SUBMIT_APPROVAL", "DOCUMENT", documentId,
                "Gửi duyệt tài liệu " + doc.getDocumentCode());
        return saved;
    }

    public void approve(int approvalId, String comment) {
        User current = SessionManager.getCurrentUser();
        if (current == null || !permissionService.canApprove(current)) {
            throw new SecurityException("Chỉ Quản trị viên hoặc Quản lý mới có quyền phê duyệt.");
        }
        Approval a = approvalRepository.findById(approvalId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy yêu cầu phê duyệt."));
        if (!"PENDING".equalsIgnoreCase(a.getStatus())) {
            throw new IllegalStateException("Yêu cầu này đã được xử lý trước đó.");
        }
        a.setStatus("APPROVED");
        a.setApprovedBy(current.getUserId());
        a.setApprovedAt(LocalDateTime.now());
        a.setComments(ValidationUtils.isBlank(comment) ? "Đã phê duyệt." : comment.trim());
        approvalRepository.update(a);
        documentRepository.updateStatus(a.getDocumentId(), DocumentStatus.APPROVED);

        logService.log("APPROVE", "DOCUMENT", a.getDocumentId(),
                "Phê duyệt tài liệu " + a.getDocumentCode());
    }

    public void reject(int approvalId, String reason) {
        User current = SessionManager.getCurrentUser();
        if (current == null || !permissionService.canApprove(current)) {
            throw new SecurityException("Chỉ Quản trị viên hoặc Quản lý mới có quyền từ chối duyệt.");
        }
        if (ValidationUtils.isBlank(reason)) {
            throw new IllegalArgumentException("Vui lòng nhập lý do từ chối phê duyệt.");
        }
        Approval a = approvalRepository.findById(approvalId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy yêu cầu phê duyệt."));
        if (!"PENDING".equalsIgnoreCase(a.getStatus())) {
            throw new IllegalStateException("Yêu cầu này đã được xử lý trước đó.");
        }
        a.setStatus("REJECTED");
        a.setApprovedBy(current.getUserId());
        a.setApprovedAt(LocalDateTime.now());
        a.setComments(reason.trim());
        approvalRepository.update(a);
        documentRepository.updateStatus(a.getDocumentId(), DocumentStatus.REJECTED);

        logService.log("REJECT", "DOCUMENT", a.getDocumentId(),
                "Từ chối tài liệu " + a.getDocumentCode() + ": " + reason.trim());
    }
}
