package app.service;

import app.dao.TaiKhoanDAO;
import app.dao.VaiTroDAO;
import app.model.TaiKhoan;
import app.model.VaiTro;
import app.util.KiemTraUtil;
import app.util.MatKhauUtil;
import java.util.List;

/**
 * Phụ trách: Thành viên 1 (TV1) - Quản lý tài khoản và vai trò.
 */
public class TaiKhoanService {

    private final TaiKhoanDAO taiKhoanDAO;
    private final VaiTroDAO vaiTroDAO;
    private final NhatKyService nhatKyService;

    public TaiKhoanService(TaiKhoanDAO taiKhoanDAO, VaiTroDAO vaiTroDAO, NhatKyService nhatKyService) {
        this.taiKhoanDAO = taiKhoanDAO;
        this.vaiTroDAO = vaiTroDAO;
        this.nhatKyService = nhatKyService;
    }

    public List<TaiKhoan> layTatCa() {
        return taiKhoanDAO.layTatCa();
    }

    public List<VaiTro> layTatCaVaiTro() {
        return vaiTroDAO.layTatCa();
    }

    public TaiKhoan taoMoi(TaiKhoan tk, char[] matKhauTho) {
        kiemTra(tk, true);
        if (KiemTraUtil.laRong(matKhauTho) || matKhauTho.length < 6) {
            throw new IllegalArgumentException("Mật khẩu phải có ít nhất 6 ký tự.");
        }
        if (taiKhoanDAO.timTheoTenDN(tk.getTenDN().trim()).isPresent()) {
            throw new IllegalArgumentException("Tên đăng nhập đã tồn tại.");
        }
        tk.setTenDN(tk.getTenDN().trim());
        String salt = MatKhauUtil.taoSalt();
        tk.setSalt(salt);
        tk.setMatKhau(MatKhauUtil.bamMatKhau(matKhauTho, salt));
        tk.setTrangThai("HOAT_DONG");
        TaiKhoan daLuu = taiKhoanDAO.them(tk);
        nhatKyService.ghi("THEM_TAI_KHOAN", "TAI_KHOAN", daLuu.getMaTk(),
                "Tạo tài khoản " + daLuu.getTenDN());
        return daLuu;
    }

    public boolean capNhat(TaiKhoan tk) {
        kiemTra(tk, false);
        boolean ok = taiKhoanDAO.sua(tk);
        if (ok) {
            nhatKyService.ghi("SUA_TAI_KHOAN", "TAI_KHOAN", tk.getMaTk(),
                    "Cập nhật tài khoản " + tk.getTenDN());
        }
        return ok;
    }

    public boolean khoaHoacMoKhoa(int maTk, boolean khoa) {
        String trangThaiMoi = khoa ? "BI_KHOA" : "HOAT_DONG";
        boolean ok = taiKhoanDAO.capNhatTrangThai(maTk, trangThaiMoi);
        if (ok) {
            nhatKyService.ghi(khoa ? "KHOA_TAI_KHOAN" : "MO_KHOA_TAI_KHOAN", "TAI_KHOAN", maTk,
                    (khoa ? "Khóa" : "Mở khóa") + " tài khoản #" + maTk);
        }
        return ok;
    }

    public boolean datLaiMatKhau(int maTk, char[] matKhauMoi) {
        if (KiemTraUtil.laRong(matKhauMoi) || matKhauMoi.length < 6) {
            throw new IllegalArgumentException("Mật khẩu đặt lại phải có ít nhất 6 ký tự.");
        }
        String saltMoi = MatKhauUtil.taoSalt();
        boolean ok = taiKhoanDAO.capNhatMatKhau(maTk, saltMoi, MatKhauUtil.bamMatKhau(matKhauMoi, saltMoi));
        if (ok) {
            nhatKyService.ghi("DAT_LAI_MAT_KHAU", "TAI_KHOAN", maTk,
                    "Đặt lại mật khẩu tài khoản #" + maTk);
        }
        return ok;
    }

    private void kiemTra(TaiKhoan tk, boolean taoMoi) {
        if (taoMoi && KiemTraUtil.laRong(tk.getTenDN())) {
            throw new IllegalArgumentException("Tên đăng nhập không được để trống.");
        }
        if (KiemTraUtil.laRong(tk.getHoTen())) {
            throw new IllegalArgumentException("Họ tên không được để trống.");
        }
        if (!KiemTraUtil.laEmailHopLe(tk.getEmail())) {
            throw new IllegalArgumentException("Email không hợp lệ.");
        }
        if (!KiemTraUtil.laSoDienThoaiHopLe(tk.getSoDT())) {
            throw new IllegalArgumentException("Số điện thoại không hợp lệ (10-11 số bắt đầu bằng 0).");
        }
    }
}
