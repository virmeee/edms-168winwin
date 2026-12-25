# Yêu cầu dự án (`QuanLyTaiLieu` — EDMS 168winwin)

- **Chuẩn tham chiếu**: `QuanLySinhVien` (NetBeans Ant + Swing + JDBC MySQL XAMPP).
- **Build tool**: NetBeans Ant (`build.xml`, `manifest.mf`, `nbproject/`, `src/`, `test/`, `lib/mysql-connector-j-26.10.0.jar`), Java 17, UTF-8.
- **Cơ sở dữ liệu**: 1 file duy nhất `qltl.sql`, CSDL `qltl` gồm đủ **11 bảng** Việt hóa không dấu (`vaitro`, `phongban`, `taikhoan`, `danhmuc`, `tailieu`, `tep_tailieu`, `phienban_tailieu`, `phanquyen`, `pheduyet`, `nhatky_hoatdong`, `chiase_tailieu`).
- **Kết nối DB**: 100% MySQL thật qua `app.db.DBConnect` (XAMPP `localhost:3306`, `root` / `""`), bỏ hoàn toàn chế độ MOCK và `config.properties`.
- **Bảo mật mật khẩu**: `SHA-256(salt + matKhau)` với cột `salt` riêng và `mat_khau CHAR(64)`, seed sẵn 6 tài khoản mẫu (`admin`, `manager`, `employee`, `viewer`, `hoangnam`, `linhchi` bị khóa) bằng `SHA2(CONCAT(salt, '123456'), 256)`; xóa `char[]` trong `finally`.
- **Kiến trúc gói**: `app.db` → `app.dao` (10 lớp JDBC `PreparedStatement` + `try-with-resources`) → `app.service` (tầng nghiệp vụ mỏng, phân quyền 3 tầng & tự động ghi nhật ký) → `app.ui` (+ `app.model`, `app.util`, `app.demo`).
- **Giao diện**: Swing chuẩn (`javax.swing.*`, System Look & Feel, bỏ FlatLaf và nút Vào nhanh Demo), đủ **20 cặp `.java` + `.form`** chuẩn NetBeans GUI Builder để kéo thả trực quan trong tab `Design`.
- **Git**: Thực hiện toàn bộ trên nhánh `refactor/mau-thay`, giữ nguyên nhánh `main`.
