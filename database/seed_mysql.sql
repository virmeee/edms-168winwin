-- ==============================================================================
-- DỮ LIỆU MẪU TIẾNG VIỆT - EDMS 168winwin (MySQL / MariaDB XAMPP)
-- Mật khẩu mẫu cho tất cả tài khoản bên dưới cần được cập nhật bằng PasswordUtils.hash("123456")
-- hoặc dùng hàm đặt lại mật khẩu trong ứng dụng.
-- ==============================================================================

USE edms_168winwin;

INSERT INTO roles (role_id, role_name, description) VALUES
(1, 'ADMIN', 'Quản trị viên toàn hệ thống'),
(2, 'MANAGER', 'Quản lý tài liệu và phê duyệt trong phạm vi phụ trách'),
(3, 'EMPLOYEE', 'Nhân viên tạo, cập nhật và tra cứu tài liệu'),
(4, 'VIEWER', 'Người xem chỉ đọc hoặc tải tài liệu được cấp quyền');

INSERT INTO departments (department_id, department_name, manager_id, description, status) VALUES
(1, 'Phòng Kế toán', NULL, 'Quản lý chứng từ, báo cáo tài chính và hóa đơn', 'ACTIVE'),
(2, 'Phòng Nhân sự', NULL, 'Quản lý hồ sơ nhân viên, hợp đồng lao động', 'ACTIVE'),
(3, 'Phòng Pháp chế', NULL, 'Quản lý hợp đồng, quy chế và văn bản pháp lý', 'ACTIVE'),
(4, 'Phòng Kỹ thuật', NULL, 'Quản lý tài liệu kỹ thuật, thiết kế và quy trình', 'ACTIVE');

-- Lưu ý: password_hash đặt tạm placeholder; khi bật MYSQL cho module.user,
-- TV1 sẽ seed hash PBKDF2 thật bằng PasswordUtils.hash("123456")
INSERT INTO users (user_id, username, password_hash, full_name, email, phone, department_id, role_id, status) VALUES
(1, 'admin', 'DEMO_HASH_123456', 'Nguyễn Minh Anh', 'admin@168winwin.vn', '0901234567', 4, 1, 'ACTIVE'),
(2, 'manager', 'DEMO_HASH_123456', 'Trần Quốc Bảo', 'manager@168winwin.vn', '0912345678', 3, 2, 'ACTIVE'),
(3, 'employee', 'DEMO_HASH_123456', 'Lê Thị Thu Hà', 'employee@168winwin.vn', '0923456789', 1, 3, 'ACTIVE'),
(4, 'viewer', 'DEMO_HASH_123456', 'Phạm Đức Huy', 'viewer@168winwin.vn', '0934567890', 2, 4, 'ACTIVE'),
(5, 'hoangnam', 'DEMO_HASH_123456', 'Vũ Hoàng Nam', 'nam.vu@168winwin.vn', '0945678901', 4, 3, 'ACTIVE'),
(6, 'linhchi', 'DEMO_HASH_123456', 'Đặng Linh Chi', 'chi.dang@168winwin.vn', '0956789012', 2, 3, 'LOCKED');

UPDATE departments SET manager_id = 2 WHERE department_id IN (1, 3);
UPDATE departments SET manager_id = 1 WHERE department_id IN (2, 4);

-- Danh mục 2 cấp (Cha -> Con)
INSERT INTO categories (category_id, category_name, parent_id, description, created_by) VALUES
(1, 'Tài chính 2026', NULL, 'Nhóm tài liệu kế toán và báo cáo tài chính', 1),
(2, 'Pháp chế & Hợp đồng', NULL, 'Nhóm hợp đồng và văn bản pháp lý', 1),
(3, 'Nhân sự', NULL, 'Hồ sơ lao động, quyết định nhân sự', 1),
(4, 'Kỹ thuật', NULL, 'Tài liệu kỹ thuật và hướng dẫn nội bộ', 1),
(5, 'Hợp đồng kinh tế', 2, 'Hợp đồng dịch vụ, mua bán với đối tác', 2),
(6, 'Quyết định nội bộ', 2, 'Quyết định ban hành quy chế, chính sách', 2),
(7, 'Báo cáo quý', 1, 'Báo cáo tài chính theo quý', 3),
(8, 'Hồ sơ tuyển dụng', 3, 'Biểu mẫu và hồ sơ ứng viên', 3);

