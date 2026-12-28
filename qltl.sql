-- ==============================================================================
-- HỆ THỐNG QUẢN LÝ TÀI LIỆU ĐIỆN TỬ (QLTL - EDMS 168winwin)
-- Chạy 1 lần trong phpMyAdmin (tab SQL) hoặc lệnh mysql -u root < qltl.sql
-- Đủ 11 bảng Việt hóa không dấu, xử lý khóa ngoại vòng tròn taikhoan <-> phongban
-- Mật khẩu mẫu cho tất cả tài khoản: 123456 (SHA-256 của salt + mật khẩu)
-- ==============================================================================

CREATE DATABASE IF NOT EXISTS qltl
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE qltl;

-- 1. Bảng vai trò
CREATE TABLE IF NOT EXISTS vaitro (
    ma_vai_tro  INT AUTO_INCREMENT PRIMARY KEY,
    ten_vai_tro VARCHAR(50)  NOT NULL UNIQUE,
    mo_ta       VARCHAR(255) NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 2. Bảng phòng ban (tạo trước chưa gắn khóa ngoại ma_truong_phong)
CREATE TABLE IF NOT EXISTS phongban (
    ma_pb           INT AUTO_INCREMENT PRIMARY KEY,
    ten_pb          VARCHAR(100) NOT NULL UNIQUE,
    ma_truong_phong INT          NULL,
    mo_ta           VARCHAR(255) NULL,
    trang_thai      VARCHAR(30)  NOT NULL DEFAULT 'HOAT_DONG'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 3. Bảng tài khoản (tách riêng salt và mat_khau SHA-256 hex 64 ký tự)
CREATE TABLE IF NOT EXISTS taikhoan (
    ma_tk          INT AUTO_INCREMENT PRIMARY KEY,
    ten_dn         VARCHAR(50)  NOT NULL UNIQUE,
    salt           VARCHAR(32)  NOT NULL,
    mat_khau       CHAR(64)     NOT NULL,
    ho_ten         VARCHAR(120) NOT NULL,
    email          VARCHAR(120) NOT NULL UNIQUE,
    so_dt          VARCHAR(20)  NULL,
    ma_pb          INT          NULL,
    ma_vai_tro     INT          NOT NULL,
    trang_thai     VARCHAR(30)  NOT NULL DEFAULT 'HOAT_DONG',
    dang_nhap_cuoi DATETIME     NULL,
    CONSTRAINT fk_taikhoan_phongban FOREIGN KEY (ma_pb)
        REFERENCES phongban(ma_pb) ON DELETE SET NULL,
    CONSTRAINT fk_taikhoan_vaitro FOREIGN KEY (ma_vai_tro)
        REFERENCES vaitro(ma_vai_tro) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Gắn khóa ngoại trưởng phòng sau khi bảng taikhoan đã tồn tại
ALTER TABLE phongban
    ADD CONSTRAINT fk_phongban_truong_phong FOREIGN KEY (ma_truong_phong)
        REFERENCES taikhoan(ma_tk) ON DELETE SET NULL;

-- 4. Bảng danh mục tài liệu (hỗ trợ 2 cấp cha -> con)
CREATE TABLE IF NOT EXISTS danhmuc (
    ma_dm     INT AUTO_INCREMENT PRIMARY KEY,
    ten_dm    VARCHAR(100) NOT NULL,
    ma_dm_cha INT          NULL,
    mo_ta     VARCHAR(255) NULL,
    nguoi_tao INT          NULL,
    ngay_tao  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_danhmuc_cha FOREIGN KEY (ma_dm_cha)
        REFERENCES danhmuc(ma_dm) ON DELETE RESTRICT,
    CONSTRAINT fk_danhmuc_nguoi_tao FOREIGN KEY (nguoi_tao)
        REFERENCES taikhoan(ma_tk) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 5. Bảng tài liệu
CREATE TABLE IF NOT EXISTS tailieu (
    ma_tl         INT AUTO_INCREMENT PRIMARY KEY,
    so_hieu       VARCHAR(50)  NOT NULL UNIQUE,
    tieu_de       VARCHAR(255) NOT NULL,
    mo_ta         TEXT         NULL,
    ma_dm         INT          NULL,
    ma_pb         INT          NULL,
    nguoi_tao     INT          NOT NULL,
    trang_thai    VARCHAR(30)  NOT NULL DEFAULT 'NHAP',
    ngay_tao      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    ngay_cap_nhat DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_tailieu_danhmuc FOREIGN KEY (ma_dm)
        REFERENCES danhmuc(ma_dm) ON DELETE SET NULL,
    CONSTRAINT fk_tailieu_phongban FOREIGN KEY (ma_pb)
        REFERENCES phongban(ma_pb) ON DELETE SET NULL,
    CONSTRAINT fk_tailieu_nguoi_tao FOREIGN KEY (nguoi_tao)
        REFERENCES taikhoan(ma_tk) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 6. Bảng tệp lưu trữ
CREATE TABLE IF NOT EXISTS tep_tailieu (
    ma_tep       INT AUTO_INCREMENT PRIMARY KEY,
    ma_tl        INT          NOT NULL,
    ten_tep      VARCHAR(255) NOT NULL,
    duong_dan    VARCHAR(500) NOT NULL,
    loai_tep     VARCHAR(20)  NOT NULL,
    kich_thuoc   BIGINT       NOT NULL DEFAULT 0,
    ma_bam       VARCHAR(64)  NULL,
    ngay_tai_len DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_tep_tailieu FOREIGN KEY (ma_tl)
        REFERENCES tailieu(ma_tl) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 7. Bảng phiên bản tài liệu
CREATE TABLE IF NOT EXISTS phienban_tailieu (
    ma_pb_tl         INT AUTO_INCREMENT PRIMARY KEY,
    ma_tl            INT          NOT NULL,
    so_phien_ban     INT          NOT NULL,
    ma_tep           INT          NOT NULL,
    nguoi_cap_nhat   INT          NOT NULL,
    ghi_chu_thay_doi VARCHAR(255) NULL,
    ngay_tao         DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_tl_phienban UNIQUE (ma_tl, so_phien_ban),
    CONSTRAINT fk_phienban_tailieu FOREIGN KEY (ma_tl)
        REFERENCES tailieu(ma_tl) ON DELETE CASCADE,
    CONSTRAINT fk_phienban_tep FOREIGN KEY (ma_tep)
        REFERENCES tep_tailieu(ma_tep) ON DELETE RESTRICT,
    CONSTRAINT fk_phienban_nguoi_cap_nhat FOREIGN KEY (nguoi_cap_nhat)
        REFERENCES taikhoan(ma_tk) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 8. Bảng phân quyền ACL theo tài liệu & tài khoản
CREATE TABLE IF NOT EXISTS phanquyen (
    ma_pq     INT AUTO_INCREMENT PRIMARY KEY,
    ma_tl     INT        NOT NULL,
    ma_tk     INT        NOT NULL,
    xem       TINYINT(1) NOT NULL DEFAULT 1,
    tai_xuong TINYINT(1) NOT NULL DEFAULT 0,
    chinh_sua TINYINT(1) NOT NULL DEFAULT 0,
    quan_ly   TINYINT(1) NOT NULL DEFAULT 0,
    CONSTRAINT uq_pq_tl_tk UNIQUE (ma_tl, ma_tk),
    CONSTRAINT fk_phanquyen_tailieu FOREIGN KEY (ma_tl)
        REFERENCES tailieu(ma_tl) ON DELETE CASCADE,
    CONSTRAINT fk_phanquyen_taikhoan FOREIGN KEY (ma_tk)
        REFERENCES taikhoan(ma_tk) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 9. Bảng quy trình phê duyệt
CREATE TABLE IF NOT EXISTS pheduyet (
    ma_pd       INT AUTO_INCREMENT PRIMARY KEY,
    ma_tl       INT          NOT NULL,
    nguoi_gui   INT          NOT NULL,
    nguoi_duyet INT          NULL,
    trang_thai  VARCHAR(30)  NOT NULL DEFAULT 'CHO_DUYET',
    nhan_xet    VARCHAR(500) NULL,
    ngay_tao    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    ngay_duyet  DATETIME     NULL,
    CONSTRAINT fk_pheduyet_tailieu FOREIGN KEY (ma_tl)
        REFERENCES tailieu(ma_tl) ON DELETE CASCADE,
    CONSTRAINT fk_pheduyet_nguoi_gui FOREIGN KEY (nguoi_gui)
        REFERENCES taikhoan(ma_tk) ON DELETE RESTRICT,
    CONSTRAINT fk_pheduyet_nguoi_duyet FOREIGN KEY (nguoi_duyet)
        REFERENCES taikhoan(ma_tk) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 10. Bảng nhật ký hoạt động
CREATE TABLE IF NOT EXISTS nhatky_hoatdong (
    ma_nk          INT AUTO_INCREMENT PRIMARY KEY,
    ma_tk          INT          NULL,
    hanh_dong      VARCHAR(50)  NOT NULL,
    loai_doi_tuong VARCHAR(50)  NOT NULL,
    ma_doi_tuong   INT          NULL,
    chi_tiet       VARCHAR(500) NULL,
    ngay_tao       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_nhatky_taikhoan FOREIGN KEY (ma_tk)
        REFERENCES taikhoan(ma_tk) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 11. Bảng chia sẻ tài liệu
CREATE TABLE IF NOT EXISTS chiase_tailieu (
    ma_cs         INT AUTO_INCREMENT PRIMARY KEY,
    ma_tl         INT      NOT NULL,
    nguoi_chia_se INT      NOT NULL,
    nguoi_nhan    INT      NOT NULL,
    ngay_tao      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    ngay_het_han  DATETIME NULL,
    CONSTRAINT fk_chiase_tailieu FOREIGN KEY (ma_tl)
        REFERENCES tailieu(ma_tl) ON DELETE CASCADE,
    CONSTRAINT fk_chiase_nguoi_chia_se FOREIGN KEY (nguoi_chia_se)
        REFERENCES taikhoan(ma_tk) ON DELETE RESTRICT,
    CONSTRAINT fk_chiase_nguoi_nhan FOREIGN KEY (nguoi_nhan)
        REFERENCES taikhoan(ma_tk) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Chỉ mục tối ưu tìm kiếm và lọc
CREATE INDEX idx_tailieu_tieu_de ON tailieu(tieu_de);
CREATE INDEX idx_tailieu_trang_thai ON tailieu(trang_thai);
CREATE INDEX idx_tailieu_danhmuc ON tailieu(ma_dm);
CREATE INDEX idx_tailieu_phongban ON tailieu(ma_pb);
CREATE INDEX idx_nhatky_ngay_tao ON nhatky_hoatdong(ngay_tao);

-- ==============================================================================
-- DỮ LIỆU MẪU TIẾNG VIỆT (Tất cả tài khoản có mật khẩu: 123456)
-- ==============================================================================

INSERT INTO vaitro (ma_vai_tro, ten_vai_tro, mo_ta) VALUES
(1, 'QUAN_TRI',  'Quản trị viên toàn hệ thống'),
(2, 'QUAN_LY',   'Quản lý tài liệu và phê duyệt trong phạm vi phụ trách'),
(3, 'NHAN_VIEN', 'Nhân viên tạo, cập nhật và tra cứu tài liệu'),
(4, 'NGUOI_XEM', 'Người xem chỉ đọc hoặc tải tài liệu được cấp quyền');

INSERT INTO phongban (ma_pb, ten_pb, ma_truong_phong, mo_ta, trang_thai) VALUES
(1, 'Phòng Kế toán',  NULL, 'Quản lý chứng từ, báo cáo tài chính và hóa đơn', 'HOAT_DONG'),
(2, 'Phòng Nhân sự',  NULL, 'Quản lý hồ sơ nhân viên, hợp đồng lao động',     'HOAT_DONG'),
(3, 'Phòng Pháp chế', NULL, 'Quản lý hợp đồng, quy chế và văn bản pháp lý',   'HOAT_DONG'),
(4, 'Phòng Kỹ thuật', NULL, 'Quản lý tài liệu kỹ thuật, thiết kế và quy trình','HOAT_DONG');

INSERT INTO taikhoan (ma_tk, ten_dn, salt, mat_khau, ho_ten, email, so_dt, ma_pb, ma_vai_tro, trang_thai) VALUES
(1, 'admin',    'a1b2c3d4e5f6', SHA2(CONCAT('a1b2c3d4e5f6', '123456'), 256), 'Nguyễn Minh Anh', 'admin@168winwin.vn',   '0901234567', 4, 1, 'HOAT_DONG'),
(2, 'manager',  'b2c3d4e5f6a1', SHA2(CONCAT('b2c3d4e5f6a1', '123456'), 256), 'Trần Quốc Bảo',   'manager@168winwin.vn', '0912345678', 3, 2, 'HOAT_DONG'),
(3, 'employee', 'c3d4e5f6a1b2', SHA2(CONCAT('c3d4e5f6a1b2', '123456'), 256), 'Lê Thị Thu Hà',   'employee@168winwin.vn','0923456789', 1, 3, 'HOAT_DONG'),
(4, 'viewer',   'd4e5f6a1b2c3', SHA2(CONCAT('d4e5f6a1b2c3', '123456'), 256), 'Phạm Đức Huy',    'viewer@168winwin.vn',  '0934567890', 2, 4, 'HOAT_DONG'),
(5, 'hoangnam', 'e5f6a1b2c3d4', SHA2(CONCAT('e5f6a1b2c3d4', '123456'), 256), 'Vũ Hoàng Nam',    'nam.vu@168winwin.vn',  '0945678901', 4, 3, 'HOAT_DONG'),
(6, 'linhchi',  'f6a1b2c3d4e5', SHA2(CONCAT('f6a1b2c3d4e5', '123456'), 256), 'Đặng Linh Chi',   'chi.dang@168winwin.vn','0956789012', 2, 3, 'BI_KHOA');

UPDATE phongban SET ma_truong_phong = 2 WHERE ma_pb IN (1, 3);
UPDATE phongban SET ma_truong_phong = 1 WHERE ma_pb IN (2, 4);

INSERT INTO danhmuc (ma_dm, ten_dm, ma_dm_cha, mo_ta, nguoi_tao) VALUES
(1, 'Tài chính 2026',      NULL, 'Nhóm tài liệu kế toán và báo cáo tài chính', 1),
(2, 'Pháp chế & Hợp đồng', NULL, 'Nhóm hợp đồng và văn bản pháp lý',           1),
(3, 'Nhân sự',             NULL, 'Hồ sơ lao động, quyết định nhân sự',         1),
(4, 'Kỹ thuật',            NULL, 'Tài liệu kỹ thuật và hướng dẫn nội bộ',      1),
(5, 'Hợp đồng kinh tế',    2,    'Hợp đồng dịch vụ, mua bán với đối tác',      2),
(6, 'Quyết định nội bộ',   2,    'Quyết định ban hành quy chế, chính sách',    2),
(7, 'Báo cáo quý',         1,    'Báo cáo tài chính theo quý',                 3),
(8, 'Hồ sơ tuyển dụng',    3,    'Biểu mẫu và hồ sơ ứng viên',                 3);

INSERT INTO tailieu (ma_tl, so_hieu, tieu_de, mo_ta, ma_dm, ma_pb, nguoi_tao, trang_thai, ngay_tao, ngay_cap_nhat) VALUES
(1,  'HD-2026-001', 'Hợp đồng dịch vụ công nghệ TechVN',    'Hợp đồng cung cấp giải pháp phần mềm năm 2026',       5, 3, 2, 'DA_DUYET',  '2026-01-12 09:15:00', '2026-01-18 14:30:00'),
(2,  'BC-2026-002', 'Báo cáo tài chính Quý 1/2026',         'Tổng hợp doanh thu, chi phí và lợi nhuận quý 1',      7, 1, 3, 'DA_DUYET',  '2026-04-02 08:40:00', '2026-04-05 16:10:00'),
(3,  'QD-2026-003', 'Quyết định ban hành quy chế bảo mật',  'Quy định bảo mật tài liệu điện tử toàn công ty',      6, 3, 2, 'CHO_DUYET', '2026-05-14 10:20:00', '2026-05-15 11:00:00'),
(4,  'NS-2026-004', 'Kế hoạch tuyển dụng năm 2026',         'Chỉ tiêu nhân sự các phòng ban năm 2026',             8, 2, 3, 'CHO_DUYET', '2026-06-08 13:50:00', '2026-06-10 09:25:00'),
(5,  'KT-2026-005', 'Tài liệu hướng dẫn triển khai QLTL',   'Quy trình cài đặt, vận hành và sao lưu dữ liệu',      4, 4, 5, 'DA_DUYET',  '2026-07-19 15:00:00', '2026-08-01 10:15:00'),
(6,  'HD-2026-006', 'Hợp đồng thuê văn phòng tầng 5',       'Hợp đồng thuê mặt bằng giai đoạn 2026-2028',          5, 3, 2, 'DA_DUYET',  '2026-08-22 09:05:00', '2026-08-25 14:40:00'),
(7,  'BC-2026-007', 'Báo cáo kiểm toán nội bộ 2026',        'Đánh giá tuân thủ quy trình lưu trữ chứng từ',        7, 1, 3, 'TU_CHOI',   '2026-09-10 11:30:00', '2026-09-14 17:05:00'),
(8,  'NS-2026-008', 'Mẫu đơn xin nghỉ phép chuẩn',          'Biểu mẫu áp dụng từ tháng 01/2026',                   3, 2, 3, 'DA_DUYET',  '2026-10-03 08:30:00', '2026-10-04 09:00:00'),
(9,  'KT-2026-009', 'Đặc tả API tích hợp cổng ký số',       'Bản nháp thiết kế kỹ thuật giai đoạn mở rộng',        4, 4, 5, 'NHAP',      '2026-11-18 16:20:00', '2026-12-02 15:45:00'),
(10, 'QD-2025-010', 'Quy chế làm việc từ xa 2025',          'Văn bản cũ đã hết hiệu lực áp dụng',                  6, 3, 2, 'LUU_TRU',   '2025-11-20 09:00:00', '2026-01-05 10:00:00');

INSERT INTO tep_tailieu (ma_tep, ma_tl, ten_tep, duong_dan, loai_tep, kich_thuoc, ma_bam) VALUES
(1,  1, 'HD_TechVN_v1.pdf',           'storage/documents/v1_hd_techvn.pdf',   'PDF',  284500, 'e3b0c44298fc1c149afbf4c8996fb924'),
(2,  1, 'HD_TechVN_v2.pdf',           'storage/documents/v2_hd_techvn.pdf',   'PDF',  312400, '9f86d081884c7d659a2feaa0c55ad015'),
(3,  2, 'BCTC_Q1_2026.xlsx',          'storage/documents/v1_bctc_q1.xlsx',    'XLSX', 154200, 'a1b2c3d4e5f60718293a4b5c6d7e8f90'),
(4,  3, 'QD_BaoMat_2026.docx',        'storage/documents/v1_qd_baomat.docx',  'DOCX',  89300, 'b2c3d4e5f60718293a4b5c6d7e8f901a'),
(5,  4, 'KeHoach_TuyenDung_2026.pdf', 'storage/documents/v1_tuyendung.pdf',   'PDF',  201500, 'c3d4e5f60718293a4b5c6d7e8f901ab2'),
(6,  5, 'HuongDan_QLTL_v1.pdf',       'storage/documents/v1_qltl_guide.pdf',  'PDF',  540200, 'd4e5f60718293a4b5c6d7e8f901ab2c3'),
(7,  6, 'HD_ThueVanPhong.pdf',        'storage/documents/v1_thue_vp.pdf',     'PDF',  318000, 'e5f60718293a4b5c6d7e8f901ab2c3d4'),
(8,  7, 'BC_KiemToan_2026.docx',      'storage/documents/v1_kiemtoan.docx',   'DOCX', 127600, 'f60718293a4b5c6d7e8f901ab2c3d4e5'),
(9,  8, 'Mau_NghiPhep_2026.docx',     'storage/documents/v1_nghiphep.docx',   'DOCX',  45200, '0718293a4b5c6d7e8f901ab2c3d4e5f6'),
(10, 9, 'DacTa_API_KySo.txt',         'storage/documents/v1_api_kyso.txt',    'TXT',   18400, '18293a4b5c6d7e8f901ab2c3d4e5f607');

INSERT INTO phienban_tailieu (ma_pb_tl, ma_tl, so_phien_ban, ma_tep, nguoi_cap_nhat, ghi_chu_thay_doi) VALUES
(1,  1, 1, 1,  2, 'Tải lên bản dự thảo đầu tiên'),
(2,  1, 2, 2,  2, 'Cập nhật phụ lục giá sau khi đàm phán'),
(3,  2, 1, 3,  3, 'Hoàn tất số liệu quý 1'),
(4,  3, 1, 4,  2, 'Bản trình ký ban hành quy chế'),
(5,  4, 1, 5,  3, 'Trình kế hoạch tuyển dụng'),
(6,  5, 1, 6,  5, 'Phát hành hướng dẫn sử dụng QLTL'),
(7,  6, 1, 7,  2, 'Bản hợp đồng đã ký'),
(8,  7, 1, 8,  3, 'Nộp báo cáo kiểm toán'),
(9,  8, 1, 9,  3, 'Cập nhật mẫu đơn mới'),
(10, 9, 1, 10, 5, 'Khởi tạo bản nháp kỹ thuật');

INSERT INTO phanquyen (ma_tl, ma_tk, xem, tai_xuong, chinh_sua, quan_ly) VALUES
(1, 3, 1, 1, 0, 0),
(1, 4, 1, 1, 0, 0),
(2, 4, 1, 0, 0, 0),
(5, 3, 1, 1, 1, 0),
(5, 4, 1, 1, 0, 0),
(8, 4, 1, 1, 0, 0);

INSERT INTO pheduyet (ma_tl, nguoi_gui, nguoi_duyet, trang_thai, nhan_xet, ngay_duyet) VALUES
(1, 2, 1,    'DA_DUYET',  'Nội dung hợp đồng đầy đủ, đồng ý phê duyệt.',                   NOW()),
(2, 3, 2,    'DA_DUYET',  'Số liệu khớp sổ sách kế toán.',                                 NOW()),
(3, 2, NULL, 'CHO_DUYET', 'Chờ ban quản trị xem xét quy chế bảo mật.',                     NULL),
(4, 3, NULL, 'CHO_DUYET', 'Xin phê duyệt chỉ tiêu tuyển dụng.',                            NULL),
(7, 3, 2,    'TU_CHOI',   'Thiếu phụ lục đối chiếu hóa đơn tháng 3, vui lòng bổ sung.',    NOW());

INSERT INTO chiase_tailieu (ma_tl, nguoi_chia_se, nguoi_nhan, ngay_het_han) VALUES
(1, 2, 4, DATE_ADD(NOW(), INTERVAL 30 DAY)),
(5, 5, 4, DATE_ADD(NOW(), INTERVAL 14 DAY)),
(8, 3, 4, NULL);

INSERT INTO nhatky_hoatdong (ma_tk, hanh_dong, loai_doi_tuong, ma_doi_tuong, chi_tiet) VALUES
(1, 'DANG_NHAP',        'TAI_KHOAN', 1, 'Quản trị viên đăng nhập hệ thống'),
(2, 'TAI_LEN_PHIEN_BAN','TAI_LIEU',  1, 'Tải lên phiên bản v2 cho HD-2026-001'),
(2, 'PHE_DUYET',        'TAI_LIEU',  2, 'Phê duyệt báo cáo tài chính Quý 1/2026'),
(2, 'TU_CHOI',          'TAI_LIEU',  7, 'Từ chối BC-2026-007 do thiếu phụ lục'),
(2, 'CHIA_SE',          'TAI_LIEU',  1, 'Chia sẻ tài liệu HD-2026-001 cho Phạm Đức Huy');
