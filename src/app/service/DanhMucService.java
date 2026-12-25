package app.service;

import app.dao.DanhMucDAO;
import app.model.DanhMuc;
import app.model.TaiKhoan;
import app.util.KiemTraUtil;
import app.util.PhienDangNhap;
import java.util.List;

/**
 * Phụ trách: Thành viên 2 (TV2) - Quản lý danh mục tối đa 2 cấp (Cha -> Con).
 */
public class DanhMucService {

    private final DanhMucDAO danhMucDAO;
    private final NhatKyService nhatKyService;

    public DanhMucService(DanhMucDAO danhMucDAO, NhatKyService nhatKyService) {
        this.danhMucDAO = danhMucDAO;
        this.nhatKyService = nhatKyService;
    }

    public List<DanhMuc> layTatCa() {
        return danhMucDAO.layTatCa();
    }

    public List<DanhMuc> layDanhMucGoc() {
        return danhMucDAO.layTatCa().stream()
                .filter(dm -> dm.getMaDmCha() == null)
                .toList();
    }

    public DanhMuc taoMoi(DanhMuc dm) {
        kiemTra(dm, null);
        TaiKhoan hienTai = PhienDangNhap.layNguoiDungHienTai();
        dm.setNguoiTao(hienTai == null ? null : hienTai.getMaTk());
        dm.setTenDm(dm.getTenDm().trim());
        DanhMuc daLuu = danhMucDAO.them(dm);
        nhatKyService.ghi("THEM_DANH_MUC", "DANH_MUC", daLuu.getMaDm(),
                "Thêm danh mục " + daLuu.getTenDm());
        return daLuu;
    }

    public boolean capNhat(DanhMuc dm) {
        kiemTra(dm, dm.getMaDm());
        dm.setTenDm(dm.getTenDm().trim());
        boolean ok = danhMucDAO.sua(dm);
        if (ok) {
            nhatKyService.ghi("SUA_DANH_MUC", "DANH_MUC", dm.getMaDm(),
                    "Cập nhật danh mục " + dm.getTenDm());
        }
        return ok;
    }

    public boolean xoa(int maDm) {
        int soCon = danhMucDAO.demDanhMucCon(maDm);
        if (soCon > 0) {
            throw new IllegalStateException("Không thể xóa danh mục cha vì đang có " + soCon + " danh mục con.");
        }
        int soTl = danhMucDAO.demTaiLieu(maDm);
        if (soTl > 0) {
            throw new IllegalStateException("Không thể xóa danh mục vì đang có " + soTl + " tài liệu thuộc danh mục này.");
        }
        boolean ok = danhMucDAO.xoa(maDm);
        if (ok) {
            nhatKyService.ghi("XOA_DANH_MUC", "DANH_MUC", maDm, "Xóa danh mục #" + maDm);
        }
        return ok;
    }

    private void kiemTra(DanhMuc dm, Integer maTuThan) {
        if (KiemTraUtil.laRong(dm.getTenDm())) {
            throw new IllegalArgumentException("Tên danh mục không được để trống.");
        }
        Integer maCha = dm.getMaDmCha();
        if (maCha != null) {
            if (maTuThan != null && maTuThan.equals(maCha)) {
                throw new IllegalArgumentException("Danh mục không thể tự làm danh mục cha của chính nó.");
            }
            DanhMuc cha = danhMucDAO.timTheoMa(maCha)
                    .orElseThrow(() -> new IllegalArgumentException("Danh mục cha không tồn tại."));
            if (cha.getMaDmCha() != null) {
                throw new IllegalArgumentException("Hệ thống chỉ hỗ trợ tối đa 2 cấp danh mục (Cha -> Con).");
            }
        }
    }
}