-- Tài liệu mẫu (10 tài liệu đủ 5 trạng thái)
INSERT INTO documents (document_id, document_code, title, description, category_id, department_id, created_by, status) VALUES
(1, 'HD-2026-001', 'Hợp đồng dịch vụ công nghệ TechVN', 'Hợp đồng cung cấp giải pháp phần mềm năm 2026', 5, 3, 2, 'APPROVED'),
(2, 'BC-2026-002', 'Báo cáo tài chính Quý 1/2026', 'Tổng hợp doanh thu, chi phí và lợi nhuận quý 1', 7, 1, 3, 'APPROVED'),
(3, 'QD-2026-003', 'Quyết định ban hành quy chế bảo mật', 'Quy định bảo mật tài liệu điện tử toàn công ty', 6, 3, 2, 'PENDING'),
(4, 'NS-2026-004', 'Kế hoạch tuyển dụng năm 2026', 'Chỉ tiêu nhân sự các phòng ban năm 2026', 8, 2, 3, 'PENDING'),
(5, 'KT-2026-005', 'Tài liệu hướng dẫn triển khai EDMS', 'Quy trình cài đặt, vận hành và sao lưu dữ liệu', 4, 4, 5, 'APPROVED'),
(6, 'HD-2026-006', 'Hợp đồng thuê văn phòng tầng 5', 'Hợp đồng thuê mặt bằng làm việc giai đoạn 2026-2028', 5, 3, 2, 'APPROVED'),
(7, 'BC-2026-007', 'Báo cáo kiểm toán nội bộ 2026', 'Đánh giá tuân thủ quy trình lưu trữ chứng từ', 7, 1, 3, 'REJECTED'),
(8, 'NS-2026-008', 'Mẫu đơn xin nghỉ phép chuẩn', 'Biểu mẫu áp dụng từ tháng 01/2026', 3, 2, 3, 'APPROVED'),
(9, 'KT-2026-009', 'Đặc tả API tích hợp cổng ký số', 'Bản nháp thiết kế kỹ thuật giai đoạn mở rộng', 4, 4, 5, 'DRAFT'),
(10, 'QD-2025-010', 'Quy chế làm việc từ xa 2025', 'Văn bản cũ đã hết hiệu lực áp dụng', 6, 3, 2, 'ARCHIVED');

INSERT INTO document_files (file_id, document_id, file_name, file_path, file_type, file_size, file_hash) VALUES
(1, 1, 'HD_TechVN_v1.pdf', 'storage/documents/v1_hd_techvn.pdf', 'PDF', 284500, 'e3b0c44298fc1c149afbf4c8996fb924'),
(2, 1, 'HD_TechVN_v2.pdf', 'storage/documents/v2_hd_techvn.pdf', 'PDF', 312400, '9f86d081884c7d659a2feaa0c55ad015'),
(3, 2, 'BCTC_Q1_2026.xlsx', 'storage/documents/v1_bctc_q1.xlsx', 'XLSX', 154200, 'a1b2c3d4e5f60718293a4b5c6d7e8f90'),
(4, 3, 'QD_BaoMat_2026.docx', 'storage/documents/v1_qd_baomat.docx', 'DOCX', 89300, 'b2c3d4e5f60718293a4b5c6d7e8f901a'),
(5, 4, 'KeHoach_TuyenDung_2026.pdf', 'storage/documents/v1_tuyendung.pdf', 'PDF', 201500, 'c3d4e5f60718293a4b5c6d7e8f901ab2'),
(6, 5, 'HuongDan_EDMS_v1.pdf', 'storage/documents/v1_edms_guide.pdf', 'PDF', 540200, 'd4e5f60718293a4b5c6d7e8f901ab2c3'),
(7, 6, 'HD_ThueVanPhong.pdf', 'storage/documents/v1_thue_vp.pdf', 'PDF', 318000, 'e5f60718293a4b5c6d7e8f901ab2c3d4'),
(8, 7, 'BC_KiemToan_2026.docx', 'storage/documents/v1_kiemtoan.docx', 'DOCX', 127600, 'f60718293a4b5c6d7e8f901ab2c3d4e5'),
(9, 8, 'Mau_NghiPhep_2026.docx', 'storage/documents/v1_nghiphep.docx', 'DOCX', 45200, '0718293a4b5c6d7e8f901ab2c3d4e5f6'),
(10, 9, 'DacTa_API_KySo.txt', 'storage/documents/v1_api_kyso.txt', 'TXT', 18400, '18293a4b5c6d7e8f901ab2c3d4e5f607');

