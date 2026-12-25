package app.service;

import app.dao.PhongBanDAO;
import app.model.PhongBan;
import app.util.KiemTraUtil;
import java.util.List;

/**
 * Phụ trách: Thành viên 1 (TV1) - Quản lý phòng ban.
 */
public class PhongBanService {

    private final PhongBanDAO phongBanDAO;
    private final NhatKyService nhatKyService;

    public PhongBanService(PhongBanDAO phongBanDAO, NhatKyService nhatKyService) {
        this.phongBanDAO = phongBanDAO;
        this.nhatKyService = nhatKyService;
    }

    public List<PhongBan> layTatCa() {
        return phongBanDAO.layTatCa();
    }

    public PhongBan taoMoi(PhongBan pb) {
        if (KiemTraUtil.laRong(pb.getTenPb())) {
            throw new IllegalArgumentException("Tên phòng ban không được để trống.");
        }
        pb.setTenPb(pb.getTenPb().trim());
        pb.setTrangThai("HOAT_DONG");
        PhongBan daLuu = phongBanDAO.them(pb);
        nhatKyService.ghi("THEM_PHONG_BAN", "PHONG_BAN", daLuu.getMaPb(),
                "Thêm phòng ban " + daLuu.getTenPb());
        return daLuu;
    }

    public boolean capNhat(PhongBan pb) {
        if (KiemTraUtil.laRong(pb.getTenPb())) {
            throw new IllegalArgumentException("Tên phòng ban không được để trống.");
        }
        pb.setTenPb(pb.getTenPb().trim());
        boolean ok = phongBanDAO.sua(pb);
        if (ok) {
            nhatKyService.ghi("SUA_PHONG_BAN", "PHONG_BAN", pb.getMaPb(),
                    "Cập nhật phòng ban " + pb.getTenPb());
        }
        return ok;
    }

    public boolean xoa(int maPb) {
        int soTk = phongBanDAO.demTaiKhoan(maPb);
        int soTl = phongBanDAO.demTaiLieu(maPb);
        if (soTk > 0 || soTl > 0) {
            throw new IllegalStateException("Không thể xóa phòng ban vì đang có "
                    + soTk + " tài khoản và " + soTl + " tài liệu tham chiếu.");
        }
        boolean ok = phongBanDAO.xoa(maPb);
        if (ok) {
            nhatKyService.ghi("XOA_PHONG_BAN", "PHONG_BAN", maPb, "Xóa phòng ban #" + maPb);
        }
        return ok;
    }
}
