package com.edms.repository.mock;

import com.edms.model.Document;
import com.edms.model.DocumentShare;
import com.edms.repository.DocumentShareRepository;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

public class MockDocumentShareRepository implements DocumentShareRepository {

    private final MockDatabase db = MockDatabase.getInstance();

    private DocumentShare enrich(DocumentShare s) {
        Document doc = db.getDocument(s.getDocumentId());
        if (doc != null) {
            s.setDocumentCode(doc.getDocumentCode());
            s.setDocumentTitle(doc.getTitle());
        }
        s.setSharedByName(db.getUserFullName(s.getSharedBy()));
        s.setSharedWithName(db.getUserFullName(s.getSharedWith()));
        return s;
    }

    @Override
    public List<DocumentShare> findAll() {
        return db.shares.stream()
                .map(this::enrich)
                .sorted(Comparator.comparing(DocumentShare::getCreatedAt,
                        Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();
    }

    @Override
    public List<DocumentShare> findByDocumentId(int documentId) {
        return db.shares.stream()
                .filter(s -> s.getDocumentId() == documentId)
                .map(this::enrich)
                .toList();
    }

    @Override
    public List<DocumentShare> findActiveSharesForUser(int documentId, int userId) {
        return db.shares.stream()
                .filter(s -> s.getDocumentId() == documentId && s.getSharedWith() == userId)
                .filter(s -> !s.isExpired())
                .map(this::enrich)
                .toList();
    }

    @Override
    public DocumentShare save(DocumentShare share) {
        share.setShareId(db.shareSeq.getAndIncrement());
        if (share.getCreatedAt() == null) {
            share.setCreatedAt(LocalDateTime.now());
        }
        db.shares.add(share);
        return enrich(share);
    }

    @Override
    public boolean deleteById(int shareId) {
        return db.shares.removeIf(s -> s.getShareId() == shareId);
    }
}
