# Tài liệu Báo cáo Đồ án & Kịch bản Slide Thuyết trình
## Hệ thống Quản lý Tài liệu Điện tử — **QuanLyTaiLieu (EDMS 168winwin)**

> Phụ trách biên soạn: **Thành viên 6 (TV6)** — Tổng quan, Báo cáo CSV, Dữ liệu mẫu (`qltl.sql`) & Tài liệu bảo vệ  
> Công nghệ: **Java 17+ · Java Swing chuẩn (`.java` + `.form` NetBeans GUI Builder) · NetBeans Ant · JDBC MySQL/MariaDB (`qltl`)**

---

## PHẦN A — DÀN Ý CHI TIẾT BÁO CÁO ĐỒ ÁN (WORD)

### Chương 1. Tổng quan đề tài
1.1. **Bối cảnh & Lý do chọn đề tài**
- Nhu cầu số hóa, lưu trữ tập trung, phân quyền truy cập, quản lý phiên bản và phê duyệt tài liệu nội bộ trong doanh nghiệp.
- Khắc phục hạn chế của lưu trữ thủ công: thất lạc tệp, nhầm phiên bản, không kiểm soát quyền xem/tải/sửa, thiếu nhật ký truy vết.

1.2. **Mục tiêu & Phạm vi hệ thống**
- Xây dựng ứng dụng Desktop quản lý trọn vòng đời tài liệu điện tử: *Tạo mới → Tải tệp & Quản lý phiên bản → Gửi phê duyệt → Chia sẻ có thời hạn → Tra cứu & Thống kê báo cáo CSV*.
- Hỗ trợ 4 nhóm vai trò: **Quản trị viên (`QUAN_TRI`)**, **Quản lý (`QUAN_LY`)**, **Nhân viên (`NHAN_VIEN`)**, **Người xem (`NGUOI_XEM`)**.

1.3. **Công nghệ & Chuẩn dự án**
- **Ngôn ngữ & IDE**: Java 17 (tương thích JDK 21), cấu trúc **Java with Ant** trên **Apache NetBeans** (`build.xml`, `manifest.mf`, `nbproject/`), bám sát mẫu `QuanLySinhVien`.
- **Giao diện**: 100% **Java Swing chuẩn (`javax.swing.*`)** gồm **20 cặp file `.java` + `.form`** kéo thả trực tiếp trong tab *Design* của NetBeans.
- **Cơ sở dữ liệu**: **MySQL / MariaDB (XAMPP)** — CSDL `qltl` (`qltl.sql`), driver `lib/mysql-connector-j-26.10.0.jar`, sử dụng `PreparedStatement` + `try-with-resources` chống SQL Injection (kèm class minh họa `app.demo.SqlInjection`).
- **Bảo mật & Kiểm thử**: Băm mật khẩu **SHA-256 + `salt`** (`MatKhauUtil`), mã băm tệp SHA-256 & kiểm tra đuôi/dung lượng tệp (`TepUtil`, `KiemTraUtil`), chương trình kiểm thử tự động `test/app/KiemTraHeThong.java`.

---

### Chương 2. Phân tích yêu cầu & Phân công nhóm (TV1 → TV6)

| Thành viên | Phân hệ phụ trách | Lớp `DAO` (`src/app/dao/`) | Lớp `Service` & `UI` liên quan |
| :--- | :--- | :--- | :--- |
| **TV1 (Lead)** | Đăng nhập, Tài khoản, Vai trò, Phòng ban, Phân quyền ACL | `VaiTroDAO`, `PhongBanDAO`, `TaiKhoanDAO`, `PhanQuyenDAO` | `DangNhapService`, `TaiKhoanService`, `PhongBanService`, `PhanQuyenService`, `DangNhapForm`, `TrangChuForm`, `NguoiDungPhongBanPanel`, `PhanQuyenPanel`, `DoiMatKhauDialog`, `TaiKhoanDialog`, `PhongBanDialog` |
| **TV2** | Danh mục 2 cấp & Quản lý tài liệu | `DanhMucDAO`, `TaiLieuDAO` | `DanhMucService`, `TaiLieuService`, `DanhMucPanel`, `TaiLieuPanel`, `DanhMucDialog`, `TaiLieuDialog` |
| **TV3** | Lưu trữ tệp & Quản lý phiên bản (JDBC transaction) | `TepPhienBanDAO` | `TepPhienBanService`, `TepUtil`, `TaiLenTaiLieuDialog`, `ChiTietTaiLieuDialog` |
| **TV4** | Tìm kiếm nâng cao & Chia sẻ có thời hạn | `ChiaSeDAO` | `ChiaSeService`, `TimKiemChiaSePanel`, `ChiaSeTaiLieuDialog` |
| **TV5** | Quy trình Phê duyệt & Nhật ký hoạt động | `PheDuyetDAO`, `NhatKyDAO` | `PheDuyetService`, `NhatKyService`, `PheDuyetPanel`, `NhatKyPanel`, `XuLyPheDuyetDialog` |
| **TV6 (Bạn)** | **Tổng quan, Báo cáo CSV, Dữ liệu mẫu & Tài liệu** | Dùng chung `TaiLieuDAO`, `TaiKhoanDAO`, `DanhMucDAO` | `BaoCaoService`, `XuatCsvUtil`, `TongQuanPanel`, `BaoCaoPanel`, `qltl.sql`, `KiemTraHeThong` |

