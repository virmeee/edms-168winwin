package com.edms.repository.mock;

import com.edms.model.Approval;
import com.edms.model.Document;
import com.edms.repository.ApprovalRepository;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class MockApprovalRepository implements ApprovalRepository {

    private final MockDatabase db = MockDatabase.getInstance();

    private Approval enrich(Approval a) {
        Document doc = db.getDocument(a.getDocumentId());
        if (doc != null) {
            a.setDocumentCode(doc.getDocumentCode());
            a.setDocumentTitle(doc.getTitle());
        }
        a.setSubmittedByName(db.getUserFullName(a.getSubmittedBy()));
        a.setApprovedByName(db.getUserFullName(a.getApprovedBy()));
        return a;
    }

    @Override
    public List<Approval> findAll() {
        return db.approvals.stream()
                .map(this::enrich)
                .sorted(Comparator.comparing(Approval::getCreatedAt,
                        Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();
    }

    @Override
    public List<Approval> findByStatus(String status) {
        return findAll().stream()
                .filter(a -> a.getStatus().equalsIgnoreCase(status))
                .toList();
    }

    @Override
    public Optional<Approval> findById(int approvalId) {
        return db.approvals.stream()
                .filter(a -> a.getApprovalId() == approvalId)
                .map(this::enrich)
                .findFirst();
    }

    @Override
    public Approval save(Approval approval) {
        approval.setApprovalId(db.approvalSeq.getAndIncrement());
        if (approval.getCreatedAt() == null) {
            approval.setCreatedAt(LocalDateTime.now());
        }
        db.approvals.add(approval);
        return enrich(approval);
    }

    @Override
    public boolean update(Approval approval) {
        for (int i = 0; i < db.approvals.size(); i++) {
            if (db.approvals.get(i).getApprovalId() == approval.getApprovalId()) {
                db.approvals.set(i, approval);
                enrich(approval);
                return true;
            }
        }
        return false;
    }
}
