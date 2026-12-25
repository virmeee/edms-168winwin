# Hướng dẫn & Phân công Nhóm **168winwin** (`QuanLyTaiLieu`)

Dự án đã được chuẩn hóa theo mẫu **`QuanLySinhVien`** của thầy (NetBeans Ant + Swing kéo thả `.java`/`.form` + **100% MySQL thật `qltl.sql`**).

---

## 1. Bảng phân công module (TV1 → TV6)

| Thành viên | Chức năng phụ trách | File `DAO` (`src/app/dao/`) | File `Service` & `UI` liên quan |
| :--- | :--- | :--- | :--- |
| **TV1 (Lead)** | Đăng nhập, Tài khoản, Vai trò, Phòng ban, Phân quyền ACL | `VaiTroDAO`, `PhongBanDAO`, `TaiKhoanDAO`, `PhanQuyenDAO` | `DangNhapService`, `TaiKhoanService`, `PhongBanService`, `PhanQuyenService`, `DangNhapForm`, `TrangChuForm`, `NguoiDungPhongBanPanel`, `PhanQuyenPanel`, `DoiMatKhauDialog`, `TaiKhoanDialog`, `PhongBanDialog` |
| **TV2** | Danh mục 2 cấp & Quản lý tài liệu | `DanhMucDAO`, `TaiLieuDAO` | `DanhMucService`, `TaiLieuService`, `DanhMucPanel`, `TaiLieuPanel`, `DanhMucDialog`, `TaiLieuDialog` |
| **TV3** | Tải lên/tải xuống tệp & Phiên bản (transaction JDBC) | `TepPhienBanDAO` | `TepPhienBanService`, `TepUtil`, `TaiLenTaiLieuDialog`, `ChiTietTaiLieuDialog` |
| **TV4** | Tìm kiếm nâng cao & Chia sẻ tài liệu | `ChiaSeDAO` | `ChiaSeService`, `TimKiemChiaSePanel`, `ChiaSeTaiLieuDialog` |
| **TV5** | Quy trình phê duyệt & Nhật ký hoạt động | `PheDuyetDAO`, `NhatKyDAO` | `PheDuyetService`, `NhatKyService`, `PheDuyetPanel`, `NhatKyPanel`, `XuLyPheDuyetDialog` |
| **TV6** | Tổng quan, Báo cáo CSV & Tài liệu bảo vệ | Dùng chung `TaiLieuDAO`, `TaiKhoanDAO`, `DanhMucDAO` | `BaoCaoService`, `XuatCsvUtil`, `TongQuanPanel`, `BaoCaoPanel`, `qltl.sql` |

---

## 2. Cấu hình kết nối MySQL (XAMPP)

Mở `src/app/db/DBConnect.java`:
- `URL = "jdbc:mysql://localhost:3306/qltl?useUnicode=true&characterEncoding=UTF-8"`
- `USER = "root"`, `PASS = ""` (mặc định XAMPP)

Nếu máy bạn đặt mật khẩu MySQL riêng hoặc cổng khác, chỉ cần sửa đúng 3 hằng số trên.

---

## 3. Quy tắc sửa file `.form` & làm việc nhóm trên Git

1. Toàn bộ **20 màn hình** chỉ dùng component chuẩn `javax.swing.*` để mở tab **`Design`** trong Apache NetBeans không lỗi.
2. Không sửa tay đoạn mã trong khối `//GEN-BEGIN:initComponents` ... `//GEN-END:initComponents`. Nếu muốn đổi giao diện, mở tab **`Design`** trong NetBeans để kéo thả trực tiếp.
3. Khi commit Git: **luôn commit cả cặp `TenForm.java` và `TenForm.form` đi cùng nhau**.
4. Kiểm thử nhanh trước khi push:
   ```powershell
   javac --release 17 -encoding UTF-8 -cp lib\mysql-connector-j-26.10.0.jar -d build\classes (Get-ChildItem -Path src -Recurse -Filter *.java | ForEach-Object { $_.FullName })
   javac --release 17 -encoding UTF-8 -cp "build\classes;lib\mysql-connector-j-26.10.0.jar" -d build\test\classes (Get-ChildItem -Path test -Recurse -Filter *.java | ForEach-Object { $_.FullName })
   java -cp "build\classes;build\test\classes;lib\mysql-connector-j-26.10.0.jar" app.KiemTraHeThong
   ```
5. Sao lưu/phục hồi CSDL `qltl`: dùng `database\backup.bat` và `database\restore.bat backups\ten_file.sql`.
