package com.edms.repository.mock;

import com.edms.model.*;
import com.edms.utils.PasswordUtils;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Kho dữ liệu giả lập (In-Memory) giúp toàn bộ giao diện chạy tương tác thật
 * ngay khi mở ứng dụng mà chưa cần cài hoặc bật MySQL.
 */
public final class MockDatabase {

    private static MockDatabase instance;

    public final List<Role> roles = new ArrayList<>();
    public final List<Department> departments = new ArrayList<>();
    public final List<User> users = new ArrayList<>();
    public final List<Category> categories = new ArrayList<>();
    public final List<Document> documents = new ArrayList<>();
    public final List<DocumentFile> files = new ArrayList<>();
    public final List<DocumentVersion> versions = new ArrayList<>();
    public final List<DocumentPermission> permissions = new ArrayList<>();
    public final List<Approval> approvals = new ArrayList<>();
    public final List<ActivityLog> logs = new ArrayList<>();
    public final List<DocumentShare> shares = new ArrayList<>();

    public final AtomicInteger departmentSeq = new AtomicInteger(1);
    public final AtomicInteger userSeq = new AtomicInteger(1);
    public final AtomicInteger categorySeq = new AtomicInteger(1);
    public final AtomicInteger documentSeq = new AtomicInteger(1);
    public final AtomicInteger fileSeq = new AtomicInteger(1);
    public final AtomicInteger versionSeq = new AtomicInteger(1);
    public final AtomicInteger permissionSeq = new AtomicInteger(1);
    public final AtomicInteger approvalSeq = new AtomicInteger(1);
    public final AtomicInteger logSeq = new AtomicInteger(1);
    public final AtomicInteger shareSeq = new AtomicInteger(1);

    private MockDatabase() {
        seed();
    }

    public static synchronized MockDatabase getInstance() {
        if (instance == null) {
            instance = new MockDatabase();
        }
        return instance;
    }

    public static synchronized void resetForTest() {
        instance = new MockDatabase();
    }

