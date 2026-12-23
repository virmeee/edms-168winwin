package com.edms;

import com.edms.model.Approval;
import com.edms.model.DocumentStatus;
import com.edms.model.RoleType;
import com.edms.service.ServiceFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ApprovalServiceTest {

    private ServiceFactory sf;

    @BeforeEach
    void setUp() {
        ServiceFactory.resetForTest();
        sf = ServiceFactory.getInstance();
    }

    @Test
    void submitAndApproveFlow() {
        sf.authService.quickLogin(RoleType.EMPLOYEE);
        Approval pending = sf.approvalService.submitForApproval(9, "Xin duyệt đặc tả API");
        assertEquals("PENDING", pending.getStatus());
        assertEquals(DocumentStatus.PENDING, sf.documentService.findById(9).orElseThrow().getStatus());

        // Nhân viên không được tự phê duyệt
        assertThrows(SecurityException.class, () -> sf.approvalService.approve(pending.getApprovalId(), "Tự duyệt"));

        // Quản lý phê duyệt hợp lệ
        sf.authService.quickLogin(RoleType.MANAGER);
        sf.approvalService.approve(pending.getApprovalId(), "Đồng ý phê duyệt");
        assertEquals(DocumentStatus.APPROVED, sf.documentService.findById(9).orElseThrow().getStatus());
    }

    @Test
    void rejectRequiresReason() {
        sf.authService.quickLogin(RoleType.MANAGER);
        assertThrows(IllegalArgumentException.class, () -> sf.approvalService.reject(3, "   "));
    }
}
