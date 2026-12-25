package app.service;

import app.dao.TaiLieuDAO;
import app.dao.TepPhienBanDAO;
import app.model.PhienBanTaiLieu;
import app.model.TaiKhoan;
import app.model.TaiLieu;
import app.model.TepTaiLieu;
import app.util.KiemTraUtil;
import app.util.PhienDangNhap;
import app.util.TepUtil;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

/**
 * Phụ trách: Thành viên 3 (TV3) - Tải lên, tải xuống, mở tệp và quản lý phiên bản.
 */
public class TepPhienBanService {

    private final TepPhienBanDAO tepPhienBanDAO;
    private final TaiLieuDAO taiLieuDAO;
    private final PhanQuyenService phanQuyenService;
    private final NhatKyService nhatKyService;

    public TepPhienBanService(TepPhienBanDAO tepPhienBanDAO,
                              TaiLieuDAO taiLieuDAO,
                              PhanQuyenService phanQuyenService,
                              NhatKyService nhatKyService) {
        this.tepPhienBanDAO = tepPhienBanDAO;
        this.taiLieuDAO = taiLieuDAO;
        this.phanQuyenService = phanQuyenService;
        this.nhatKyService = nhatKyService;
    }

    public List<PhienBanTaiLieu> layDanhSachPhienBan(int maTl) {
        return tepPhienBanDAO.layPhienBanTheoTaiLieu(maTl);
    }

    public Optional<PhienBanTaiLieu> layPhienBanMoiNhat(int maTl) {
        return tepPhienBanDAO.layPhienBanMoiNhat(maTl);
    }

    public PhienBanTaiLieu taiLenPhienBanMoi(int maTl, Path tepNguon, String ghiChu) throws IOException {
        TaiLieu tl = taiLieuDAO.timTheoMa(maTl)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy tài liệu."));
        TaiKhoan hienTai = PhienDangNhap.layNguoiDungHienTai();
        if (hienTai != null && !phanQuyenService.coTheSua(hienTai, tl)) {
            throw new SecurityException("Bạn không có quyền tải tệp mới cho tài liệu này.");
        }

        int soPhienBan = tepPhienBanDAO.laySoPhienBanTiepTheo(maTl);
        TepUtil.ThongTinTep info = TepUtil.luuTep(tepNguon, soPhienBan);

        TepTaiLieu tep = new TepTaiLieu();
        tep.setMaTl(maTl);
        tep.setTenTep(info.tenTepGoc());
        tep.setDuongDan(info.duongDanTuongDoi());
        tep.setLoaiTep(info.loaiTep());
        tep.setKichThuoc(info.kichThuoc());
        tep.setMaBam(info.maBam());

        int maNguoiCapNhat = hienTai == null ? tl.getNguoiTao() : hienTai.getMaTk();
        String note = KiemTraUtil.laRong(ghiChu) ? "Tải lên phiên bản v" + soPhienBan : ghiChu.trim();
        PhienBanTaiLieu moi = tepPhienBanDAO.luuTepVaPhienBan(tep, maNguoiCapNhat, note);

        nhatKyService.ghi("TAI_LEN_PHIEN_BAN", "TAI_LIEU", maTl,
                "Tải lên v" + moi.getSoPhienBan() + " (" + moi.getTenTep() + ") cho " + tl.getSoHieu());
        return moi;
    }

    public void taiXuongPhienBan(int maTl, PhienBanTaiLieu pb, Path dich) throws IOException {
        TaiLieu tl = taiLieuDAO.timTheoMa(maTl)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy tài liệu."));
        TaiKhoan hienTai = PhienDangNhap.layNguoiDungHienTai();
        if (hienTai != null && !phanQuyenService.coTheTaiXuong(hienTai, tl)) {
            throw new SecurityException("Bạn không có quyền tải xuống tài liệu này.");
        }
        TepUtil.taiXuongTep(pb.getDuongDan(), dich);
        nhatKyService.ghi("TAI_XUONG", "TAI_LIEU", maTl,
                "Tải xuống phiên bản v" + pb.getSoPhienBan() + " của " + tl.getSoHieu());
    }

    public PhienBanTaiLieu khoiPhucPhienBan(int maTl, int maPbTl) {
        TaiLieu tl = taiLieuDAO.timTheoMa(maTl)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy tài liệu."));
        TaiKhoan hienTai = PhienDangNhap.layNguoiDungHienTai();
        if (hienTai != null && !phanQuyenService.coTheSua(hienTai, tl)) {
            throw new SecurityException("Bạn không có quyền khôi phục phiên bản tài liệu này.");
        }
        PhienBanTaiLieu cu = tepPhienBanDAO.timPhienBanTheoMa(maPbTl)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy phiên bản cần khôi phục."));

        TepTaiLieu tep = new TepTaiLieu();
        tep.setMaTl(maTl);
        tep.setTenTep(cu.getTenTep());
        tep.setDuongDan(cu.getDuongDan());
        tep.setLoaiTep(cu.getLoaiTep());
        tep.setKichThuoc(cu.getKichThuoc());
        tep.setMaBam(cu.getMaBam());

        int maNguoiCapNhat = hienTai == null ? tl.getNguoiTao() : hienTai.getMaTk();
        PhienBanTaiLieu daKhoiPhuc = tepPhienBanDAO.luuTepVaPhienBan(
                tep, maNguoiCapNhat, "Khôi phục từ phiên bản v" + cu.getSoPhienBan());

        nhatKyService.ghi("KHOI_PHUC_PHIEN_BAN", "TAI_LIEU", maTl,
                "Khôi phục v" + cu.getSoPhienBan() + " thành v" + daKhoiPhuc.getSoPhienBan() + " cho " + tl.getSoHieu());
        return daKhoiPhuc;
    }
}
