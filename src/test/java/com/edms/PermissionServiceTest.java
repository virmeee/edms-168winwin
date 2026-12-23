package com.edms;

import com.edms.model.Document;
import com.edms.model.RoleType;
import com.edms.model.User;
import com.edms.service.ServiceFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class PermissionServiceTest {

    private ServiceFactory sf;

    @BeforeEach
    void setUp() {
        ServiceFactory.resetForTest();
        sf = ServiceFactory.getInstance();
    }

    @Test
    void adminHasFullAccess() {
        User admin = sf.authService.quickLogin(RoleType.ADMIN);
        Document doc = sf.documentService.findById(2).orElseThrow();
        assertTrue(sf.permissionService.canView(admin, doc));
        assertTrue(sf.permissionService.canDownload(admin, doc));
        assertTrue(sf.permissionService.canEdit(admin, doc));
        assertTrue(sf.permissionService.canManage(admin, doc));
        assertTrue(sf.permissionService.canApprove(admin));
    }

    @Test
    void viewerCannotApproveOrEditOtherDocument() {
        User viewer = sf.authService.quickLogin(RoleType.VIEWER);
        Document doc = sf.documentService.findById(2).orElseThrow();
        assertTrue(sf.permissionService.canView(viewer, doc));
        assertFalse(sf.permissionService.canDownload(viewer, doc));
        assertFalse(sf.permissionService.canEdit(viewer, doc));
        assertFalse(sf.permissionService.canApprove(viewer));
    }

    @Test
    void activeShareGrantsViewAndDownload() {
        User viewer = sf.userRepository.findByUsername("viewer").orElseThrow();
        Document doc = sf.documentService.findById(9).orElseThrow();
        assertFalse(sf.permissionService.canDownload(viewer, doc));

        sf.shareService.share(doc.getDocumentId(), viewer.getUserId(), LocalDateTime.now().plusDays(3));
        assertTrue(sf.permissionService.canView(viewer, doc));
        assertTrue(sf.permissionService.canDownload(viewer, doc));
    }
}