    private void seed() {
        String demoHash = PasswordUtils.hash("123456");
        LocalDateTime now = LocalDateTime.now();

        // 1. Roles
        roles.add(new Role(1, "ADMIN", "Quản trị viên toàn hệ thống"));
        roles.add(new Role(2, "MANAGER", "Quản lý tài liệu và phê duyệt trong phạm vi phụ trách"));
        roles.add(new Role(3, "EMPLOYEE", "Nhân viên tạo, cập nhật và tra cứu tài liệu"));
        roles.add(new Role(4, "VIEWER", "Người xem chỉ đọc hoặc tải tài liệu được cấp quyền"));

        // 2. Departments
        departments.add(new Department(departmentSeq.getAndIncrement(), "Phòng Kế toán", 2,
                "Quản lý chứng từ, báo cáo tài chính và hóa đơn", "ACTIVE"));
        departments.add(new Department(departmentSeq.getAndIncrement(), "Phòng Nhân sự", 1,
                "Quản lý hồ sơ nhân viên, hợp đồng lao động", "ACTIVE"));
        departments.add(new Department(departmentSeq.getAndIncrement(), "Phòng Pháp chế", 2,
                "Quản lý hợp đồng, quy chế và văn bản pháp lý", "ACTIVE"));
        departments.add(new Department(departmentSeq.getAndIncrement(), "Phòng Kỹ thuật", 1,
                "Quản lý tài liệu kỹ thuật, thiết kế và quy trình", "ACTIVE"));

        // 3. Users (mật khẩu mẫu: 123456)
        addUser("admin", demoHash, "Nguyễn Minh Anh", "admin@168winwin.vn", "0901234567", 4, 1, "ACTIVE", now.minusMinutes(15));
        addUser("manager", demoHash, "Trần Quốc Bảo", "manager@168winwin.vn", "0912345678", 3, 2, "ACTIVE", now.minusHours(2));
        addUser("employee", demoHash, "Lê Thị Thu Hà", "employee@168winwin.vn", "0923456789", 1, 3, "ACTIVE", now.minusHours(5));
        addUser("viewer", demoHash, "Phạm Đức Huy", "viewer@168winwin.vn", "0934567890", 2, 4, "ACTIVE", now.minusDays(1));
        addUser("hoangnam", demoHash, "Vũ Hoàng Nam", "nam.vu@168winwin.vn", "0945678901", 4, 3, "ACTIVE", now.minusDays(2));
        addUser("linhchi", demoHash, "Đặng Linh Chi", "chi.dang@168winwin.vn", "0956789012", 2, 3, "LOCKED", now.minusDays(10));

        // 4. Categories (2 cấp)
        addCategory("Tài chính 2026", null, "Nhóm tài liệu kế toán và báo cáo tài chính", 1, now.minusDays(30));
        addCategory("Pháp chế & Hợp đồng", null, "Nhóm hợp đồng và văn bản pháp lý", 1, now.minusDays(30));
        addCategory("Nhân sự", null, "Hồ sơ lao động, quyết định nhân sự", 1, now.minusDays(28));
        addCategory("Kỹ thuật", null, "Tài liệu kỹ thuật và hướng dẫn nội bộ", 1, now.minusDays(25));
        addCategory("Hợp đồng kinh tế", 2, "Hợp đồng dịch vụ, mua bán với đối tác", 2, now.minusDays(20));
        addCategory("Quyết định nội bộ", 2, "Quyết định ban hành quy chế, chính sách", 2, now.minusDays(19));
        addCategory("Báo cáo quý", 1, "Báo cáo tài chính theo quý", 3, now.minusDays(18));
        addCategory("Hồ sơ tuyển dụng", 3, "Biểu mẫu và hồ sơ ứng viên", 3, now.minusDays(15));

        // 5. Documents + Files + Versions
        addDoc("HD-2026-001", "Hợp đồng dịch vụ công nghệ TechVN",
                "Hợp đồng cung cấp giải pháp phần mềm năm 2026", 5, 3, 2, DocumentStatus.APPROVED,
                now.minusDays(14), now.minusDays(2), "HD_TechVN_v2.pdf", "PDF", 312_400);
        // Thêm phiên bản v1 cũ cho HD-2026-001
        addExtraVersion(1, 1, "HD_TechVN_v1.pdf", "PDF", 284_500, 2, "Tải lên bản dự thảo đầu tiên", now.minusDays(14));

        addDoc("BC-2026-002", "Báo cáo tài chính Quý 1/2026",
                "Tổng hợp doanh thu, chi phí và lợi nhuận quý 1", 7, 1, 3, DocumentStatus.APPROVED,
                now.minusDays(12), now.minusDays(3), "BCTC_Q1_2026.xlsx", "XLSX", 154_200);
        addDoc("QD-2026-003", "Quyết định ban hành quy chế bảo mật",
                "Quy định bảo mật tài liệu điện tử toàn công ty", 6, 3, 2, DocumentStatus.PENDING,
                now.minusDays(5), now.minusDays(1), "QD_BaoMat_2026.docx", "DOCX", 89_300);
        addDoc("NS-2026-004", "Kế hoạch tuyển dụng năm 2026",
                "Chỉ tiêu nhân sự các phòng ban năm 2026", 8, 2, 3, DocumentStatus.PENDING,
                now.minusDays(4), now.minusDays(1), "KeHoach_TuyenDung_2026.pdf", "PDF", 201_500);
        addDoc("KT-2026-005", "Tài liệu hướng dẫn triển khai EDMS",
                "Quy trình cài đặt, vận hành và sao lưu dữ liệu", 4, 4, 5, DocumentStatus.APPROVED,
                now.minusDays(10), now.minusDays(4), "HuongDan_EDMS_v1.pdf", "PDF", 540_200);
        addDoc("HD-2026-006", "Hợp đồng thuê văn phòng tầng 5",
                "Hợp đồng thuê mặt bằng làm việc giai đoạn 2026-2028", 5, 3, 2, DocumentStatus.APPROVED,
                now.minusDays(9), now.minusDays(5), "HD_ThueVanPhong.pdf", "PDF", 318_000);
        addDoc("BC-2026-007", "Báo cáo kiểm toán nội bộ 2026",
                "Đánh giá tuân thủ quy trình lưu trữ chứng từ", 7, 1, 3, DocumentStatus.REJECTED,
                now.minusDays(8), now.minusDays(2), "BC_KiemToan_2026.docx", "DOCX", 127_600);
        addDoc("NS-2026-008", "Mẫu đơn xin nghỉ phép chuẩn",
                "Biểu mẫu áp dụng từ tháng 01/2026", 3, 2, 3, DocumentStatus.APPROVED,
                now.minusDays(20), now.minusDays(6), "Mau_NghiPhep_2026.docx", "DOCX", 45_200);
        addDoc("KT-2026-009", "Đặc tả API tích hợp cổng ký số",
                "Bản nháp thiết kế kỹ thuật giai đoạn mở rộng", 4, 4, 5, DocumentStatus.DRAFT,
                now.minusDays(3), now.minusDays(1), "DacTa_API_KySo.txt", "TXT", 18_400);
        addDoc("QD-2025-010", "Quy chế làm việc từ xa 2025",
                "Văn bản cũ đã hết hiệu lực áp dụng", 6, 3, 2, DocumentStatus.ARCHIVED,
                now.minusDays(90), now.minusDays(30), "QuyChe_WFH_2025.pdf", "PDF", 192_000);

        // 6. Permissions (ACL theo tài liệu - người dùng)
        addPermission(1, 3, true, true, false, false);
        addPermission(1, 4, true, true, false, false);
        addPermission(2, 4, true, false, false, false);
        addPermission(5, 3, true, true, true, false);
        addPermission(5, 4, true, true, false, false);
        addPermission(8, 4, true, true, false, false);

        // 7. Approvals
        addApproval(1, 2, 1, "APPROVED", "Nội dung hợp đồng đầy đủ, đồng ý phê duyệt.", now.minusDays(3), now.minusDays(2));
        addApproval(2, 3, 2, "APPROVED", "Số liệu khớp sổ sách kế toán.", now.minusDays(4), now.minusDays(3));
        addApproval(3, 2, null, "PENDING", "Chờ ban quản trị xem xét quy chế bảo mật.", now.minusDays(1), null);
        addApproval(4, 3, null, "PENDING", "Xin phê duyệt chỉ tiêu tuyển dụng.", now.minusDays(1), null);
        addApproval(7, 3, 2, "REJECTED", "Thiếu phụ lục đối chiếu hóa đơn tháng 3, vui lòng bổ sung.", now.minusDays(3), now.minusDays(2));

        // 8. Shares
        addShare(1, 2, 4, now.minusDays(2), now.plusDays(30));
        addShare(5, 5, 4, now.minusDays(1), now.plusDays(14));
        addShare(8, 3, 4, now.minusDays(5), null);

        // 9. Activity Logs
        addLog(1, "LOGIN", "USER", 1, "Quản trị viên đăng nhập hệ thống", now.minusMinutes(15));
        addLog(2, "UPLOAD_VERSION", "DOCUMENT", 1, "Tải lên phiên bản v2 cho HD-2026-001", now.minusDays(2));
        addLog(2, "APPROVE", "DOCUMENT", 2, "Phê duyệt báo cáo tài chính Quý 1/2026", now.minusDays(3));
        addLog(2, "REJECT", "DOCUMENT", 7, "Từ chối BC-2026-007 do thiếu phụ lục", now.minusDays(2));
        addLog(2, "SHARE", "DOCUMENT", 1, "Chia sẻ tài liệu HD-2026-001 cho Phạm Đức Huy", now.minusDays(2));
    }

