# Kiến trúc hệ thống `QuanLyTaiLieu`

```text
src/
└── app/
    ├── db/         DBConnect.java (JDBC MySQL XAMPP qltl)
    ├── model/      11 POJO + 2 enum (LoaiVaiTro, TrangThaiTaiLieu)
    ├── util/       MatKhauUtil, PhienDangNhap, TepUtil, XuatCsvUtil, KiemTraUtil, ThongBaoUtil, NgayGioUtil
    ├── dao/        10 lớp DAO JDBC thật (PreparedStatement + try-with-resources)
    ├── service/    11 Service nghiệp vụ + TrungTamService (singleton)
    ├── demo/       TestKetNoi, SqlInjection, DocDuLieu
    └── ui/
        ├── DangNhapForm (.java/.form) — Main Class
        ├── TrangChuForm (.java/.form) — Sidebar + CardLayout
        ├── panel/  CoTheLamMoi + 9 JPanel (.java/.form)
        └── dialog/ 9 JDialog (.java/.form)
test/
└── app/
    └── KiemTraHeThong.java
```

## Luồng phụ thuộc
`app.ui` → `app.service` → `app.dao` → `app.db` → MySQL (`qltl`)
Các tầng dùng chung `app.model` và `app.util`.

## Phân quyền 3 tầng (`PhanQuyenService`)
1. Vai trò mặc định (`QUAN_TRI`, `QUAN_LY`, `NHAN_VIEN`, `NGUOI_XEM`).
2. Quyền ACL chi tiết theo từng tài liệu (`phanquyen`).
3. Chia sẻ còn hạn (`chiase_tailieu` tự cấp quyền Xem & Tải xuống).
