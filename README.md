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

## Mở tab `Design` kéo thả giao diện trong Apache NetBeans

Toàn bộ **20 màn hình** (2 `JFrame`, 9 `JPanel`, 9 `JDialog`) đã có đủ cặp **`.java` + `.form`** chuẩn NetBeans GUI Builder:
1. Mở **Apache NetBeans** → **File → Open Project...** → chọn `d:\java learning\doanmon`.
2. Mở bất kỳ file nào trong `com.edms.view`, `com.edms.view.panels`, hoặc `com.edms.view.dialogs`.
3. Chuyển sang tab **`Design`** phía trên khung code để kéo thả, đổi chữ/màu/cỡ chữ trực quan qua **Palette**, **Navigator**, **Properties**, hoặc bấm đúp vào nút để nhảy thẳng tới hàm xử lý sự kiện.

## Xem hướng dẫn đổ code JDBC (MySQL XAMPP)

Xem chi tiết tại [HUONG_DAN_DO_CODE.md](HUONG_DAN_DO_CODE.md).
