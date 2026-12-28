package app;

import app.model.LoaiVaiTro;
import app.model.NhatKyHoatDong;
import app.model.TaiKhoan;
import app.model.TaiLieu;
import app.model.TrangThaiTaiLieu;
import app.service.BaoCaoService;
import app.util.KiemTraUtil;
import app.util.MatKhauUtil;
import app.util.NgayGioUtil;
import app.util.PhienDangNhap;
import app.util.XuatCsvUtil;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

/**
 * Chương trình kiểm thử tự động thuần Java (không cần JUnit jar):
 * 1. Xác thực đủ 20 cặp file NetBeans Matisse (.java + .form), chỉ dùng javax.swing.*
 * 2. Xác nhận không còn mã cũ (FlatLightLaf, com.edms, MockDatabase)
 * 3. Kiểm thử logic MatKhauUtil, KiemTraUtil, LoaiVaiTro, TrangThaiTaiLieu, NgayGioUtil
 */
public class KiemTraHeThong {

    private static final List<String> DANH_SACH_FORM = List.of(
            "src/app/ui/DangNhapForm",
            "src/app/ui/TrangChuForm",
            "src/app/ui/panel/TongQuanPanel",
            "src/app/ui/panel/TaiLieuPanel",
            "src/app/ui/panel/TimKiemChiaSePanel",
            "src/app/ui/panel/PheDuyetPanel",
            "src/app/ui/panel/DanhMucPanel",
            "src/app/ui/panel/NguoiDungPhongBanPanel",
            "src/app/ui/panel/PhanQuyenPanel",
            "src/app/ui/panel/NhatKyPanel",
            "src/app/ui/panel/BaoCaoPanel",
            "src/app/ui/dialog/DoiMatKhauDialog",
            "src/app/ui/dialog/TaiKhoanDialog",
            "src/app/ui/dialog/PhongBanDialog",
            "src/app/ui/dialog/DanhMucDialog",
            "src/app/ui/dialog/TaiLieuDialog",
            "src/app/ui/dialog/TaiLenTaiLieuDialog",
            "src/app/ui/dialog/ChiTietTaiLieuDialog",
            "src/app/ui/dialog/ChiaSeTaiLieuDialog",
            "src/app/ui/dialog/XuLyPheDuyetDialog"
    );

    private static int daKiemTra = 0;

    public static void main(String[] args) throws Exception {
        kiemTra20FormNetBeans();
        kiemTraKhongConMaCu();
        kiemTraMatKhauUtil();
        kiemTraValidationVaEnum();
        kiemTraNgayGioUtil();
        kiemTraBaoCaoVaXuatCsv();
        System.out.println("===================================================");
        System.out.println("KIỂM THỬ HỆ THỐNG PASS 100% (" + daKiemTra + " hạng mục)");
        System.out.println("===================================================");
    }

    private static void kiemTra(boolean dieuKien, String thongBaoLoi) {
        if (!dieuKien) {
            throw new AssertionError("FAIL: " + thongBaoLoi);
        }
        daKiemTra++;
    }

    private static void kiemTra20FormNetBeans() throws Exception {
        kiemTra(DANH_SACH_FORM.size() == 20, "Phải đủ 20 màn hình .form");
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        for (String base : DANH_SACH_FORM) {
            Path javaPath = Path.of(base + ".java");
            Path formPath = Path.of(base + ".form");
            kiemTra(Files.exists(javaPath), "Thiếu file Java: " + javaPath);
            kiemTra(Files.exists(formPath), "Thiếu file .form: " + formPath);

            String javaSrc = Files.readString(javaPath, StandardCharsets.UTF_8);
            kiemTra(javaSrc.contains("//GEN-BEGIN:initComponents"), base + " thiếu //GEN-BEGIN:initComponents");
            kiemTra(javaSrc.contains("//GEN-END:initComponents"), base + " thiếu //GEN-END:initComponents");
            kiemTra(javaSrc.contains("//GEN-BEGIN:variables"), base + " thiếu //GEN-BEGIN:variables");
            kiemTra(javaSrc.contains("//GEN-END:variables"), base + " thiếu //GEN-END:variables");

            String varsBlock = javaSrc.substring(
                    javaSrc.indexOf("//GEN-BEGIN:variables"),
                    javaSrc.indexOf("//GEN-END:variables"));

            Document doc = factory.newDocumentBuilder().parse(formPath.toFile());
            doc.getDocumentElement().normalize();
            kiemTra("Form".equals(doc.getDocumentElement().getTagName()), base + " root tag phải là <Form>");

            kiemTraNodes(base, doc.getElementsByTagName("Component"), varsBlock);
            kiemTraNodes(base, doc.getElementsByTagName("Container"), varsBlock);

            NodeList handlers = doc.getElementsByTagName("EventHandler");
            for (int i = 0; i < handlers.getLength(); i++) {
                Element el = (Element) handlers.item(i);
                String handler = el.getAttribute("handler");
                kiemTra(!handler.isBlank(), base + " có EventHandler rỗng");
                kiemTra(javaSrc.contains("private void " + handler + "("),
                        base + " thiếu hàm xử lý sự kiện: " + handler);
            }
        }
        System.out.println("[PASS] 20/20 cặp .java + .form hợp lệ chuẩn NetBeans GUI Builder.");
    }

