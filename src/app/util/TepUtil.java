package app.util;

import java.awt.Desktop;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Locale;
import java.util.UUID;

/**
 * Xử lý tệp an toàn: sao chép vào storage/documents, chống path traversal, tính SHA-256.
 */
public final class TepUtil {

    public static final String THU_MUC_LUU_TRU = "storage/documents";

    private TepUtil() {
    }

    public static Path layThuMucGoc() {
        Path root = Path.of(THU_MUC_LUU_TRU).toAbsolutePath().normalize();
        try {
            Files.createDirectories(root);
        } catch (IOException ignored) {
        }
        return root;
    }

    public static Path duongDanAnToan(String duongDan) {
        if (KiemTraUtil.laRong(duongDan)) {
            throw new IllegalArgumentException("Đường dẫn tệp không hợp lệ.");
        }
        Path root = layThuMucGoc();
        Path ungVien = Path.of(duongDan);
        if (!ungVien.isAbsolute()) {
            String chuan = duongDan.replace('\\', '/');
            if (chuan.startsWith(THU_MUC_LUU_TRU + "/")) {
                chuan = chuan.substring(THU_MUC_LUU_TRU.length() + 1);
            }
            ungVien = root.resolve(chuan);
        }
        Path daChuanHoa = ungVien.toAbsolutePath().normalize();
        if (!daChuanHoa.startsWith(root)) {
            throw new SecurityException("Phát hiện đường dẫn truy cập ngoài thư mục lưu trữ!");
        }
        return daChuanHoa;
    }

    public static ThongTinTep luuTep(Path tepNguon, int soPhienBan) throws IOException {
        if (tepNguon == null || !Files.exists(tepNguon)) {
            throw new IOException("Không tìm thấy tệp nguồn.");
        }
        String tenGoc = tepNguon.getFileName().toString();
        if (!KiemTraUtil.duoiTepHopLe(tenGoc)) {
            throw new IllegalArgumentException("Định dạng tệp không hỗ trợ. Chỉ chấp nhận: "
                    + String.join(", ", KiemTraUtil.DUOI_TEP_CHO_PHEP));
        }
        long kichThuoc = Files.size(tepNguon);
        if (!KiemTraUtil.kichThuocHopLe(kichThuoc)) {
            throw new IllegalArgumentException("Dung lượng tệp phải lớn hơn 0 và tối đa 10 MB.");
        }

        String duoi = KiemTraUtil.layDuoiTep(tenGoc);
        String tenLuu = "v" + soPhienBan + "_" + UUID.randomUUID().toString().substring(0, 8) + "." + duoi;
        Path dich = duongDanAnToan(tenLuu);
        Files.copy(tepNguon, dich, StandardCopyOption.REPLACE_EXISTING);

        String maBam = tinhSha256(dich);
        String duongDanTuongDoi = THU_MUC_LUU_TRU + "/" + tenLuu;
        return new ThongTinTep(
                KiemTraUtil.chuanHoaTenTep(tenGoc),
                duongDanTuongDoi,
                duoi.toUpperCase(Locale.ROOT),
                kichThuoc,
                maBam
        );
    }

    public static String tinhSha256(Path tep) throws IOException {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            try (InputStream in = Files.newInputStream(tep)) {
                byte[] buffer = new byte[8192];
                int doc;
                while ((doc = in.read(buffer)) != -1) {
                    md.update(buffer, 0, doc);
                }
            }
            return HexFormat.of().formatHex(md.digest());
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Thiếu thuật toán SHA-256", e);
        }
    }

    public static String dinhDangKichThuoc(long bytes) {
        if (bytes < 1024) {
            return bytes + " B";
        }
        double kb = bytes / 1024.0;
        if (kb < 1024) {
            return String.format(Locale.US, "%.1f KB", kb);
        }
        return String.format(Locale.US, "%.2f MB", kb / 1024.0);
    }

    public static void taiXuongTep(String duongDanLuu, Path dich) throws IOException {
        Path nguon = duongDanAnToan(duongDanLuu);
        if (!Files.exists(nguon)) {
            throw new IOException("Không tìm thấy tệp vật lý trên đĩa (" + duongDanLuu
                    + ").\nHãy dùng chức năng \"Tải tệp lên\" để đính kèm tệp thật!");
        }
        Files.copy(nguon, dich, StandardCopyOption.REPLACE_EXISTING);
    }

    public static void moTep(String duongDanLuu) throws IOException {
        Path nguon = duongDanAnToan(duongDanLuu);
        if (!Files.exists(nguon)) {
            throw new IOException("Không tìm thấy tệp vật lý trên đĩa (" + duongDanLuu
                    + ").\nHãy dùng chức năng \"Tải tệp lên\" để đính kèm tệp thật!");
        }
        if (Desktop.isDesktopSupported()) {
            Desktop.getDesktop().open(nguon.toFile());
        } else {
            throw new IOException("Hệ thống không hỗ trợ mở tệp trực tiếp.");
        }
    }

    public record ThongTinTep(
            String tenTepGoc,
            String duongDanTuongDoi,
            String loaiTep,
            long kichThuoc,
            String maBam
    ) {
    }
}
