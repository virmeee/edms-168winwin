# Tiến độ chuyển đổi `doanmon` theo mẫu `QuanLySinhVien` (`.ai/PROGRESS.md`)

- **Dự án**: Hệ thống Quản lý Tài liệu Điện tử — EDMS 168winwin (`QuanLyTaiLieu`)
- **Nhánh Git dự kiến**: `refactor/mau-thay` (rẽ từ `main`, giữ nguyên `main` làm bản sao lưu)
- **Chuẩn tham chiếu**: `d:\java learning\tailieu\QuanLySinhVien 2\QuanLySinhVien`
- **Trạng thái hiện tại**: **Hoàn thành toàn bộ 11/11 ticket (`DONE`) — 0 lỗi biên dịch Java 17, `KiemTraHeThong` PASS 100% (1.247 hạng mục)**

## Định hướng kiến trúc đã thống nhất

- **Loại dự án**: NetBeans Ant (`build.xml`, `manifest.mf`, `nbproject/`, `src/`, `test/`, `lib/mysql-connector-j-26.10.0.jar`), Java 17, UTF-8.
- **CSDL**: 1 file duy nhất `qltl.sql` tại thư mục gốc, CSDL `qltl` gồm **11 bảng** Việt hóa 100% không dấu, kết nối thẳng MySQL XAMPP qua `app.db.DBConnect` (bỏ chế độ MOCK và `config.properties`).
- **Bảo mật mật khẩu**: `SHA-256(salt + matKhau)` với cột `salt` riêng + `mat_khau CHAR(64)`, seed sẵn bằng `SHA2(CONCAT(salt, '123456'), 256)` cho 6 tài khoản mẫu; xóa `char[]` trong `finally`.
- **Kiến trúc gói**: `app.db` → `app.dao` (10 lớp JDBC thật, `PreparedStatement` + `try-with-resources`) → `app.service` (tầng nghiệp vụ mỏng) → `app.ui` (+ `app.model`, `app.util`, `app.demo`), Việt hóa toàn bộ tên class/hàm không dấu.
- **Giao diện**: Swing chuẩn (`javax.swing.*`, System Look & Feel, bỏ FlatLaf và nút Vào nhanh Demo), đủ **20 cặp `.java` + `.form`** chuẩn NetBeans GUI Builder để kéo thả trong tab `Design`.

---

## Bảng tổng quan 11 Ticket

| Thứ tự | Mã ticket | Mục tiêu ngắn gọn | Mức độ ưu tiên | Ticket phụ thuộc | Trạng thái |
| :---: | :--- | :--- | :---: | :--- | :---: |
| 1 | `QLTL-01` | Khởi tạo nhánh Git `refactor/mau-thay`, khung NetBeans Ant & bộ tài liệu `.ai/` | P0 | — | `DONE` |
| 2 | `QLTL-02` | Thiết kế CSDL `qltl.sql` (11 bảng), `DBConnect`, script sao lưu & gói `app.demo` | P0 | `QLTL-01` | `DONE` |
| 3 | `QLTL-03` | Xây dựng tầng `app.model` (13 lớp) & `app.util` (7 tiện ích) | P0 | `QLTL-01` | `DONE` |
| 4 | `QLTL-04` | Xây dựng tầng `app.dao` — Nhóm lõi hệ thống (5 lớp DAO JDBC) | P0 | `QLTL-02`, `QLTL-03` | `DONE` |
| 5 | `QLTL-05` | Xây dựng tầng `app.dao` — Nhóm nghiệp vụ tài liệu (5 lớp DAO JDBC) | P0 | `QLTL-02`, `QLTL-03` | `DONE` |
| 6 | `QLTL-06` | Xây dựng tầng `app.service` mỏng & `TrungTamService` (12 lớp) | P0 | `QLTL-04`, `QLTL-05` | `DONE` |
| 7 | `QLTL-07` | Khung giao diện chính Swing kéo thả (`DangNhapForm`, `TrangChuForm`, `DoiMatKhauDialog`) | P1 | `QLTL-06` | `DONE` |
| 8 | `QLTL-08` | Giao diện kéo thả Nhóm Quản trị (3 Panel + 3 Dialog `.form`) | P1 | `QLTL-07` | `DONE` |
| 9 | `QLTL-09` | Giao diện kéo thả Nhóm Tài liệu, Phiên bản & Chia sẻ (2 Panel + 4 Dialog `.form`) | P1 | `QLTL-07` | `DONE` |
| 10 | `QLTL-10` | Giao diện kéo thả Nhóm Phê duyệt, Tổng quan, Nhật ký & Báo cáo (4 Panel + 1 Dialog `.form`) | P1 | `QLTL-07` | `DONE` |
| 11 | `QLTL-11` | Kiểm thử toàn diện (Java 17, 20 `.form`, logic, MySQL) & cập nhật tài liệu nhóm | P1 | `QLTL-08`, `QLTL-09`, `QLTL-10` | `DONE` |