    private static void kiemTraNodes(String base, NodeList nodes, String varsBlock) {
        for (int i = 0; i < nodes.getLength(); i++) {
            Element el = (Element) nodes.item(i);
            String cls = el.getAttribute("class");
            String name = el.getAttribute("name");
            kiemTra(cls.startsWith("javax.swing."), base + " dùng component ngoài chuẩn: " + cls);
            kiemTra(varsBlock.contains(" " + name + ";"), base + " thiếu khai báo biến: " + name);
        }
    }

    private static void kiemTraKhongConMaCu() throws Exception {
        List<String> tuCam = List.of("FlatLightLaf", "com.edms", "MockDatabase", "AppConfig");
        try (Stream<Path> walk = Files.walk(Path.of("src"))) {
            for (Path p : walk.filter(Files::isRegularFile).toList()) {
                String content = Files.readString(p, StandardCharsets.UTF_8);
                for (String s : tuCam) {
                    kiemTra(!content.contains(s), "Phát hiện chuỗi cũ '" + s + "' trong " + p);
                }
            }
        }
        System.out.println("[PASS] Không còn phụ thuộc cũ (FlatLaf / com.edms / Mock / AppConfig).");
    }

    private static void kiemTraMatKhauUtil() {
        String salt = MatKhauUtil.taoSalt();
        kiemTra(salt != null && salt.length() <= 32 && !salt.isBlank(), "Salt không hợp lệ");
        String hash = MatKhauUtil.bamMatKhau("123456".toCharArray(), salt);
        kiemTra(hash.length() == 64 && hash.matches("[0-9a-f]{64}"), "Hash SHA-256 phải là 64 ký tự hex");
        kiemTra(MatKhauUtil.xacThuc("123456".toCharArray(), salt, hash), "Xác thực mật khẩu đúng phải trả về true");
        kiemTra(!MatKhauUtil.xacThuc("sai_mk".toCharArray(), salt, hash), "Xác thực mật khẩu sai phải trả về false");
        System.out.println("[PASS] MatKhauUtil (SHA-256 + salt) hoạt động chính xác.");
    }

    private static void kiemTraValidationVaEnum() {
        kiemTra(KiemTraUtil.laEmailHopLe("admin@168winwin.vn"), "Email hợp lệ phải pass");
        kiemTra(!KiemTraUtil.laEmailHopLe("sai-email"), "Email sai phải fail");
        kiemTra(KiemTraUtil.laSoDienThoaiHopLe("0901234567"), "SĐT hợp lệ phải pass");
        kiemTra(!KiemTraUtil.laSoDienThoaiHopLe("12345"), "SĐT sai phải fail");
        kiemTra(KiemTraUtil.duoiTepHopLe("hop_dong.PDF"), "Đuôi PDF phải pass");
        kiemTra(!KiemTraUtil.duoiTepHopLe("virus.exe"), "Đuôi exe phải bị chặn");
        kiemTra(LoaiVaiTro.tuMa("QUAN_TRI") == LoaiVaiTro.QUAN_TRI, "Map LoaiVaiTro sai");
        kiemTra(TrangThaiTaiLieu.tuMa("DA_DUYET") == TrangThaiTaiLieu.DA_DUYET, "Map TrangThaiTaiLieu sai");
        System.out.println("[PASS] KiemTraUtil, LoaiVaiTro, TrangThaiTaiLieu hoạt động chính xác.");
    }

    private static void kiemTraNgayGioUtil() {
        LocalDate d = NgayGioUtil.docNgay("25/12/2026");
        kiemTra(LocalDate.of(2026, 12, 25).equals(d), "Đọc ngày dd/MM/yyyy sai");
        kiemTra("25/12/2026".equals(NgayGioUtil.dinhDangNgay(d)), "Định dạng ngày sai");
        System.out.println("[PASS] NgayGioUtil hoạt động chính xác.");
    }

