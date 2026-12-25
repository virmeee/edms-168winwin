package app;

import app.model.LoaiVaiTro;
import app.model.TrangThaiTaiLieu;
import app.util.KiemTraUtil;
import app.util.MatKhauUtil;
import app.util.NgayGioUtil;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Stream;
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
}
