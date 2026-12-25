package app.service;

import app.dao.TaiKhoanDAO;
import app.model.TaiKhoan;
import app.util.KiemTraUtil;
import app.util.MatKhauUtil;
import app.util.PhienDangNhap;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.Optional;

/**
 * Phụ trách: Thành viên 1 (TV1) - Đăng nhập, đổi mật khẩu, đăng xuất.
 */
public class DangNhapService {

    private final TaiKhoanDAO taiKhoanDAO;
    private final NhatKyService nhatKyService;

    public DangNhapService(TaiKhoanDAO taiKhoanDAO, NhatKyService nhatKyService) {
        this.taiKhoanDAO = taiKhoanDAO;
        this.nhatKyService = nhatKyService;
    }

    public TaiKhoan dangNhap(String tenDN, char[] matKhau) throws SQLException {
        if (KiemTraUtil.laRong(tenDN) || KiemTraUtil.laRong(matKhau)) {
            throw new IllegalArgumentException("Vui lòng nhập đầy đủ tên đăng nhập và mật khẩu.");
        }
        Optional<TaiKhoan> opt = taiKhoanDAO.dangNhap(tenDN.trim(), matKhau);
        if (opt.isEmpty()) {
            throw new IllegalArgumentException("Sai tên đăng nhập hoặc mật khẩu!");
        }
        TaiKhoan tk = opt.get();
        if (!tk.dangHoatDong()) {
            throw new IllegalStateException("Tài khoản đã bị khóa. Vui lòng liên hệ Quản trị viên.");
        }
        taiKhoanDAO.capNhatDangNhapCuoi(tk.getMaTk());
        PhienDangNhap.dangNhap(tk);
        nhatKyService.ghi("DANG_NHAP", "TAI_KHOAN", tk.getMaTk(),
                tk.getHoTen() + " đăng nhập hệ thống");
        return tk;
    }

    public void doiMatKhau(char[] matKhauCu, char[] matKhauMoi, char[] xacNhan) {
        TaiKhoan hienTai = PhienDangNhap.layNguoiDungHienTai();
        if (hienTai == null) {
            throw new IllegalStateException("Bạn chưa đăng nhập.");
        }
        if (KiemTraUtil.laRong(matKhauCu) || KiemTraUtil.laRong(matKhauMoi)) {
            throw new IllegalArgumentException("Vui lòng nhập đầy đủ mật khẩu hiện tại và mật khẩu mới.");
        }
        if (!MatKhauUtil.xacThuc(matKhauCu, hienTai.getSalt(), hienTai.getMatKhau())) {
            throw new IllegalArgumentException("Mật khẩu hiện tại không đúng.");
        }
        if (matKhauMoi.length < 6) {
            throw new IllegalArgumentException("Mật khẩu mới phải có ít nhất 6 ký tự.");
        }
        if (!Arrays.equals(matKhauMoi, xacNhan)) {
            throw new IllegalArgumentException("Xác nhận mật khẩu mới không khớp.");
        }
        String saltMoi = MatKhauUtil.taoSalt();
        String bamMoi = MatKhauUtil.bamMatKhau(matKhauMoi, saltMoi);
        taiKhoanDAO.capNhatMatKhau(hienTai.getMaTk(), saltMoi, bamMoi);
        hienTai.setSalt(saltMoi);
        hienTai.setMatKhau(bamMoi);
        nhatKyService.ghi("DOI_MAT_KHAU", "TAI_KHOAN", hienTai.getMaTk(), "Đổi mật khẩu tài khoản");
    }

    public void dangXuat() {
        TaiKhoan hienTai = PhienDangNhap.layNguoiDungHienTai();
        if (hienTai != null) {
            nhatKyService.ghi("DANG_XUAT", "TAI_KHOAN", hienTai.getMaTk(),
                    hienTai.getHoTen() + " đăng xuất");
        }
        PhienDangNhap.dangXuat();
    }
}