    private void addUser(String username, String hash, String fullName, String email, String phone,
                         Integer deptId, int roleId, String status, LocalDateTime lastLogin) {
        User u = new User();
        u.setUserId(userSeq.getAndIncrement());
        u.setUsername(username);
        u.setPasswordHash(hash);
        u.setFullName(fullName);
        u.setEmail(email);
        u.setPhone(phone);
        u.setDepartmentId(deptId);
        u.setRoleId(roleId);
        u.setStatus(status);
        u.setLastLoginAt(lastLogin);
        users.add(u);
    }

    private void addCategory(String name, Integer parentId, String desc, Integer createdBy, LocalDateTime createdAt) {
        Category c = new Category();
        c.setCategoryId(categorySeq.getAndIncrement());
        c.setCategoryName(name);
        c.setParentId(parentId);
        c.setDescription(desc);
        c.setCreatedBy(createdBy);
        c.setCreatedAt(createdAt);
        categories.add(c);
    }

    private void addDoc(String code, String title, String desc, Integer catId, Integer deptId,
                        int createdBy, DocumentStatus status, LocalDateTime createdAt, LocalDateTime updatedAt,
                        String fileName, String fileType, long fileSize) {
        int docId = documentSeq.getAndIncrement();
        Document d = new Document();
        d.setDocumentId(docId);
        d.setDocumentCode(code);
        d.setTitle(title);
        d.setDescription(desc);
        d.setCategoryId(catId);
        d.setDepartmentId(deptId);
        d.setCreatedBy(createdBy);
        d.setStatus(status);
        d.setCreatedAt(createdAt);
        d.setUpdatedAt(updatedAt);
        documents.add(d);

        int verNum = "HD-2026-001".equals(code) ? 2 : 1;
        String note = verNum == 2 ? "Cập nhật phụ lục giá sau khi đàm phán" : "Tải lên phiên bản đầu tiên";
        addExtraVersion(docId, verNum, fileName, fileType, fileSize, createdBy, note, updatedAt);
    }

