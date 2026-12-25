package app.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.HexFormat;

/**
 * Băm và xác thực mật khẩu bằng SHA-256(salt + matKhau) dạng hex 64 ký tự (khớp hàm SHA2 của MySQL).
 */
public final class MatKhauUtil {

    private static final SecureRandom NGAU_NHIEN = new SecureRandom();

    private MatKhauUtil() {
    }

    public static String taoSalt() {
        byte[] bytes = new byte[12]; // 24 ký tự hex, vừa cột VARCHAR(32)
        NGAU_NHIEN.nextBytes(bytes);
        return HexFormat.of().formatHex(bytes);
    }

    public static String bamSha256(String chuoi) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] b = md.digest(chuoi.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(b);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Thiếu thuật toán SHA-256", e);
        }
    }

    public static String bamMatKhau(char[] matKhau, String salt) {
        if (matKhau == null || matKhau.length == 0) {
            throw new IllegalArgumentException("Mật khẩu không được để trống.");
        }
        return bamSha256(salt + new String(matKhau));
    }

    public static boolean xacThuc(char[] matKhau, String salt, String matKhauBam) {
        if (matKhau == null || salt == null || matKhauBam == null) {
            return false;
        }
        String bamThucTe = bamSha256(salt + new String(matKhau));
        return MessageDigest.isEqual(
                bamThucTe.toLowerCase().getBytes(StandardCharsets.UTF_8),
                matKhauBam.toLowerCase().getBytes(StandardCharsets.UTF_8)
        );
    }
}
