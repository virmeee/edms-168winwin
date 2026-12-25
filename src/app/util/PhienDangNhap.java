package app.util;

import app.model.LoaiVaiTro;
import app.model.TaiKhoan;

/**
 * Lưu thông tin tài khoản đang đăng nhập trong phiên làm việc hiện tại.
 */
public final class PhienDangNhap {

    private static TaiKhoan nguoiDungHienTai;

    private PhienDangNhap() {
    }

    public static void dangNhap(TaiKhoan taiKhoan) {
        nguoiDungHienTai = taiKhoan;
    }

    public static void dangXuat() {
        nguoiDungHienTai = null;
    }

    public static TaiKhoan layNguoiDungHienTai() {
        return nguoiDungHienTai;
    }

    public static boolean daDangNhap() {
        return nguoiDungHienTai != null;
    }

    public static LoaiVaiTro layVaiTroHienTai() {
        if (nguoiDungHienTai == null) {
            return LoaiVaiTro.NGUOI_XEM;
        }
        return LoaiVaiTro.tuMa(nguoiDungHienTai.getTenVaiTro());
    }
}
