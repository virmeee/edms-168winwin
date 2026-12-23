package com.edms.service;

import com.edms.model.DocumentShare;
import com.edms.model.User;
import com.edms.repository.DocumentShareRepository;
import com.edms.utils.SessionManager;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Phụ trách: Thành viên 4 (TV4) - Chia sẻ tài liệu.
 */
public class ShareService {

    private final DocumentShareRepository shareRepository;
    private final ActivityLogService logService;

    public ShareService(DocumentShareRepository shareRepository, ActivityLogService logService) {
        this.shareRepository = shareRepository;
        this.logService = logService;
    }

    public List<DocumentShare> findAll() {
        return shareRepository.findAll();
    }

    public DocumentShare share(int documentId, int sharedWithUserId, LocalDateTime expiresAt) {
        User current = SessionManager.getCurrentUser();
        if (current != null && current.getUserId() == sharedWithUserId) {
            throw new IllegalArgumentException("Không cần chia sẻ tài liệu cho chính bạn.");
        }
        DocumentShare share = new DocumentShare();
        share.setDocumentId(documentId);
        share.setSharedBy(current == null ? 1 : current.getUserId());
        share.setSharedWith(sharedWithUserId);
        share.setCreatedAt(LocalDateTime.now());
        share.setExpiresAt(expiresAt);
        DocumentShare saved = shareRepository.save(share);
        logService.log("SHARE", "DOCUMENT", documentId,
                "Chia sẻ tài liệu " + saved.getDocumentCode() + " cho " + saved.getSharedWithName());
        return saved;
    }

    public boolean revoke(int shareId) {
        boolean ok = shareRepository.deleteById(shareId);
        if (ok) {
            logService.log("REVOKE_SHARE", "SHARE", shareId, "Thu hồi lượt chia sẻ #" + shareId);
        }
        return ok;
    }
}
