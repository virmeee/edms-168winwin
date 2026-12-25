package app.service;

import app.dao.TaiLieuDAO;
import app.model.TaiKhoan;
import app.model.TaiLieu;
import app.model.TrangThaiTaiLieu;
import app.util.KiemTraUtil;
import app.util.PhienDangNhap;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Phụ trách: Thành viên 2 (TV2) - Quản lý tài liệu điện tử.
 */
public class TaiLieuService {

    private final TaiLieuDAO taiLieuDAO;
    private final PhanQuyenService phanQuyenService;
    private final NhatKyService nhatKyService;

    public TaiLieuService(TaiLieuDAO taiLieuDAO,
                          PhanQuyenService phanQuyenService,
                          NhatKyService nhatKyService) {
        this.taiLieuDAO = taiLieuDAO;
        this.phanQuyenService = phanQuyenService;
        this.nhatKyService = nhatKyService;
    }

    public List<TaiLieu> layTaiLieuDuocXem() {
        TaiKhoan hienTai = PhienDangNhap.layNguoiDungHienTai();
        return taiLieuDAO.layTatCa().stream()
                .filter(tl -> hienTai == null || phanQuyenService.coTheXem(hienTai, tl))
                .toList();
    }

    public List<TaiLieu> layTatCa() {
        return taiLieuDAO.layTatCa();
    }

    public Optional<TaiLieu> timTheoMa(int maTl) {
        return taiLieuDAO.timTheoMa(maTl);
    }

    public List<TaiLieu> timKiem(String tuKhoa, Integer maDm, Integer maPb,
                                 TrangThaiTaiLieu trangThai, LocalDate tuNgay, LocalDate denNgay) {
        TaiKhoan hienTai = PhienDangNhap.layNguoiDungHienTai();
        return taiLieuDAO.timKiem(tuKhoa, maDm, maPb, trangThai, tuNgay, denNgay).stream()
                .filter(tl -> hienTai == null || phanQuyenService.coTheXem(hienTai, tl))
                .toList();
    }

    public TaiLieu taoMoi(TaiLieu tl) {
        kiemTra(tl, true);
        String soHieu = tl.getSoHieu().trim().toUpperCase();
        if (taiLieuDAO.timTheoSoHieu(soHieu).isPresent()) {
            throw new IllegalArgumentException("Số hiệu tài liệu \"" + soHieu + "\" đã tồn tại.");
        }
        TaiKhoan hienTai = PhienDangNhap.layNguoiDungHienTai();
        if (hienTai != null) {
            tl.setNguoiTao(hienTai.getMaTk());
            if (tl.getMaPb() == null) {
                tl.setMaPb(hienTai.getMaPb());
            }
        }
        tl.setSoHieu(soHieu);
        tl.setTieuDe(tl.getTieuDe().trim());
        if (tl.getTrangThai() == null) {
            tl.setTrangThai(TrangThaiTaiLieu.NHAP);
        }
        TaiLieu daLuu = taiLieuDAO.them(tl);
        nhatKyService.ghi("THEM_TAI_LIEU", "TAI_LIEU", daLuu.getMaTl(),
                "Thêm tài liệu " + daLuu.getSoHieu() + " - " + daLuu.getTieuDe());
        return daLuu;
    }

    public boolean capNhat(TaiLieu tl) {
        TaiKhoan hienTai = PhienDangNhap.layNguoiDungHienTai();
        if (hienTai != null && !phanQuyenService.coTheSua(hienTai, tl)) {
            throw new SecurityException("Bạn không có quyền chỉnh sửa tài liệu này.");
        }
        kiemTra(tl, false);
        tl.setTieuDe(tl.getTieuDe().trim());
        boolean ok = taiLieuDAO.sua(tl);
        if (ok) {
            nhatKyService.ghi("SUA_TAI_LIEU", "TAI_LIEU", tl.getMaTl(),
                    "Cập nhật thông tin tài liệu " + tl.getSoHieu());
        }
        return ok;
    }

    public boolean ngungSuDung(int maTl) {
        TaiLieu tl = taiLieuDAO.timTheoMa(maTl)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy tài liệu."));
        TaiKhoan hienTai = PhienDangNhap.layNguoiDungHienTai();
        if (hienTai != null && !phanQuyenService.coTheQuanLy(hienTai, tl)
                && tl.getNguoiTao() != hienTai.getMaTk()) {
            throw new SecurityException("Bạn không có quyền ngừng sử dụng tài liệu này.");
        }
        boolean ok = taiLieuDAO.capNhatTrangThai(maTl, TrangThaiTaiLieu.LUU_TRU);
        if (ok) {
            nhatKyService.ghi("LUU_TRU_TAI_LIEU", "TAI_LIEU", maTl,
                    "Ngừng sử dụng tài liệu " + tl.getSoHieu());
        }
        return ok;
    }

    private void kiemTra(TaiLieu tl, boolean taoMoi) {
        if (taoMoi && KiemTraUtil.laRong(tl.getSoHieu())) {
            throw new IllegalArgumentException("Số hiệu tài liệu không được để trống.");
        }
        if (KiemTraUtil.laRong(tl.getTieuDe())) {
            throw new IllegalArgumentException("Tiêu đề tài liệu không được để trống.");
        }
    }
}