---

### Chương 3. Thiết kế kiến trúc & Cơ sở dữ liệu (`qltl`)
3.1. **Kiến trúc 3 tầng chuẩn MVC/DAO**
- `app.ui` (20 màn hình Swing `.java` + `.form`) → `app.service` (11 lớp nghiệp vụ + `TrungTamService`) → `app.dao` (10 lớp DAO JDBC) → `app.db.DBConnect` → MySQL `qltl`.

3.2. **Thiết kế Cơ sở dữ liệu `qltl` (11 bảng tiếng Việt không dấu — `qltl.sql`)**
1. `vaitro` — 4 vai trò (`QUAN_TRI`, `QUAN_LY`, `NHAN_VIEN`, `NGUOI_XEM`).
2. `phongban` — Danh sách phòng ban (xử lý khóa ngoại vòng tròn `taikhoan ↔ phongban` bằng `ALTER TABLE`).
3. `taikhoan` — Thông tin tài khoản, tách riêng cột `salt` (32 ký tự) và `mat_khau` (SHA-256 hex 64 ký tự), trạng thái `HOAT_DONG` / `BI_KHOA`.
4. `danhmuc` — Danh mục tài liệu 2 cấp tự tham chiếu (`ma_dm_cha`).
5. `tailieu` — Thông tin tài liệu (`so_hieu` duy nhất, 5 trạng thái: `NHAP`, `CHO_DUYET`, `DA_DUYET`, `TU_CHOI`, `LUU_TRU`, đầy đủ `ngay_tao` / `ngay_cap_nhat`).
6. `tep_tailieu` — Lưu đường dẫn tệp, định dạng, dung lượng và mã băm `ma_bam`.
7. `phienban_tailieu` — Lịch sử phiên bản (`UNIQUE(ma_tl, so_phien_ban)`).
8. `phanquyen` — Bảng ACL chi tiết theo `(ma_tl, ma_tk)` với 4 quyền (`xem`, `tai_xuong`, `chinh_sua`, `quan_ly`).
9. `pheduyet` — Yêu cầu gửi duyệt, người duyệt, nhận xét và thời điểm xử lý.
10. `chiase_tailieu` — Chia sẻ tài liệu kèm hạn dùng `ngay_het_han`.
11. `nhatky_hoatdong` — Lưu vết toàn bộ thao tác đăng nhập, CRUD, phê duyệt, chia sẻ và xuất báo cáo.

*(Có sẵn 5 chỉ mục tăng tốc tìm kiếm và bộ script `database\backup.bat` / `database\restore.bat`.)*

---

### Chương 4. Thiết kế bảo mật & Phân hệ Tổng quan – Báo cáo (TV6)
4.1. **Cơ chế bảo mật & Phân quyền 3 tầng (`PhanQuyenService`)**
- **Mật khẩu**: Tạo `salt` ngẫu nhiên, băm `SHA-256(salt + matKhau)` bằng `MatKhauUtil`.
- **Chống SQL Injection**: 100% câu truy vấn trong 10 lớp DAO dùng `PreparedStatement`.
- **Phân quyền 3 tầng**: Tầng 1 theo vai trò (`LoaiVaiTro`) → Tầng 2 theo ACL chi tiết (`phanquyen`) → Tầng 3 theo chia sẻ còn hạn (`chiase_tailieu`).

