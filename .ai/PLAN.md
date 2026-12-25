# Kế hoạch kỹ thuật chuyển đổi `doanmon` (`.ai/PLAN.md`)

## 1. Mục tiêu
Tái cấu trúc dự án **EDMS 168winwin** (`d:\java learning\doanmon`) từ Maven + FlatLaf + Mock/Interface sang đúng chuẩn dự án mẫu **`QuanLySinhVien`** của thầy:
- **NetBeans Ant** (`build.xml`, `manifest.mf`, `nbproject/`, `src/`, `test/`, `lib/mysql-connector-j-26.10.0.jar`), Java 17, UTF-8.
- **100% MySQL thật (XAMPP)** với 1 file `qltl.sql` duy nhất ở thư mục gốc gồm đủ **11 bảng** Việt hóa không dấu.
- **Xác thực mật khẩu** bằng `SHA-256(salt + matKhau)` với cột `salt` riêng + `mat_khau CHAR(64)`, seed bằng `SHA2(CONCAT(salt, '123456'), 256)`.
- **Kiến trúc gói**: `app.db` → `app.dao` → `app.service` (mỏng) → `app.ui` (+ `app.model`, `app.util`, `app.demo`), Việt hóa toàn bộ tên class/hàm không dấu.
- **Giao diện**: Swing chuẩn (`javax.swing.*`, System Look & Feel, bỏ FlatLaf & nút Demo), giữ đủ **20 cặp `.java` + `.form`** chuẩn NetBeans GUI Builder.

## 2. Sơ đồ phụ thuộc 11 Ticket

```mermaid
flowchart TD
    T01["QLTL-01: Nhánh Git, khung NetBeans Ant & .ai/"]
    T02["QLTL-02: CSDL qltl.sql (11 bảng), DBConnect & app.demo"]
    T03["QLTL-03: app.model (13 lớp) & app.util (7 tiện ích)"]
    T04["QLTL-04: app.dao lõi (5 DAO JDBC)"]
    T05["QLTL-05: app.dao tài liệu (5 DAO JDBC)"]
    T06["QLTL-06: app.service mỏng & TrungTamService (12 lớp)"]
    T07["QLTL-07: Khung UI chính (3 cặp .java/.form)"]
    T08["QLTL-08: UI Quản trị (3 Panel + 3 Dialog .form)"]
    T09["QLTL-09: UI Tài liệu, Phiên bản & Chia sẻ (2 Panel + 4 Dialog .form)"]
    T10["QLTL-10: UI Phê duyệt, Tổng quan, Nhật ký & Báo cáo (4 Panel + 1 Dialog .form)"]
    T11["QLTL-11: Kiểm thử toàn diện & cập nhật tài liệu"]

    T01 --> T02
    T01 --> T03
    T02 --> T04
    T03 --> T04
    T02 --> T05
    T03 --> T05
    T04 --> T06
    T05 --> T06
    T06 --> T07
    T07 --> T08
    T07 --> T09
    T07 --> T10
    T08 --> T11
    T09 --> T11
    T10 --> T11
```

## 3. Ánh xạ 11 bảng CSDL (`edms_168winwin` → `qltl`)

| STT | Bảng cũ | Bảng mới (`qltl`) | Các cột chính |
| :---: | :--- | :--- | :--- |
| 1 | `roles` | `vaitro` | `ma_vai_tro`, `ten_vai_tro` (`QUAN_TRI`, `QUAN_LY`, `NHAN_VIEN`, `NGUOI_XEM`), `mo_ta` |
| 2 | `departments` | `phongban` | `ma_pb`, `ten_pb`, `ma_truong_phong`, `mo_ta`, `trang_thai` (`HOAT_DONG`, `NGUNG_HOAT_DONG`) |
| 3 | `users` | `taikhoan` | `ma_tk`, `ten_dn`, `salt`, `mat_khau` (`CHAR(64)`), `ho_ten`, `email`, `so_dt`, `ma_pb`, `ma_vai_tro`, `trang_thai` (`HOAT_DONG`, `BI_KHOA`), `dang_nhap_cuoi` |
| 4 | `categories` | `danhmuc` | `ma_dm`, `ten_dm`, `ma_dm_cha`, `mo_ta`, `nguoi_tao`, `ngay_tao` |
| 5 | `documents` | `tailieu` | `ma_tl`, `so_hieu`, `tieu_de`, `mo_ta`, `ma_dm`, `ma_pb`, `nguoi_tao`, `trang_thai` (`NHAP`, `CHO_DUYET`, `DA_DUYET`, `TU_CHOI`, `LUU_TRU`), `ngay_tao`, `ngay_cap_nhat` |
| 6 | `document_files` | `tep_tailieu` | `ma_tep`, `ma_tl`, `ten_tep`, `duong_dan`, `loai_tep`, `kich_thuoc`, `ma_bam`, `ngay_tai_len` |
| 7 | `document_versions` | `phienban_tailieu` | `ma_pb_tl`, `ma_tl`, `so_phien_ban`, `ma_tep`, `nguoi_cap_nhat`, `ghi_chu_thay_doi`, `ngay_tao` |
| 8 | `permissions` | `phanquyen` | `ma_pq`, `ma_tl`, `ma_tk`, `xem`, `tai_xuong`, `chinh_sua`, `quan_ly` |
| 9 | `approvals` | `pheduyet` | `ma_pd`, `ma_tl`, `nguoi_gui`, `nguoi_duyet`, `trang_thai` (`CHO_DUYET`, `DA_DUYET`, `TU_CHOI`), `nhan_xet`, `ngay_tao`, `ngay_duyet` |
| 10 | `activity_logs` | `nhatky_hoatdong` | `ma_nk`, `ma_tk`, `hanh_dong`, `loai_doi_tuong`, `ma_doi_tuong`, `chi_tiet`, `ngay_tao` |
| 11 | `document_shares` | `chiase_tailieu` | `ma_cs`, `ma_tl`, `nguoi_chia_se`, `nguoi_nhan`, `ngay_tao`, `ngay_het_han` |