    private void addExtraVersion(int docId, int versionNumber, String fileName, String fileType,
                                 long fileSize, int updatedBy, String note, LocalDateTime at) {
        DocumentFile f = new DocumentFile();
        f.setFileId(fileSeq.getAndIncrement());
        f.setDocumentId(docId);
        f.setFileName(fileName);
        f.setFilePath("storage/documents/v" + versionNumber + "_" + fileName.toLowerCase());
        f.setFileType(fileType);
        f.setFileSize(fileSize);
        f.setFileHash("mockhash_" + docId + "_v" + versionNumber);
        f.setUploadedAt(at);
        files.add(f);

        DocumentVersion v = new DocumentVersion();
        v.setVersionId(versionSeq.getAndIncrement());
        v.setDocumentId(docId);
        v.setVersionNumber(versionNumber);
        v.setFileId(f.getFileId());
        v.setFileName(f.getFileName());
        v.setFilePath(f.getFilePath());
        v.setFileType(f.getFileType());
        v.setFileSize(f.getFileSize());
        v.setFileHash(f.getFileHash());
        v.setUpdatedBy(updatedBy);
        v.setChangeNote(note);
        v.setCreatedAt(at);
        versions.add(v);
    }

    private void addPermission(int docId, int userId, boolean view, boolean dl, boolean edit, boolean manage) {
        DocumentPermission p = new DocumentPermission();
        p.setPermissionId(permissionSeq.getAndIncrement());
        p.setDocumentId(docId);
        p.setUserId(userId);
        p.setCanView(view);
        p.setCanDownload(dl);
        p.setCanEdit(edit);
        p.setCanManage(manage);
        permissions.add(p);
    }

    private void addApproval(int docId, int submittedBy, Integer approvedBy, String status,
                             String comments, LocalDateTime createdAt, LocalDateTime approvedAt) {
        Approval a = new Approval();
        a.setApprovalId(approvalSeq.getAndIncrement());
        a.setDocumentId(docId);
        a.setSubmittedBy(submittedBy);
        a.setApprovedBy(approvedBy);
        a.setStatus(status);
        a.setComments(comments);
        a.setCreatedAt(createdAt);
        a.setApprovedAt(approvedAt);
        approvals.add(a);
    }

    private void addShare(int docId, int sharedBy, int sharedWith, LocalDateTime createdAt, LocalDateTime expiresAt) {
        DocumentShare s = new DocumentShare();
        s.setShareId(shareSeq.getAndIncrement());
        s.setDocumentId(docId);
        s.setSharedBy(sharedBy);
        s.setSharedWith(sharedWith);
        s.setCreatedAt(createdAt);
        s.setExpiresAt(expiresAt);
        shares.add(s);
    }

    private void addLog(Integer userId, String action, String objType, Integer objId, String details, LocalDateTime at) {
        ActivityLog l = new ActivityLog();
        l.setLogId(logSeq.getAndIncrement());
        l.setUserId(userId);
        l.setAction(action);
        l.setObjectType(objType);
        l.setObjectId(objId);
        l.setDetails(details);
        l.setCreatedAt(at);
        logs.add(l);
    }

    public String getUserFullName(Integer userId) {
        if (userId == null) {
            return "—";
        }
        return users.stream()
                .filter(u -> u.getUserId() == userId)
                .map(User::getFullName)
                .findFirst()
                .orElse("Người dùng #" + userId);
    }

    public String getRoleCode(int roleId) {
        return roles.stream()
                .filter(r -> r.getRoleId() == roleId)
                .map(Role::getRoleName)
                .findFirst()
                .orElse("VIEWER");
    }

    public String getDepartmentName(Integer deptId) {
        if (deptId == null) {
            return "—";
        }
        return departments.stream()
                .filter(d -> d.getDepartmentId() == deptId)
                .map(Department::getDepartmentName)
                .findFirst()
                .orElse("—");
    }

    public String getCategoryName(Integer catId) {
        if (catId == null) {
            return "Chưa phân loại";
        }
        return categories.stream()
                .filter(c -> c.getCategoryId() == catId)
                .map(Category::getCategoryName)
                .findFirst()
                .orElse("Chưa phân loại");
    }

    public Document getDocument(int docId) {
        return documents.stream()
                .filter(d -> d.getDocumentId() == docId)
                .findFirst()
                .orElse(null);
    }
}
