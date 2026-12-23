package com.edms.repository.mock;

import com.edms.model.Document;
import com.edms.model.DocumentStatus;
import com.edms.model.DocumentVersion;
import com.edms.repository.DocumentRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class MockDocumentRepository implements DocumentRepository {

    private final MockDatabase db = MockDatabase.getInstance();

    private Document enrich(Document d) {
        d.setCategoryName(db.getCategoryName(d.getCategoryId()));
        d.setDepartmentName(db.getDepartmentName(d.getDepartmentId()));
        d.setCreatedByName(db.getUserFullName(d.getCreatedBy()));
        db.versions.stream()
                .filter(v -> v.getDocumentId() == d.getDocumentId())
                .max(Comparator.comparingInt(DocumentVersion::getVersionNumber))
                .ifPresent(v -> {
                    d.setLatestFileType(v.getFileType());
                    d.setLatestFileSize(v.getFileSize());
                    d.setLatestVersionNumber(v.getVersionNumber());
                });
        return d;
    }

    @Override
    public List<Document> findAll() {
        return db.documents.stream()
                .map(this::enrich)
                .sorted(Comparator.comparing(Document::getUpdatedAt,
                        Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();
    }

    @Override
    public Optional<Document> findById(int documentId) {
        return db.documents.stream()
                .filter(d -> d.getDocumentId() == documentId)
                .map(this::enrich)
                .findFirst();
    }

    @Override
    public Optional<Document> findByCode(String documentCode) {
        return db.documents.stream()
                .filter(d -> d.getDocumentCode().equalsIgnoreCase(documentCode))
                .map(this::enrich)
                .findFirst();
    }

    @Override
    public List<Document> search(String keyword, Integer categoryId, Integer departmentId,
                                 DocumentStatus status, LocalDate fromDate, LocalDate toDate) {
        String kw = keyword == null ? "" : keyword.trim().toLowerCase(Locale.ROOT);
        return findAll().stream().filter(d -> {
            if (!kw.isEmpty()) {
                boolean match = contains(d.getDocumentCode(), kw)
                        || contains(d.getTitle(), kw)
                        || contains(d.getDescription(), kw)
                        || contains(d.getCreatedByName(), kw)
                        || contains(d.getCategoryName(), kw);
                if (!match) {
                    return false;
                }
            }
            if (categoryId != null) {
                boolean direct = categoryId.equals(d.getCategoryId());
                boolean inChild = db.categories.stream()
                        .anyMatch(c -> categoryId.equals(c.getParentId()) && c.getCategoryId() == (d.getCategoryId() == null ? -1 : d.getCategoryId()));
                if (!direct && !inChild) {
                    return false;
                }
            }
            if (departmentId != null && !departmentId.equals(d.getDepartmentId())) {
                return false;
            }
            if (status != null && d.getStatus() != status) {
                return false;
            }
            if (fromDate != null && d.getCreatedAt() != null && d.getCreatedAt().toLocalDate().isBefore(fromDate)) {
                return false;
            }
            if (toDate != null && d.getCreatedAt() != null && d.getCreatedAt().toLocalDate().isAfter(toDate)) {
                return false;
            }
            return true;
        }).toList();
    }

    private boolean contains(String field, String kw) {
        return field != null && field.toLowerCase(Locale.ROOT).contains(kw);
    }

    @Override
    public Document save(Document document) {
        document.setDocumentId(db.documentSeq.getAndIncrement());
        LocalDateTime now = LocalDateTime.now();
        document.setCreatedAt(now);
        document.setUpdatedAt(now);
        if (document.getStatus() == null) {
            document.setStatus(DocumentStatus.DRAFT);
        }
        db.documents.add(document);
        return enrich(document);
    }

    @Override
    public boolean update(Document document) {
        for (int i = 0; i < db.documents.size(); i++) {
            if (db.documents.get(i).getDocumentId() == document.getDocumentId()) {
                document.setUpdatedAt(LocalDateTime.now());
                db.documents.set(i, document);
                enrich(document);
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean updateStatus(int documentId, DocumentStatus status) {
        return findById(documentId).map(d -> {
            d.setStatus(status);
            d.setUpdatedAt(LocalDateTime.now());
            return true;
        }).orElse(false);
    }
}
