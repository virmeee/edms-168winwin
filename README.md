# EDMS 168winwin — Hệ thống Quản lý Tài liệu Điện tử

Ứng dụng Desktop bằng **Java Swing + FlatLaf + JDBC (MySQL / MariaDB)** cho đồ án nhóm **168winwin**.

## Chạy ngay không cần cài Database (Chế độ MOCK)

1. Yêu cầu: **JDK 17+** và **Maven** (đã tích hợp sẵn trong Apache NetBeans / IntelliJ IDEA).
2. Mở thư mục `d:\java learning\doanmon` bằng NetBeans, IntelliJ hoặc VS Code.
3. Chạy lớp chính `com.edms.Main` (hoặc chạy lệnh):
   ```powershell
   mvn compile exec:java
   ```
4. Ở màn hình **Đăng nhập**, bấm 1 trong 4 nút **Vào nhanh Demo** (mật khẩu mẫu: `123456`):
   - **Quản trị viên (`admin`)**: toàn quyền mọi màn hình.
   - **Quản lý (`manager`)**: duyệt tài liệu, xem thống kê, quản lý danh mục.
   - **Nhân viên (`employee`)**: tạo/sửa/tải lên/gửi duyệt/chia sẻ tài liệu.
   - **Người xem (`viewer`)**: xem và tải tài liệu được cấp quyền hoặc chia sẻ.

## Chạy kiểm thử tự động (JUnit 5)

```powershell
mvn clean test
```

## Xem hướng dẫn đổ code JDBC (MySQL XAMPP)

Xem chi tiết tại [HUONG_DAN_DO_CODE.md](HUONG_DAN_DO_CODE.md).