INSERT INTO document_versions (version_id, document_id, version_number, file_id, updated_by, change_note) VALUES
(1, 1, 1, 1, 2, 'Tải lên bản dự thảo đầu tiên'),
(2, 1, 2, 2, 2, 'Cập nhật phụ lục giá sau khi đàm phán'),
(3, 2, 1, 3, 3, 'Hoàn tất số liệu quý 1'),
(4, 3, 1, 4, 2, 'Bản trình ký ban hành quy chế'),
(5, 4, 1, 5, 3, 'Trình kế hoạch tuyển dụng'),
(6, 5, 1, 6, 5, 'Phát hành hướng dẫn sử dụng EDMS'),
(7, 6, 1, 7, 2, 'Bản hợp đồng đã ký'),
(8, 7, 1, 8, 3, 'Nộp báo cáo kiểm toán'),
(9, 8, 1, 9, 3, 'Cập nhật mẫu đơn mới'),
(10, 9, 1, 10, 5, 'Khởi tạo bản nháp kỹ thuật');

INSERT INTO permissions (document_id, user_id, can_view, can_download, can_edit, can_manage) VALUES
(1, 3, 1, 1, 0, 0),
(1, 4, 1, 1, 0, 0),
(2, 4, 1, 0, 0, 0),
(5, 3, 1, 1, 1, 0),
(5, 4, 1, 1, 0, 0),
(8, 4, 1, 1, 0, 0);

INSERT INTO approvals (document_id, submitted_by, approved_by, status, comments, approved_at) VALUES
(1, 2, 1, 'APPROVED', 'Nội dung hợp đồng đầy đủ, đồng ý phê duyệt.', NOW()),
(2, 3, 2, 'APPROVED', 'Số liệu khớp sổ sách kế toán.', NOW()),
(3, 2, NULL, 'PENDING', 'Chờ ban quản trị xem xét quy chế bảo mật.', NULL),
(4, 3, NULL, 'PENDING', 'Xin phê duyệt chỉ tiêu tuyển dụng.', NULL),
(7, 3, 2, 'REJECTED', 'Thiếu phụ lục đối chiếu hóa đơn tháng 3, vui lòng bổ sung.', NOW());

INSERT INTO document_shares (document_id, shared_by, shared_with, expires_at) VALUES
(1, 2, 4, DATE_ADD(NOW(), INTERVAL 30 DAY)),
(5, 5, 4, DATE_ADD(NOW(), INTERVAL 14 DAY)),
(8, 3, 4, NULL);

INSERT INTO activity_logs (user_id, action, object_type, object_id, details) VALUES
(1, 'LOGIN', 'USER', 1, 'Quản trị viên đăng nhập hệ thống'),
(2, 'UPLOAD_VERSION', 'DOCUMENT', 1, 'Tải lên phiên bản v2 cho HD-2026-001'),
(2, 'APPROVE', 'DOCUMENT', 2, 'Phê duyệt báo cáo tài chính Quý 1/2026'),
(2, 'REJECT', 'DOCUMENT', 7, 'Từ chối BC-2026-007 do thiếu phụ lục'),
(2, 'SHARE', 'DOCUMENT', 1, 'Chia sẻ tài liệu HD-2026-001 cho Phạm Đức Huy');
