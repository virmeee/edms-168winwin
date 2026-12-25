package app.service;

import app.dao.NhatKyDAO;
import app.model.NhatKyHoatDong;
import app.model.TaiKhoan;
import app.util.PhienDangNhap;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Phụ trách: Thành viên 5 (TV5) - Ghi và tra cứu nhật ký hoạt động (chỉ đọc đối với người dùng).
 */
public class NhatKyService {

    private final NhatKyDAO nhatKyDAO;

    public NhatKyService(NhatKyDAO nhatKyDAO) {
        this.nhatKyDAO = nhatKyDAO;
    }

    public void ghi(String hanhDong, String loaiDoiTuong, Integer maDoiTuong, String chiTiet) {
        NhatKyHoatDong nk = new NhatKyHoatDong();
        TaiKhoan hienTai = PhienDangNhap.layNguoiDungHienTai();
        nk.setMaTk(hienTai == null ? null : hienTai.getMaTk());
        nk.setHanhDong(hanhDong);
        nk.setLoaiDoiTuong(loaiDoiTuong);
        nk.setMaDoiTuong(maDoiTuong);
        nk.setChiTiet(chiTiet);
        nk.setNgayTao(LocalDateTime.now());
        nhatKyDAO.them(nk);
    }

    public List<NhatKyHoatDong> layTatCa() {
        return nhatKyDAO.layTatCa();
    }

    public List<NhatKyHoatDong> timKiem(String hanhDong, String tuKhoa) {
        return nhatKyDAO.timKiem(hanhDong, tuKhoa);
    }
}
