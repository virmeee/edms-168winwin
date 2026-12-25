package app.service;

import app.dao.ChiaSeDAO;
import app.model.ChiaSeTaiLieu;
import app.model.TaiKhoan;
import app.util.PhienDangNhap;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Phụ trách: Thành viên 4 (TV4) - Chia sẻ tài liệu.
 */
public class ChiaSeService {

    private final ChiaSeDAO chiaSeDAO;
    private final NhatKyService nhatKyService;

    public ChiaSeService(ChiaSeDAO chiaSeDAO, NhatKyService nhatKyService) {
        this.chiaSeDAO = chiaSeDAO;
        this.nhatKyService = nhatKyService;
    }

    public List<ChiaSeTaiLieu> layTatCa() {
        return chiaSeDAO.layTatCa();
    }

    public ChiaSeTaiLieu chiaSe(int maTl, int maNguoiNhan, LocalDateTime ngayHetHan) {
        TaiKhoan hienTai = PhienDangNhap.layNguoiDungHienTai();
        if (hienTai != null && hienTai.getMaTk() == maNguoiNhan) {
            throw new IllegalArgumentException("Không cần chia sẻ tài liệu cho chính bạn.");
        }
        ChiaSeTaiLieu cs = new ChiaSeTaiLieu();
        cs.setMaTl(maTl);
        cs.setNguoiChiaSe(hienTai == null ? 1 : hienTai.getMaTk());
        cs.setNguoiNhan(maNguoiNhan);
        cs.setNgayHetHan(ngayHetHan);
        ChiaSeTaiLieu daLuu = chiaSeDAO.them(cs);
        nhatKyService.ghi("CHIA_SE", "TAI_LIEU", maTl,
                "Chia sẻ tài liệu " + daLuu.getSoHieuTl() + " cho " + daLuu.getTenNguoiNhan());
        return daLuu;
    }

    public boolean thuHoi(int maCs) {
        boolean ok = chiaSeDAO.xoa(maCs);
        if (ok) {
            nhatKyService.ghi("THU_HOI_CHIA_SE", "CHIA_SE", maCs, "Thu hồi lượt chia sẻ #" + maCs);
        }
        return ok;
    }
}
