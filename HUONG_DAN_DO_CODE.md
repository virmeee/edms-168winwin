# Hướng dẫn Đổ Code & Phân công Nhóm **168winwin**

Khung giao diện đã dựng sẵn **đủ 9 màn hình chính, 9 hộp thoại (JDialog), dữ liệu giả lập (Mock) chạy ngay**, và **tách sẵn tầng Repository Interface** để từng thành viên chuyển dần sang MySQL (XAMPP) mà **không làm lỗi code của các bạn khác**.

---

## 1. Bảng phân công file (TV1 → TV6)

| Thành viên | Chức năng phụ trách | File `Repository` cần viết JDBC | File `Service` & `View` liên quan |
| :--- | :--- | :--- | :--- |
| **TV1 (Lead)** | Đăng nhập, Tài khoản, Vai trò, Phòng ban, Phân quyền | `JdbcUserRepository`, `JdbcRoleRepository`, **`JdbcDepartmentRepository` (ĐÃ CÓ MẪU)**, `JdbcPermissionRepository` | `AuthService`, `UserService`, `DepartmentService`, `PermissionService`, `LoginFrame`, `UserDepartmentPanel`, `PermissionPanel`, `UserFormDialog`, `DepartmentFormDialog`, `ChangePasswordDialog` |
| **TV2** | Danh mục (2 cấp) & Quản lý tài liệu | `JdbcCategoryRepository`, `JdbcDocumentRepository` | `CategoryService`, `DocumentService`, `CategoryPanel`, `DocumentPanel`, `CategoryFormDialog`, `DocumentFormDialog` |
| **TV3** | Tải lên/tải xuống tệp & Phiên bản | `JdbcDocumentFileVersionRepository` | `FileVersionService`, `FileUtils`, `UploadDocumentDialog`, `DocumentDetailDialog` (tab Lịch sử phiên bản) |
| **TV4** | Tìm kiếm, lọc, sắp xếp & Chia sẻ | `JdbcDocumentShareRepository` | `ShareService`, `SearchSharePanel`, `ShareDocumentDialog` |
| **TV5** | Quy trình phê duyệt & Nhật ký hoạt động | `JdbcApprovalRepository`, `JdbcActivityLogRepository` | `ApprovalService`, `ActivityLogService`, `ApprovalPanel`, `ActivityLogPanel`, `ApprovalActionDialog` |
| **TV6** | Dashboard, Thống kê & Báo cáo | Dùng chung `DocumentRepository`, `UserRepository`, `CategoryRepository` | `ReportService`, `DashboardPanel`, `ReportPanel`, `seed_mysql.sql`, tài liệu báo cáo & slide |

---

## 2. Import Database MySQL / MariaDB bằng XAMPP (3 bước)

1. Mở **XAMPP Control Panel** → bấm **Start** ở dòng **MySQL** (và **Apache** nếu dùng phpMyAdmin).
2. Mở trình duyệt vào `http://localhost/phpmyadmin` → tab **Import**:
   - Import file `database/schema_mysql.sql` trước (tạo DB `edms_168winwin` và đủ 11 bảng, đã xử lý sẵn khóa ngoại vòng tròn `users` ↔ `departments`).
   - Import file `database/seed_mysql.sql` sau (dữ liệu mẫu tiếng Việt).
3. Sao chép file `config.properties.example` thành **`config.properties`** (file này đã nằm trong `.gitignore`, không bị push lên GitHub).

---

## 3. Cách đổ code MySQL cho RIÊNG module của bạn (3 bước)

Mở file mẫu **`src/main/java/com/edms/repository/jdbc/JdbcDepartmentRepository.java`** để copy cách viết.

1. Tạo class mới `Jdbc<TenModule>Repository.java` trong gói `com.edms.repository.jdbc` và `implements <TenModule>Repository`.
2. Mở `src/main/java/com/edms/service/ServiceFactory.java`, tìm đúng dòng `// TODO TVx:` của bạn rồi đổi thành:
   ```java
   if (AppConfig.isMysqlMode("document") && DatabaseConnection.testConnection()) {
       this.documentRepository = new JdbcDocumentRepository();
   } else {
       this.documentRepository = new MockDocumentRepository();
   }
   ```
3. Mở file `config.properties` trên máy bạn, đổi dòng tương ứng sang `MYSQL`, ví dụ:
   ```properties
   module.department=MYSQL
   ```
   Các module khác vẫn giữ `MOCK` nên ứng dụng vẫn chạy mượt cả khi chưa làm xong toàn bộ!

---

## 4. Sao lưu & Phục hồi CSDL

- **Sao lưu**: Chạy `database\backup.bat` → sinh file `.sql` trong `database\backups\`.
- **Phục hồi**: Chạy `database\restore.bat backups\ten_file.sql`.

---

## 5. Quy tắc chỉnh sửa file `.form` trong NetBeans & Git

- Toàn bộ **20 màn hình** (`LoginFrame`, `MainFrame`, 9 `Panel`, 9 `Dialog`) đều có cặp **`.java` + `.form`** chỉ dùng component chuẩn `javax.swing.*` để mở tab **`Design`** trong Apache NetBeans không lỗi.
- **Cách sửa giao diện**: Mở file `.java` trong NetBeans → bấm tab **`Design`** → chỉnh trực tiếp trên **Palette / Properties / Navigator**, hoặc bấm đúp nút để sửa code xử lý sự kiện.
- **Không sửa tay** đoạn code nằm trong khối `initComponents()` (`//GEN-BEGIN:initComponents` ... `//GEN-END:initComponents`) — hãy chỉnh trong tab `Design`. Nếu cần gắn icon vector hoặc style FlatLaf/badge bảng, sửa trong hàm `setupUi()` hoặc `com.edms.view.theme.UiStyler`.
- **Khi commit Git**: LUÔN commit **cả 2 file `Xxx.java` và `Xxx.form` đi cùng nhau**. Không sửa `.form` thuộc phân hệ của thành viên khác trên cùng một nhánh.

## 6. Quy tắc Git chống xung đột cho cả nhóm

- Mỗi thành viên làm trên nhánh riêng (`feature/tv2-document`, `feature/tv4-share`, ...).
- **Không tự ý sửa** `MainFrame.java`/`.form`, `pom.xml`, `schema_mysql.sql` nếu chưa báo Lead (TV1).
- Chạy `mvn clean test` (hoặc bấm `Test` trong NetBeans) trước khi mở Pull Request để đảm bảo cả 20 file `.form` hợp lệ và qua hết kiểm thử.
