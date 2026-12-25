package app.util;

import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

public final class KiemTraUtil {

    public static final long KICH_THUOC_TOI_DA = 10L * 1024 * 1024; // 10 MB
    public static final List<String> DUOI_TEP_CHO_PHEP = List.of(
            "pdf", "doc", "docx", "xls", "xlsx", "ppt", "pptx", "txt", "png", "jpg", "jpeg"
    );

    private static final Pattern MAU_EMAIL =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern MAU_SDT =
            Pattern.compile("^0\\d{9,10}$");

    private KiemTraUtil() {
    }

    public static boolean laRong(String s) {
        return s == null || s.trim().isEmpty();
    }

    public static boolean laRong(char[] c) {
        if (c == null || c.length == 0) {
            return true;
        }
        for (char ch : c) {
            if (!Character.isWhitespace(ch)) {
                return false;
            }
        }
        return true;
    }

    public static boolean laEmailHopLe(String email) {
        return !laRong(email) && MAU_EMAIL.matcher(email.trim()).matches();
    }

    public static boolean laSoDienThoaiHopLe(String sdt) {
        return laRong(sdt) || MAU_SDT.matcher(sdt.trim()).matches();
    }

    public static String layDuoiTep(String tenTep) {
        if (laRong(tenTep)) {
            return "";
        }
        int idx = tenTep.lastIndexOf('.');
        if (idx < 0 || idx == tenTep.length() - 1) {
            return "";
        }
        return tenTep.substring(idx + 1).toLowerCase(Locale.ROOT);
    }

    public static boolean duoiTepHopLe(String tenTep) {
        return DUOI_TEP_CHO_PHEP.contains(layDuoiTep(tenTep));
    }

    public static boolean kichThuocHopLe(long bytes) {
        return bytes > 0 && bytes <= KICH_THUOC_TOI_DA;
    }

    public static String chuanHoaTenTep(String tenTep) {
        if (laRong(tenTep)) {
            return "tai_lieu";
        }
        return tenTep.replaceAll("[\\\\/:*?\"<>|]", "_").trim();
    }
}