## 4. Kiến trúc gói `src/app/...`

- `app.db`: `DBConnect.java`
- `app.model`: `VaiTro`, `PhongBan`, `TaiKhoan`, `DanhMuc`, `TaiLieu`, `TepTaiLieu`, `PhienBanTaiLieu`, `PhanQuyen`, `PheDuyet`, `NhatKyHoatDong`, `ChiaSeTaiLieu`, `LoaiVaiTro`, `TrangThaiTaiLieu`
- `app.util`: `MatKhauUtil`, `PhienDangNhap`, `TepUtil`, `XuatCsvUtil`, `KiemTraUtil`, `ThongBaoUtil`, `NgayGioUtil`
- `app.dao`: `VaiTroDAO`, `PhongBanDAO`, `TaiKhoanDAO`, `PhanQuyenDAO`, `NhatKyDAO`, `DanhMucDAO`, `TaiLieuDAO`, `TepPhienBanDAO`, `ChiaSeDAO`, `PheDuyetDAO`
- `app.service`: `NhatKyService`, `PhanQuyenService`, `DangNhapService`, `TaiKhoanService`, `PhongBanService`, `DanhMucService`, `TaiLieuService`, `TepPhienBanService`, `ChiaSeService`, `PheDuyetService`, `BaoCaoService`, `TrungTamService`
- `app.demo`: `TestKetNoi`, `SqlInjection`, `DocDuLieu`
- `app.ui` (2 `JFrame` `.form`): `DangNhapForm`, `TrangChuForm`
- `app.ui.panel` (`CoTheLamMoi` + 9 `JPanel` `.form`): `TongQuanPanel`, `TaiLieuPanel`, `TimKiemChiaSePanel`, `PheDuyetPanel`, `DanhMucPanel`, `NguoiDungPhongBanPanel`, `PhanQuyenPanel`, `NhatKyPanel`, `BaoCaoPanel`
- `app.ui.dialog` (9 `JDialog` `.form`): `DoiMatKhauDialog`, `TaiKhoanDialog`, `PhongBanDialog`, `DanhMucDialog`, `TaiLieuDialog`, `ChiTietTaiLieuDialog`, `TaiLenTaiLieuDialog`, `ChiaSeTaiLieuDialog`, `XuLyPheDuyetDialog`

## 5. Chiến lược kiểm thử

1. Biên dịch sạch toàn bộ `src/` và `test/` với `javac --release 17 -encoding UTF-8 -cp lib\mysql-connector-j-26.10.0.jar`.
2. Chạy `app.KiemTraHeThong` (thuần Java): xác thực đủ 20/20 cặp `.java` + `.form` (XML hợp lệ, chỉ `javax.swing.*`, đủ guarded blocks, khớp biến và `EventHandler`) và kiểm thử `MatKhauUtil`, `KiemTraUtil`, `LoaiVaiTro`, `TrangThaiTaiLieu`.
3. Test import `qltl.sql` và chạy `app.demo.TestKetNoi`, `app.demo.DocDuLieu`, `app.demo.SqlInjection` nếu máy đang bật MySQL XAMPP.
4. Người dùng kiểm thử thủ công trên Apache NetBeans (mở dự án Ant, tab `Design`, chạy `F6` với 4 vai trò mẫu).