4.2. **Chi tiết phân hệ TV6**
- **Màn hình Tổng quan (`TongQuanPanel`)**:
  - 6 thẻ KPI màu ngữ nghĩa: *Tổng tài liệu*, *Chờ phê duyệt*, *Đã phê duyệt (kèm tỷ lệ `%`)*, *Từ chối*, *Tổng tài khoản*, *Tổng danh mục*.
  - Bảng *Hoạt động gần đây* (20 thao tác mới nhất đọc từ `NhatKyService`) + nút *Làm mới*.
- **Màn hình Báo cáo & Thống kê (`BaoCaoPanel` + `BaoCaoService` + `XuatCsvUtil`)**:
  - Thống kê 4 tiêu chí: *Theo trạng thái*, *Theo danh mục*, *Theo phòng ban*, *Theo người tạo*, tự động cập nhật khi đổi tiêu chí và sắp xếp giảm dần theo số lượng.
  - Bộ lọc khoảng thời gian **Từ ngày – Đến ngày** (`dd/MM/yyyy` hoặc `yyyy-MM-dd`), kiểm tra lỗi ngày bắt đầu > ngày kết thúc (`kiemTraKhoangNgay`).
  - Dòng **TỔNG CỘNG (100.0%)** cuối bảng + thanh tổng hợp hiển thị tổng tài liệu, số đã duyệt (`%`), chờ duyệt và phạm vi lọc.
  - **Xuất CSV UTF-8 BOM (`XuatCsvUtil`)**: Gợi ý tên file theo loại báo cáo & ngày xuất (vd: `bao_cao_theo_danh_muc_20261225.csv`), tự bổ sung đuôi `.csv`, mở thẳng bằng Microsoft Excel không lỗi tiếng Việt, tự động ghi nhật ký `XUAT_BAO_CAO`.

---

### Chương 5. Kết quả thực nghiệm & Kiểm thử
- **Ảnh chụp giao diện**: Chụp đủ các màn hình chính khi chạy `app.ui.DangNhapForm` trên Apache NetBeans kết nối MySQL `qltl`.
- **Kiểm thử kết nối & bảo mật**: Chạy `app.demo.TestKetNoi`, `app.demo.DocDuLieu`, `app.demo.SqlInjection`.
- **Kiểm thử tự động `test/app/KiemTraHeThong.java`**:
  - Xác thực **20/20 cặp `.java` + `.form`** hợp lệ chuẩn NetBeans GUI Builder, chỉ dùng `javax.swing.*`.
  - Kiểm thử `MatKhauUtil` (SHA-256 + salt), `KiemTraUtil`, `LoaiVaiTro`, `TrangThaiTaiLieu`, `NgayGioUtil`.
  - Kiểm thử phần TV6: `BaoCaoService` (kiểm lỗi khoảng ngày ngược, lọc khoảng ngày, sắp xếp giảm dần, tính tỷ lệ phê duyệt) và `XuatCsvUtil` (UTF-8 BOM `EF BB BF`, escape dấu phẩy / ngoặc kép).

---

### Chương 6. Kết luận & Hướng phát triển
- **Kết quả đạt được**: Hoàn thiện ứng dụng Desktop 20 màn hình chạy 100% MySQL thật, cấu trúc gọn dễ mở bằng NetBeans Ant, có sao lưu/phục hồi và bộ kiểm thử tự động.
- **Hướng phát triển**: Xem trước tệp PDF trong ứng dụng, ký số tài liệu, tìm kiếm toàn văn nội dung tệp đính kèm, gửi email thông báo phê duyệt.

---

## PHẦN B — CẤU TRÚC 14 SLIDE THUYẾT TRÌNH & KỊCH BẢN DEMO TRÊN 1 MÁY

