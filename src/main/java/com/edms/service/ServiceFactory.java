package com.edms.service;

import com.edms.config.AppConfig;
import com.edms.config.DatabaseConnection;
import com.edms.repository.*;
import com.edms.repository.jdbc.JdbcDepartmentRepository;
import com.edms.repository.mock.*;

/**
 * Trung tâm khởi tạo Service & Repository.
 * HỖ TRỢ BẬT/TẮT MOCK HOẶC MYSQL ĐỘC LẬP CHO TỪNG MODULE trong config.properties.
 * Khi TV nào làm xong Jdbc<Module>Repository, chỉ cần đổi dòng tạo Repository của mình bên dưới!
 */
public final class ServiceFactory {

    private static ServiceFactory instance;

    public final ActivityLogRepository logRepository;
    public final RoleRepository roleRepository;
    public final DepartmentRepository departmentRepository;
    public final UserRepository userRepository;
    public final PermissionRepository permissionRepository;
    public final CategoryRepository categoryRepository;
    public final DocumentRepository documentRepository;
    public final DocumentFileVersionRepository versionRepository;
    public final DocumentShareRepository shareRepository;
    public final ApprovalRepository approvalRepository;

    public final ActivityLogService activityLogService;
    public final PermissionService permissionService;
    public final AuthService authService;
    public final UserService userService;
    public final DepartmentService departmentService;
    public final CategoryService categoryService;
    public final DocumentService documentService;
    public final FileVersionService fileVersionService;
    public final ShareService shareService;
    public final ApprovalService approvalService;
    public final ReportService reportService;

    private ServiceFactory() {
        // ---- TV5: Activity Log ----
        // TODO TV5: Khi xong JdbcActivityLogRepository thì đổi sang kiểm tra AppConfig.isMysqlMode("log")
        this.logRepository = new MockActivityLogRepository();

        // ---- TV1: Role, Department (MẪU ĐÃ CÓ JDBC), User, Permission ----
        // TODO TV1: Khi xong JdbcRoleRepository thì đổi sang kiểm tra AppConfig.isMysqlMode("role")
        this.roleRepository = new MockRoleRepository();

        if (AppConfig.isMysqlMode("department") && DatabaseConnection.testConnection()) {
            this.departmentRepository = new JdbcDepartmentRepository();
        } else {
            this.departmentRepository = new MockDepartmentRepository();
        }

        // TODO TV1: Khi xong JdbcUserRepository thì đổi sang kiểm tra AppConfig.isMysqlMode("user")
        this.userRepository = new MockUserRepository();

        // TODO TV1: Khi xong JdbcPermissionRepository thì đổi sang kiểm tra AppConfig.isMysqlMode("permission")
        this.permissionRepository = new MockPermissionRepository();

        // ---- TV2: Category & Document ----
        // TODO TV2: Khi xong JdbcCategoryRepository / JdbcDocumentRepository thì kiểm tra AppConfig.isMysqlMode("category"/"document")
        this.categoryRepository = new MockCategoryRepository();
        this.documentRepository = new MockDocumentRepository();

        // ---- TV3: File & Version ----
        // TODO TV3: Khi xong JdbcDocumentFileVersionRepository thì kiểm tra AppConfig.isMysqlMode("version")
        this.versionRepository = new MockDocumentFileVersionRepository();

        // ---- TV4: Document Share ----
        // TODO TV4: Khi xong JdbcDocumentShareRepository thì kiểm tra AppConfig.isMysqlMode("share")
        this.shareRepository = new MockDocumentShareRepository();

        // ---- TV5: Approval ----
        // TODO TV5: Khi xong JdbcApprovalRepository thì kiểm tra AppConfig.isMysqlMode("approval")
        this.approvalRepository = new MockApprovalRepository();

        // Khởi tạo tầng Service
        this.activityLogService = new ActivityLogService(logRepository);
        this.permissionService = new PermissionService(permissionRepository, shareRepository, activityLogService);
        this.authService = new AuthService(userRepository, activityLogService);
        this.userService = new UserService(userRepository, roleRepository, activityLogService);
        this.departmentService = new DepartmentService(departmentRepository, activityLogService);
        this.categoryService = new CategoryService(categoryRepository, activityLogService);
        this.documentService = new DocumentService(documentRepository, permissionService, activityLogService);
        this.fileVersionService = new FileVersionService(versionRepository, documentRepository, permissionService, activityLogService);
        this.shareService = new ShareService(shareRepository, activityLogService);
        this.approvalService = new ApprovalService(approvalRepository, documentRepository, permissionService, activityLogService);
        this.reportService = new ReportService(documentRepository, userRepository, categoryRepository);
    }

    public static synchronized ServiceFactory getInstance() {
        if (instance == null) {
            instance = new ServiceFactory();
        }
        return instance;
    }

    public static synchronized void resetForTest() {
        MockDatabase.resetForTest();
        instance = new ServiceFactory();
    }
}
