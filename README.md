# QuanLyTaiLieu (EDMS 168winwin) — Chuẩn NetBeans Ant & MySQL

Ứng dụng Desktop **Quản lý Tài liệu Điện tử** bằng **Java Swing chuẩn (kéo thả `.java` + `.form`) + JDBC (MySQL / MariaDB XAMPP)**, được tái cấu trúc theo đúng mẫu dự án `QuanLySinhVien` của thầy.

## 1. Cấu trúc dự án

- `qltl.sql`: File SQL duy nhất tạo CSDL **`qltl`** gồm đủ **11 bảng** tiếng Việt không dấu và dữ liệu mẫu (mật khẩu SHA-256 + cột `salt`).
- `build.xml`, `manifest.mf`, `nbproject/`: Cấu hình dự án **NetBeans Ant** (Java 17, UTF-8).
- `lib/mysql-connector-j-26.10.0.jar`: Driver JDBC MySQL.
- `src/app/db/`: `DBConnect.java` (kết nối `localhost:3306/qltl`, user `root`, password rỗng).
- `src/app/model/`: 11 lớp thực thể + 2 enum (`LoaiVaiTro`, `TrangThaiTaiLieu`).
- `src/app/util/`: `MatKhauUtil`, `PhienDangNhap`, `TepUtil`, `XuatCsvUtil`, `KiemTraUtil`, `ThongBaoUtil`, `NgayGioUtil`.
- `src/app/dao/`: 10 lớp DAO JDBC thật (`PreparedStatement` + `try-with-resources`).
- `src/app/service/`: 11 lớp Service nghiệp vụ (phân quyền 3 tầng, tự động ghi nhật ký) + `TrungTamService`.
- `src/app/demo/`: `TestKetNoi`, `SqlInjection`, `DocDuLieu`.
- `src/app/ui/`: Đủ **20 cặp `.java` + `.form`** Swing chuẩn (chỉ dùng `javax.swing.*`):
  - `DangNhapForm` (**Main Class**), `TrangChuForm` (Sidebar + `CardLayout`).
  - `panel/`: 9 màn hình (`TongQuanPanel`, `TaiLieuPanel`, `TimKiemChiaSePanel`, `PheDuyetPanel`, `DanhMucPanel`, `NguoiDungPhongBanPanel`, `PhanQuyenPanel`, `NhatKyPanel`, `BaoCaoPanel`).
  - `dialog/`: 9 hộp thoại (`DoiMatKhauDialog`, `TaiKhoanDialog`, `PhongBanDialog`, `DanhMucDialog`, `TaiLieuDialog`, `TaiLenTaiLieuDialog`, `ChiTietTaiLieuDialog`, `ChiaSeTaiLieuDialog`, `XuLyPheDuyetDialog`).
- `test/app/KiemTraHeThong.java`: Kiểm thử tự động 20 cặp `.form` và các tiện ích lõi.

## 2. Hướng dẫn Clone / Pull code cho thành viên nhóm

### 2.1. Lấy code về máy

- **Clone lần đầu (chưa có dự án trên máy):**
  ```powershell
  git clone https://github.com/virmeee/edms-168winwin.git
  cd edms-168winwin
  ```
- **Đã có bản Maven cũ trên máy:**
  ```powershell
  git checkout main
  git pull origin main
  ```
- **Nếu `git pull` báo lỗi xung đột do có thay đổi dở từ bản Maven cũ:**
  - *Muốn giữ tạm thay đổi cũ:*
    ```powershell
    git stash -u
    git pull origin main
    ```
  - *Muốn bỏ hết bản cũ và lấy bản mới sạch hoàn toàn:*
    ```powershell
    git reset --hard HEAD
    git clean -fd
    git pull origin main
    ```

### 2.2. Chuyển từ bản Maven cũ sang Java with Ant trong NetBeans

Dự án hiện tại đã chuyển hẳn sang **Java with Ant** (giống mẫu `QuanLySinhVien` của thầy, không còn `pom.xml`):
1. Nếu bạn đang mở bản Maven cũ trong NetBeans: **chuột phải vào project cũ → Close**.
2. Chọn **File → Open Project...** → trỏ tới `<thư mục dự án đã clone/pull>` để NetBeans nhận diện cấu trúc **Java with Ant** (`build.xml`, `nbproject/`, `lib/mysql-connector-j-26.10.0.jar`).
3. Kiểm tra nhanh **Project Properties → Sources / Libraries**: dùng **JDK 17+** và có sẵn `mysql-connector-j-26.10.0.jar`.

### 2.3. Quy trình tạo nhánh làm việc riêng sau khi pull

Mỗi thành viên tạo nhánh riêng từ `main` trước khi sửa code (tránh sửa trực tiếp trên `main`):
```powershell
git checkout main
git pull origin main
git checkout -b feature/tvX-ten-chuc-nang
```
Ví dụ: `feature/tv2-tailieu`, `feature/tv4-chiase`. Sau khi làm xong:
```powershell
git add .
git commit -m "feat(tvX): mo ta ngan gon"
git push -u origin feature/tvX-ten-chuc-nang
```
Rồi mở **Pull Request** vào nhánh `main`. Khi chỉnh giao diện luôn commit **đủ cặp `.java` và `.form`**.

---

## 3. Cách cài đặt & chạy

1. Mở **XAMPP Control Panel** → **Start** dòng **MySQL** (và **Apache**).
2. Mở `http://localhost/phpmyadmin` → tab **SQL** hoặc **Import** → chạy file **`qltl.sql`**.
3. Mở **Apache NetBeans** → **File → Open Project...** → chọn `<thư mục dự án đã clone/pull>`.
4. Kiểm tra kết nối (tùy chọn): chạy `app.demo.TestKetNoi`.
5. Nhấn **Run (F6)** để mở `app.ui.DangNhapForm`.

### Tài khoản mẫu (Mật khẩu chung: `123456`)
- **`admin`** — Quản trị viên (`QUAN_TRI`): toàn quyền hệ thống.
- **`manager`** — Quản lý (`QUAN_LY`): phê duyệt, danh mục, phân quyền, nhật ký, báo cáo.
- **`employee`** — Nhân viên (`NHAN_VIEN`): quản lý, tải lên, gửi duyệt và chia sẻ tài liệu.
- **`viewer`** — Người xem (`NGUOI_XEM`): chỉ xem và tải tài liệu được cấp quyền/chia sẻ.
- **`linhchi`** — Tài khoản đang ở trạng thái **`BI_KHOA`** (dùng kiểm thử chặn đăng nhập).

## 4. Chỉnh sửa giao diện kéo thả trong NetBeans

Mở bất kỳ file nào trong `app.ui`, `app.ui.panel`, hoặc `app.ui.dialog` → chuyển sang tab **`Design`** phía trên trình soạn thảo để kéo thả, đổi chữ/cỡ chữ hoặc bấm đúp nút để sửa sự kiện.
> **Lưu ý**: Khi commit Git, luôn commit **cả 2 file `.java` và `.form` đi cùng nhau**.

## 5. Sao lưu & phục hồi CSDL

- Sao lưu: chạy `database\backup.bat` (xuất file `.sql` vào `database\backups\`).
- Phục hồi: chạy `database\restore.bat backups\ten_file.sql`.