| Slide | Tiêu đề Slide | Nội dung trình bày chính | Người trình bày |
| :---: | :--- | :--- | :--- |
| **1** | **Trang bìa** | Tên đề tài *Hệ thống Quản lý Tài liệu Điện tử (`QuanLyTaiLieu`)*, nhóm **168winwin**, danh sách thành viên, GVHD | TV1 (Lead) |
| **2** | **Đặt vấn đề & Mục tiêu** | Khó khăn quản lý tài liệu thủ công → Giải pháp số hóa tập trung, phân quyền, phiên bản, phê duyệt | TV1 (Lead) |
| **3** | **Công nghệ & Chuẩn NetBeans Ant** | Java 17, Swing kéo thả 20 `.form`, NetBeans Ant, MySQL XAMPP (`qltl.sql`), Git theo nhánh | TV1 (Lead) |
| **4** | **Kiến trúc 3 tầng (UI → Service → DAO)** | Sơ đồ `app.ui` → `app.service` → `app.dao` → `DBConnect` → MySQL `qltl` | TV1 (Lead) |
| **5** | **Thiết kế CSDL `qltl` (11 bảng)** | ERD 11 bảng tiếng Việt, xử lý FK vòng tròn `taikhoan ↔ phongban`, 5 chỉ mục & `backup.bat`/`restore.bat` | TV1 / TV6 |
| **6** | **Bảo mật & Phân quyền 3 tầng** | `SHA-256 + salt`, `PreparedStatement` (`SqlInjection` demo), phân quyền Vai trò → ACL → Chia sẻ còn hạn | TV1 (Lead) |
| **7** | **Danh mục 2 cấp & Quản lý tài liệu** | `DanhMucPanel`, `TaiLieuPanel`, cây cha–con và 5 trạng thái tài liệu | TV2 |
| **8** | **Lưu trữ Tệp & Quản lý phiên bản** | `TaiLenTaiLieuDialog`, `ChiTietTaiLieuDialog`, transaction JDBC lưu `tep_tailieu` + `phienban_tailieu`, khôi phục phiên bản | TV3 |
| **9** | **Tìm kiếm nâng cao & Chia sẻ có hạn** | `TimKiemChiaSePanel`, lọc đa tiêu chí, chia sẻ kèm `ngay_het_han`, thu hồi | TV4 |
| **10** | **Quy trình Phê duyệt & Nhật ký hoạt động** | `PheDuyetPanel`, luồng `NHAP → CHO_DUYET → DA_DUYET / TU_CHOI`, truy vết `NhatKyPanel` | TV5 |
| **11** | **Tổng quan, Thống kê & Xuất CSV (TV6)** | `TongQuanPanel` (6 KPI + tỷ lệ duyệt `%` + 20 hoạt động), `BaoCaoPanel` (lọc khoảng ngày, sắp xếp giảm dần, dòng tổng cộng, CSV UTF-8 BOM + ghi log) | **TV6 (Bạn)** |
| **12** | **Demo trực tiếp trên Apache NetBeans** | Chạy trực tiếp 1 mạch liền lạc trên 1 máy (kịch bản 3 phút bên dưới) | Cả nhóm |
| **13** | **Kết quả kiểm thử (`KiemTraHeThong`)** | Chụp kết quả `KiemTraHeThong` PASS 100% (20/20 `.form`, bảo mật, báo cáo & CSV) + `TestKetNoi` | **TV6 (Bạn)** |
| **14** | **Kết luận, Hướng phát triển & Q&A** | Tổng kết kết quả, hướng mở rộng, lời cảm ơn | TV1 / TV6 |

---

### Kịch bản Demo 3 phút mượt trên 1 máy Apache NetBeans (5–6 người)
1. **Chuẩn bị trước giờ lên bục**: Bật **XAMPP MySQL** → chạy thử `app.demo.TestKetNoi` → mở sẵn **Apache NetBeans** và **Slide**.
2. **Đăng nhập `employee` (`123456`)** *(TV2 + TV3)*: Tạo 1 tài liệu mới → tải tệp đính kèm (`v1` → `v2`) → bấm **Gửi duyệt**.
3. **Đăng nhập `manager` (`123456`)** *(TV4 + TV5)*: Vào **Phê duyệt** duyệt tài liệu vừa gửi → sang **Tìm kiếm & Chia sẻ** chia sẻ cho `viewer` → mở **Nhật ký** chứng minh log đã ghi.
4. **Phần TV6 (Bạn)** *(vẫn trên tài khoản `manager` hoặc `admin`)*:
   - Mở **Tổng quan**: chỉ 6 ô KPI (ô *Đã phê duyệt* hiện cả số lượng lẫn `%`), xem bảng 20 hoạt động vừa cập nhật.
   - Mở **Báo cáo & Thống kê**: đổi tiêu chí (*Theo trạng thái → Theo danh mục → Theo phòng ban*), nhập `01/01/2026` → `30/06/2026` rồi nhấn Enter/bấm **Thống kê** để thấy bảng + thanh tổng hợp thay đổi ngay lập tức → bấm **Xuất CSV** rồi mở bằng Excel cho thấy tiếng Việt chuẩn không lỗi font → quay lại **Nhật ký** chỉ dòng `XUAT_BAO_CAO` vừa ghi!