---

## Chi tiết từng Ticket

### `QLTL-01`: Khởi tạo nhánh Git `refactor/mau-thay`, khung NetBeans Ant & hoàn thiện bộ tài liệu `.ai/`
- **Mã ticket**: `QLTL-01`
- **Mục tiêu**: Thiết lập nhánh Git an toàn, chuyển đổi khung dự án từ Maven sang NetBeans Ant giống hệt mẫu `QuanLySinhVien` và hoàn thiện bộ tài liệu quản lý tiến độ `.ai/`.
- **Phạm vi thực hiện**:
  - Rẽ nhánh `refactor/mau-thay` từ `main` (giữ `main` nguyên trạng).
  - Tạo `build.xml`, `manifest.mf`, `nbproject/` (`project.xml`, `project.properties`, `genfiles.properties`, `build-impl.xml`).
  - Sao chép `lib/mysql-connector-j-26.10.0.jar` từ `d:\java learning\tailieu\QuanLySinhVien 2\QuanLySinhVien\lib\`.
  - Tạo thư mục `src/`, `test/`; cập nhật `.gitignore`.
  - Xóa cấu trúc Maven cũ (`pom.xml`, `src/main`, `src/test`, `target/`, `config.properties.example`, `run.bat`).
  - Bổ sung `.ai/REQUIREMENTS.md`, `.ai/ARCHITECTURE.md`.
- **Mức độ ưu tiên**: P0
- **Ticket phụ thuộc**: Không có
- **Tiêu chí nghiệm thu**:
  - Đang ở nhánh `refactor/mau-thay`, `main` nguyên trạng.
  - Thư mục dự án khớp cấu trúc NetBeans Ant của thầy (`build.xml`, `nbproject/`, `src/`, `test/`, `lib/mysql-connector-j-26.10.0.jar`).
  - Có đủ tài liệu `.ai/`.
- **Trạng thái**: `DONE`

### `QLTL-02`: Thiết kế CSDL `qltl.sql` (11 bảng), `DBConnect`, script sao lưu & gói `app.demo`
- **Mã ticket**: `QLTL-02`
- **Mục tiêu**: Hoàn thiện script CSDL 1 file duy nhất chạy thẳng trên phpMyAdmin (XAMPP), lớp kết nối JDBC chuẩn thầy và các chương trình demo kiểm tra kết nối / chống SQL Injection.
- **Phạm vi thực hiện**:
  - Tạo 1 file `qltl.sql` ở thư mục gốc (`CREATE DATABASE IF NOT EXISTS qltl`, 11 bảng Việt hóa: `vaitro`, `phongban`, `taikhoan`, `danhmuc`, `tailieu`, `tep_tailieu`, `phienban_tailieu`, `phanquyen`, `pheduyet`, `nhatky_hoatdong`, `chiase_tailieu`; xử lý FK vòng tròn `taikhoan` ↔ `phongban`; index; dữ liệu mẫu tiếng Việt với 6 tài khoản `admin`, `manager`, `employee`, `viewer`, `hoangnam`, `linhchi` dùng `SHA2(CONCAT(salt, '123456'), 256)`).
  - Cập nhật `database/backup.bat` & `database/restore.bat` sang `qltl`, xóa `database/schema_mysql.sql` & `database/seed_mysql.sql`.
  - Tạo `src/app/db/DBConnect.java` (XAMPP `localhost:3306/qltl`, `root`/`""`).
  - Tạo `src/app/demo/TestKetNoi.java`, `SqlInjection.java`, `DocDuLieu.java`.
- **Mức độ ưu tiên**: P0
- **Ticket phụ thuộc**: `QLTL-01`
- **Tiêu chí nghiệm thu**:
  - `qltl.sql` đúng cú pháp MySQL/MariaDB XAMPP, đủ 11 bảng & seed chạy ngay (không còn placeholder hash).
  - `DBConnect` và `app.demo` biên dịch sạch với `javac --release 17` + driver trong `lib/`.
- **Trạng thái**: `DONE`

### `QLTL-03`: Xây dựng tầng `app.model` (13 lớp) & `app.util` (7 tiện ích)
- **Mã ticket**: `QLTL-03`
- **Mục tiêu**: Tạo đầy đủ lớp thực thể ánh xạ 11 bảng `qltl` và các lớp tiện ích cốt lõi không phụ thuộc thư viện ngoài.
- **Phạm vi thực hiện**:
  - `src/app/model/`: 11 POJO (`VaiTro`, `PhongBan`, `TaiKhoan`, `DanhMuc`, `TaiLieu`, `TepTaiLieu`, `PhienBanTaiLieu`, `PhanQuyen`, `PheDuyet`, `NhatKyHoatDong`, `ChiaSeTaiLieu`) + 2 enum (`LoaiVaiTro`: `QUAN_TRI`, `QUAN_LY`, `NHAN_VIEN`, `NGUOI_XEM`; `TrangThaiTaiLieu`: `NHAP`, `CHO_DUYET`, `DA_DUYET`, `TU_CHOI`, `LUU_TRU`).
  - `src/app/util/`: `MatKhauUtil` (`SHA-256(salt + matKhau)` + `HexFormat` Java 17), `PhienDangNhap`, `TepUtil` (lưu/tải/mở tệp trong `storage/documents`, chống path traversal, tính SHA-256), `XuatCsvUtil`, `KiemTraUtil`, `ThongBaoUtil`, `NgayGioUtil`.
- **Mức độ ưu tiên**: P0
- **Ticket phụ thuộc**: `QLTL-01`
- **Tiêu chí nghiệm thu**:
  - Khớp 1-1 với cột của 11 bảng trong `qltl.sql`.
  - `MatKhauUtil` sinh chuỗi hex 64 ký tự khớp chính xác hàm `SHA2()` của MySQL.
  - Biên dịch sạch Java 17 không dùng thư viện ngoài.
- **Trạng thái**: `DONE`

### `QLTL-04`: Xây dựng tầng `app.dao` — Nhóm lõi hệ thống (5 lớp DAO JDBC)
- **Mã ticket**: `QLTL-04`
- **Mục tiêu**: Cài đặt hoàn chỉnh 5 lớp DAO JDBC thật cho nhóm quản trị hệ thống theo đúng mẫu `PreparedStatement` + `try-with-resources`.
- **Phạm vi thực hiện**:
  - Tạo trong `src/app/dao/`: `VaiTroDAO`, `PhongBanDAO`, `TaiKhoanDAO` (có `dangNhap(String, char[])`, CRUD, khóa/mở khóa, đổi/đặt lại mật khẩu với `salt` mới, cập nhật đăng nhập cuối), `PhanQuyenDAO`, `NhatKyDAO`.
- **Mức độ ưu tiên**: P0
- **Ticket phụ thuộc**: `QLTL-02`, `QLTL-03`
- **Tiêu chí nghiệm thu**:
  - 100% câu lệnh SQL dùng `PreparedStatement` + `try-with-resources`, gọi `DBConnect.getConnection()`.
  - Các truy vấn danh sách JOIN đủ tên hiển thị (vai trò, phòng ban, người dùng, tài liệu).
  - Biên dịch sạch Java 17.
- **Trạng thái**: `DONE`

### `QLTL-05`: Xây dựng tầng `app.dao` — Nhóm nghiệp vụ tài liệu (5 lớp DAO JDBC)
- **Mã ticket**: `QLTL-05`
- **Mục tiêu**: Cài đặt hoàn chỉnh 5 lớp DAO JDBC thật cho nhóm nghiệp vụ lõi quản lý tài liệu.
- **Phạm vi thực hiện**:
  - Tạo trong `src/app/dao/`: `DanhMucDAO` (2 cấp cha/con + đếm tham chiếu), `TaiLieuDAO` (CRUD, tìm kiếm đa tiêu chí, đổi trạng thái, kiểm tra trùng `so_hieu`), `TepPhienBanDAO` (lưu `tep_tailieu` + `phienban_tailieu` trong transaction JDBC), `ChiaSeDAO` (CRUD + kiểm tra chia sẻ còn hạn), `PheDuyetDAO` (lọc trạng thái, lưu & cập nhật kết quả duyệt).
- **Mức độ ưu tiên**: P0
- **Ticket phụ thuộc**: `QLTL-02`, `QLTL-03`
- **Tiêu chí nghiệm thu**:
  - 100% `PreparedStatement` + `try-with-resources`.
  - Transaction upload tệp/phiên bản rollback an toàn khi xảy ra lỗi.
  - Biên dịch sạch Java 17.
- **Trạng thái**: `DONE`

### `QLTL-06`: Xây dựng tầng `app.service` mỏng & `TrungTamService` (12 lớp)
- **Mã ticket**: `QLTL-06`
- **Mục tiêu**: Đóng gói gọn nhẹ các quy tắc nghiệp vụ, phân quyền 3 tầng và tự động ghi nhật ký tách khỏi tầng giao diện.
- **Phạm vi thực hiện**:
  - Tạo trong `src/app/service/`: `NhatKyService`, `PhanQuyenService` (phân quyền 3 tầng: Vai trò + ACL `phanquyen` + Chia sẻ còn hạn), `DangNhapService` (xác thực `char[]`, kiểm tra khóa tài khoản, đổi mật khẩu), `TaiKhoanService`, `PhongBanService`, `DanhMucService` (tối đa 2 cấp cha → con, chặn xóa khi có tham chiếu), `TaiLieuService`, `TepPhienBanService` (upload/download/restore), `ChiaSeService`, `PheDuyetService`, `BaoCaoService`, `TrungTamService`.
- **Mức độ ưu tiên**: P0
- **Ticket phụ thuộc**: `QLTL-04`, `QLTL-05`
- **Tiêu chí nghiệm thu**:
  - Bảo toàn đầy đủ quy tắc nghiệp vụ, phân quyền 3 tầng và tự động ghi nhật ký.
  - Không còn lớp Mock hay `AppConfig`.
  - Biên dịch sạch Java 17.
- **Trạng thái**: `DONE`

### `QLTL-07`: Khung giao diện chính Swing chuẩn kéo thả (`DangNhapForm`, `TrangChuForm`, `DoiMatKhauDialog`)
- **Mã ticket**: `QLTL-07`
- **Mục tiêu**: Xây dựng điểm khởi chạy ứng dụng và bộ khung cửa sổ chính bằng Swing chuẩn kéo thả NetBeans, không FlatLaf, không nút Demo.
- **Phạm vi thực hiện**:
  - Tạo `src/app/ui/panel/CoTheLamMoi.java`.
  - Tạo 3 cặp `.java` + `.form` chuẩn NetBeans (chỉ `javax.swing.*`): `DangNhapForm` (main class, Enter = đăng nhập, xóa `char[]` trong `finally`, System Look & Feel), `TrangChuForm` (Sidebar trái + Header + `CardLayout`, phân quyền menu theo 4 vai trò), `DoiMatKhauDialog`.
- **Mức độ ưu tiên**: P1
- **Ticket phụ thuộc**: `QLTL-06`
- **Tiêu chí nghiệm thu**:
  - 3 cặp `.java` + `.form` hợp lệ XML, mở tab `Design` trong NetBeans không lỗi.
  - Luồng đăng nhập / đổi mật khẩu / đăng xuất hoàn chỉnh.
- **Trạng thái**: `DONE`

### `QLTL-08`: Giao diện kéo thả Nhóm Quản trị (3 Panel + 3 Dialog `.form`)
- **Mã ticket**: `QLTL-08`
- **Mục tiêu**: Hoàn thiện các màn hình quản lý Tài khoản, Phòng ban, Phân quyền ACL và Danh mục 2 cấp bằng Swing chuẩn kéo thả.
- **Phạm vi thực hiện**:
  - 3 Panel (`NguoiDungPhongBanPanel`, `PhanQuyenPanel`, `DanhMucPanel`) và 3 Dialog (`TaiKhoanDialog`, `PhongBanDialog`, `DanhMucDialog`), đủ cặp `.java` + `.form` chỉ dùng `javax.swing.*`.
- **Mức độ ưu tiên**: P1
- **Ticket phụ thuộc**: `QLTL-07`
- **Tiêu chí nghiệm thu**:
  - 6 cặp `.java` + `.form` hợp lệ XML.
  - Đủ CRUD, khóa/mở khóa, đặt lại mật khẩu, gán/thu hồi ACL, thông báo lỗi rõ ràng.
- **Trạng thái**: `DONE`

### `QLTL-09`: Giao diện kéo thả Nhóm Tài liệu, Phiên bản & Chia sẻ (2 Panel + 4 Dialog `.form`)
- **Mã ticket**: `QLTL-09`
- **Mục tiêu**: Hoàn thiện các màn hình quản lý tài liệu, tải lên/tải xuống/mở/khôi phục phiên bản tệp, tìm kiếm nâng cao và chia sẻ tài liệu.
- **Phạm vi thực hiện**:
  - 2 Panel (`TaiLieuPanel`, `TimKiemChiaSePanel`) và 4 Dialog (`TaiLieuDialog`, `ChiTietTaiLieuDialog`, `TaiLenTaiLieuDialog`, `ChiaSeTaiLieuDialog`), đủ cặp `.java` + `.form` chỉ dùng `javax.swing.*`.
- **Mức độ ưu tiên**: P1
- **Ticket phụ thuộc**: `QLTL-07`
- **Tiêu chí nghiệm thu**:
  - 6 cặp `.java` + `.form` hợp lệ XML.
  - Hỗ trợ CRUD, tìm kiếm nâng cao, tải lên/tải xuống/mở/khôi phục phiên bản tệp trong `storage/documents/`, chia sẻ & thu hồi chia sẻ đúng phân quyền.
- **Trạng thái**: `DONE`

### `QLTL-10`: Giao diện kéo thả Nhóm Phê duyệt, Tổng quan, Nhật ký & Báo cáo (4 Panel + 1 Dialog `.form`)
- **Mã ticket**: `QLTL-10`
- **Mục tiêu**: Hoàn thiện 4 màn hình theo dõi/phê duyệt/báo cáo cuối cùng và nối đủ 9 Panel vào `TrangChuForm`.
- **Phạm vi thực hiện**:
  - 4 Panel (`TongQuanPanel`, `PheDuyetPanel`, `NhatKyPanel`, `BaoCaoPanel`) và 1 Dialog (`XuLyPheDuyetDialog`), đủ cặp `.java` + `.form` chỉ dùng `javax.swing.*`.
  - Nối đầy đủ cả 9 Panel thật vào `CardLayout` của `TrangChuForm`.
- **Mức độ ưu tiên**: P1
- **Ticket phụ thuộc**: `QLTL-07`
- **Tiêu chí nghiệm thu**:
  - 5 cặp `.java` + `.form` hợp lệ XML.
  - `TrangChuForm` chuyển mượt đủ 9 màn hình, xuất CSV hoạt động tốt.
- **Trạng thái**: `DONE`

### `QLTL-11`: Kiểm thử toàn diện (Java 17, 20 `.form`, logic, MySQL) & cập nhật tài liệu nhóm
- **Mã ticket**: `QLTL-11`
- **Mục tiêu**: Kiểm tra toàn bộ mã nguồn, cấu trúc kéo thả 20 `.form`, test logic, test kết nối MySQL (nếu có XAMPP) và cập nhật tài liệu hướng dẫn nhóm.
- **Phạm vi thực hiện**:
  - Tạo `test/app/KiemTraHeThong.java` (thuần Java không cần JUnit jar: kiểm tra 20/20 cặp `.java`/`.form` XML + guarded blocks + biến + `EventHandler` + `javax.swing.*`, và kiểm tra `MatKhauUtil`, `KiemTraUtil`, `LoaiVaiTro`, `TrangThaiTaiLieu`).
  - Biên dịch toàn bộ bằng `javac --release 17` và chạy `KiemTraHeThong`.
  - Test import `qltl.sql` + `app.demo.*` nếu máy đang chạy XAMPP MySQL.
  - Cập nhật `README.md`, `HUONG_DAN_DO_CODE.md` (bảng phân công 6 thành viên theo danh sách file mới) và cập nhật `.ai/PROGRESS.md`, `.ai/TASKS.json`.
- **Mức độ ưu tiên**: P1
- **Ticket phụ thuộc**: `QLTL-08`, `QLTL-09`, `QLTL-10`
- **Tiêu chí nghiệm thu**:
  - 0 lỗi biên dịch Java 17.
  - `KiemTraHeThong` PASS 100% (20/20 `.form` + toàn bộ test logic).
  - Tài liệu nhóm khớp thực tế 100%.
- **Trạng thái**: `DONE`

---

## Nhật ký thay đổi

- `2026-12-25`: Hoàn thành `QLTL-01` (rẽ nhánh `refactor/mau-thay`, dọn cấu trúc Maven cũ, dựng khung NetBeans Ant `build.xml`/`nbproject/`/`lib/mysql-connector-j-26.10.0.jar`, tạo `.ai/REQUIREMENTS.md` và `.ai/ARCHITECTURE.md`).
- `2026-12-25`: Hoàn thành `QLTL-02` (tạo `qltl.sql` đủ 11 bảng & seed SHA-256+salt, cập nhật `backup.bat`/`restore.bat`, xóa SQL cũ, tạo `DBConnect` và 3 lớp `app.demo`, biên dịch Java 17 thành công).
- `2026-12-25`: Hoàn thành `QLTL-03`, `QLTL-04`, `QLTL-05` (tạo 13 lớp `app.model`, 7 lớp `app.util` và toàn bộ 10 lớp `app.dao` JDBC thật, biên dịch sạch 34 file với Java 17).
- `2026-12-25`: Hoàn thành `QLTL-06` & `QLTL-07` (12 lớp `app.service`, `CoTheLamMoi` và 3 cặp `.java`/`.form` khung UI chính `DangNhapForm`, `TrangChuForm`, `DoiMatKhauDialog`).
- `2026-12-25`: Hoàn thành `QLTL-08` (6 cặp `.java`/`.form` nhóm Quản trị: Tài khoản, Phòng ban, Phân quyền ACL, Danh mục 2 cấp).
- `2026-12-25`: Hoàn thành `QLTL-09` (6 cặp `.java`/`.form` nhóm Tài liệu, Phiên bản & Chia sẻ).
- `2026-12-25`: Hoàn thành `QLTL-07`, `QLTL-08`, `QLTL-09`, `QLTL-10`, `QLTL-11` (20/20 cặp `.java`/`.form` Swing chuẩn kéo thả, nối đủ 9 Panel vào `TrangChuForm`, cập nhật `README.md` và `HUONG_DAN_DO_CODE.md`; biên dịch sạch 67 file `src/` + 1 file `test/` trên Java 17; `app.KiemTraHeThong` PASS 1.247 hạng mục). Ghi chú: `mysqld` (XAMPP) hiện chưa bật trên máy nên chưa chạy kiểm thử import trực tiếp `qltl.sql`.