    private static void kiemTraBaoCaoVaXuatCsv() throws Exception {
        // 6.1: Kiểm tra phân quyền báo cáo & lọc nhật ký theo vai trò
        TaiKhoan admin = new TaiKhoan();
        admin.setMaTk(1);
        admin.setTenVaiTro("QUAN_TRI");
        TaiKhoan manager = new TaiKhoan();
        manager.setMaTk(2);
        manager.setTenVaiTro("QUAN_LY");
        TaiKhoan viewer = new TaiKhoan();
        viewer.setMaTk(4);
        viewer.setTenVaiTro("NGUOI_XEM");

        kiemTra(BaoCaoService.coQuyenXemBaoCao(admin), "6.1: Admin phải được xem báo cáo");
        kiemTra(BaoCaoService.coQuyenXemBaoCao(manager), "6.1: Quản lý phải được xem báo cáo");
        kiemTra(!BaoCaoService.coQuyenXemBaoCao(viewer), "6.1: Người xem không được xem báo cáo chi tiết");
        kiemTra(!BaoCaoService.coQuyenXemBaoCao(null), "6.1: Chưa đăng nhập không được xem báo cáo");

        BaoCaoService bcKhongDao = new BaoCaoService(null, null, null);
        PhienDangNhap.dangNhap(viewer);
        boolean chanViewer = false;
        try {
            bcKhongDao.kiemTraQuyenXemBaoCao();
        } catch (SecurityException ex) {
            chanViewer = true;
        } finally {
            PhienDangNhap.dangXuat();
        }
        kiemTra(chanViewer, "6.1: BaoCaoService phải chặn viewer gọi báo cáo chi tiết / xuất tệp");

        NhatKyHoatDong nkAdmin = new NhatKyHoatDong();
        nkAdmin.setMaTk(1);
        nkAdmin.setLoaiDoiTuong("TAI_KHOAN");
        nkAdmin.setHanhDong("THEM_TAI_KHOAN");
        NhatKyHoatDong nkViewer = new NhatKyHoatDong();
        nkViewer.setMaTk(4);
        nkViewer.setLoaiDoiTuong("TAI_KHOAN");
        nkViewer.setHanhDong("DANG_NHAP");
        List<NhatKyHoatDong> logViewer = BaoCaoService.locHoatDongTheoQuyen(
                List.of(nkAdmin, nkViewer), viewer, Set.of(1, 2), 20);
        kiemTra(logViewer.size() == 1 && logViewer.get(0).getMaTk() == 4,
                "6.1: Viewer không được thấy nhật ký quản trị của admin");

        // 6.2: Kiểm tra ngày có thật (31/02/2026 phải báo sai), bỏ trống 1 đầu khoảng & tính cả hai đầu
        boolean chan31Thang2 = false;
        try {
            BaoCaoService.docNgayHopLe("31/02/2026");
        } catch (IllegalArgumentException ex) {
            chan31Thang2 = true;
        }
        kiemTra(chan31Thang2, "6.2: Ngày không có thật 31/02/2026 phải báo lỗi");
        kiemTra(BaoCaoService.docNgayHopLe("") == null, "6.2: Phải cho phép bỏ trống một đầu khoảng");
        kiemTra(LocalDate.of(2024, 2, 29).equals(BaoCaoService.docNgayHopLe("29/02/2024")),
                "6.2: Ngày nhuận hợp lệ 29/02/2024 phải được chấp nhận");

        boolean nemLoiNgayNguoc = false;
        try {
            BaoCaoService.kiemTraKhoangNgay(LocalDate.of(2026, 12, 31), LocalDate.of(2026, 1, 1));
        } catch (IllegalArgumentException ex) {
            nemLoiNgayNguoc = true;
        }
        kiemTra(nemLoiNgayNguoc, "6.2: BaoCaoService phải chặn ngày bắt đầu > ngày kết thúc");

        TaiLieu t1 = new TaiLieu();
        t1.setMaTl(1);
        t1.setMaDm(5);
        t1.setTenDm("Hợp đồng");
        t1.setMaPb(3);
        t1.setTenPb("Phòng Pháp chế");
        t1.setNguoiTao(2);
        t1.setTenNguoiTao("Trần Quốc Bảo");
        t1.setTrangThai(TrangThaiTaiLieu.DA_DUYET);
        t1.setNgayTao(LocalDateTime.of(2026, 1, 15, 23, 59));

        TaiLieu t2 = new TaiLieu();
        t2.setMaTl(2);
        t2.setMaDm(9);
        t2.setTenDm("Hợp đồng"); // Trùng tên danh mục nhưng khác mã (maDm = 9)
        t2.setMaPb(1);
        t2.setTenPb("Phòng Kế toán");
        t2.setNguoiTao(3);
        t2.setTenNguoiTao("Lê Thị Thu Hà");
        t2.setTrangThai(TrangThaiTaiLieu.CHO_DUYET);
        t2.setNgayTao(LocalDateTime.of(2026, 8, 20, 10, 0));

        // 6.2: Chọn hai mốc cùng ngày 15/01/2026 phải lấy đủ tài liệu tạo trong ngày đó
        List<TaiLieu> cungNgay = BaoCaoService.locTheoKhoangNgay(
                List.of(t1, t2), LocalDate.of(2026, 1, 15), LocalDate.of(2026, 1, 15));
        kiemTra(cungNgay.size() == 1 && cungNgay.get(0).getMaTl() == 1,
                "6.2: Chọn hai mốc cùng ngày phải lấy đủ tài liệu tạo trong ngày đó");

        // 6.3: Khử trùng theo ma_tl & phân biệt nhóm trùng tên bằng mã & 4 bảng cùng tổng
        List<TaiLieu> coTrung = List.of(t1, t1, t2);
        Map<String, Long> mTrangThai = BaoCaoService.thongKeTheoTrangThai(coTrung);
        Map<String, Long> mDanhMuc = BaoCaoService.thongKeTheoDanhMuc(coTrung);
        Map<String, Long> mPhongBan = BaoCaoService.thongKeTheoPhongBan(coTrung);
        Map<String, Long> mNguoiTao = BaoCaoService.thongKeTheoNguoiTao(coTrung);

        long s1 = mTrangThai.values().stream().mapToLong(Long::longValue).sum();
        long s2 = mDanhMuc.values().stream().mapToLong(Long::longValue).sum();
        long s3 = mPhongBan.values().stream().mapToLong(Long::longValue).sum();
        long s4 = mNguoiTao.values().stream().mapToLong(Long::longValue).sum();
        kiemTra(s1 == 2 && s2 == 2 && s3 == 2 && s4 == 2,
                "6.3: Mỗi tài liệu chỉ tính 1 lần và 4 bảng phải có cùng tổng");
        kiemTra(mDanhMuc.containsKey("Hợp đồng (Mã #5)") && mDanhMuc.containsKey("Hợp đồng (Mã #9)"),
                "6.3: Các nhóm trùng tên nhưng khác mã phải hiển thị tên kèm mã để phân biệt");

        // 6.4: Kiểm tra tổng & tỷ lệ phê duyệt
        BaoCaoService.ThongKeTongQuan tk = new BaoCaoService.ThongKeTongQuan(10, 6, 8, 2, 5, 1, 1, 1);
        kiemTra(Math.abs(tk.tyLePheDuyet() - 50.0) < 0.001, "6.4: Tính tỷ lệ phê duyệt sai");
        BaoCaoService.ThongKeTongQuan tkRong = new BaoCaoService.ThongKeTongQuan(0, null, 0, 0, 0, 0, 0, 0);
        kiemTra(tkRong.tyLePheDuyet() == 0.0, "6.4: Tỷ lệ phê duyệt khi 0 tài liệu phải là 0");

        // 6.5: Kiểm tra xuất CSV UTF-8 BOM, tiếng Việt, dấu phẩy & dấu ngoặc kép
        DefaultTableModel tm = new DefaultTableModel(new String[]{"Nhóm thống kê", "Số lượng tài liệu", "Tỷ lệ (%)"}, 0);
        tm.addRow(new Object[]{"Pháp chế, \"Hợp đồng\"", 4, "40.0%"});
        tm.addRow(new Object[]{"Tài chính 2026", 6, "60.0%"});
        Path tempCsv = Files.createTempFile("qltl_tv6_test_", ".csv");
        try {
            XuatCsvUtil.xuatBang(new JTable(tm), tempCsv);
            byte[] raw = Files.readAllBytes(tempCsv);
            kiemTra(raw.length >= 3 && raw[0] == (byte) 0xEF && raw[1] == (byte) 0xBB && raw[2] == (byte) 0xBF,
                    "6.5: File CSV phải có UTF-8 BOM để mở đúng tiếng Việt trong Excel");
            String noiDung = Files.readString(tempCsv, StandardCharsets.UTF_8);
            kiemTra(noiDung.contains("\"Pháp chế, \"\"Hợp đồng\"\"\",\"4\",\"40.0%\""),
                    "6.5: Escape dấu phẩy & dấu ngoặc kép CSV sai");
        } finally {
            Files.deleteIfExists(tempCsv);
        }
        System.out.println("[PASS] BaoCaoService & XuatCsvUtil (TV6 - 6.1 -> 6.5) hoạt động chính xác.");
    }
}
