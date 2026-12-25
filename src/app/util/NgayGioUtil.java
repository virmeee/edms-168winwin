package app.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public final class NgayGioUtil {

    public static final DateTimeFormatter DINH_DANG_NGAY = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    public static final DateTimeFormatter DINH_DANG_NGAY_GIO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private NgayGioUtil() {
    }

    public static String dinhDangNgay(LocalDate date) {
        return date == null ? "" : date.format(DINH_DANG_NGAY);
    }

    public static String dinhDangNgayGio(LocalDateTime dateTime) {
        return dateTime == null ? "" : dateTime.format(DINH_DANG_NGAY_GIO);
    }

    public static LocalDate docNgay(String chuoi) {
        if (KiemTraUtil.laRong(chuoi)) {
            return null;
        }
        String s = chuoi.trim();
        try {
            return LocalDate.parse(s, DINH_DANG_NGAY);
        } catch (DateTimeParseException e) {
            return LocalDate.parse(s); // Hỗ trợ yyyy-MM-dd
        }
    }
}
