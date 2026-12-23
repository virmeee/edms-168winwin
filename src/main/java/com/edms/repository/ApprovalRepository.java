package com.edms.repository;

import com.edms.model.Approval;
import java.util.List;
import java.util.Optional;

/**
 * Phụ trách: Thành viên 5 (TV5)
 */
public interface ApprovalRepository {
    List<Approval> findAll();
    List<Approval> findByStatus(String status);
    Optional<Approval> findById(int approvalId);
    Approval save(Approval approval);
    boolean update(Approval approval);
}
