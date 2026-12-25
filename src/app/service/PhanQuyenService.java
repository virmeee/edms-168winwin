package app.service;

import app.dao.ChiaSeDAO;
import app.dao.PhanQuyenDAO;
import app.model.LoaiVaiTro;
import app.model.PhanQuyen;
import app.model.TaiKhoan;
import app.model.TaiLieu;
import java.util.List;
import java.util.Optional;

/**
 * Phụ trách: Thành viên 1 (TV1) - Phân quyền 3 tầng ở tầng nghiệp vụ:
 *  - Tầng 1: Vai trò mặc định (QUAN_TRI, QUAN_LY, NHAN_VIEN, NGUOI_XEM)
 *  - Tầng 2: Quyền ACL chi tiết trong bảng phanquyen
 *  - Tầng 3: Chia sẻ còn hạn trong bảng chiase_tailieu (tự cấp Xem & Tải xuống)
 */
public class PhanQuyenService {

    private final PhanQuyenDAO phanQuyenDAO;
    private final ChiaSeDAO chiaSeDAO;
    private final NhatKyService nhatKyService;

    public PhanQuyenService(PhanQuyenDAO phanQuyenDAO,
                            ChiaSeDAO chiaSeDAO,
                            NhatKyService nhatKyService) {
        this.phanQuyenDAO = phanQuyenDAO;
        this.chiaSeDAO = chiaSeDAO;
        this.nhatKyService = nhatKyService;
    }

    public boolean coTheXem(TaiKhoan tk, TaiLieu tl) {
        if (tk == null || tl == null) {
            return false;
        }
        LoaiVaiTro vaiTro = LoaiVaiTro.tuMa(tk.getTenVaiTro());
        if (vaiTro == LoaiVaiTro.QUAN_TRI || tl.getNguoiTao() == tk.getMaTk()) {
            return true;
        }
        if (vaiTro == LoaiVaiTro.QUAN_LY && tk.getMaPb() != null
                && tk.getMaPb().equals(tl.getMaPb())) {
            return true;
        }
        Optional<PhanQuyen> acl = phanQuyenDAO.timTheoTaiLieuVaTaiKhoan(tl.getMaTl(), tk.getMaTk());
        if (acl.isPresent() && acl.get().isXem()) {
            return true;
        }
        if (!chiaSeDAO.layChiaSeConHanChoNguoiDung(tl.getMaTl(), tk.getMaTk()).isEmpty()) {
            return true;
        }
        return vaiTro == LoaiVaiTro.NHAN_VIEN && tl.getMaPb() != null
                && tl.getMaPb().equals(tk.getMaPb());
    }

    public boolean coTheTaiXuong(TaiKhoan tk, TaiLieu tl) {
        if (tk == null || tl == null) {
            return false;
        }
        LoaiVaiTro vaiTro = LoaiVaiTro.tuMa(tk.getTenVaiTro());
        if (vaiTro == LoaiVaiTro.QUAN_TRI || tl.getNguoiTao() == tk.getMaTk()) {
            return true;
        }
        if (vaiTro == LoaiVaiTro.QUAN_LY && tk.getMaPb() != null
                && tk.getMaPb().equals(tl.getMaPb())) {
            return true;
        }
        Optional<PhanQuyen> acl = phanQuyenDAO.timTheoTaiLieuVaTaiKhoan(tl.getMaTl(), tk.getMaTk());
        if (acl.isPresent() && acl.get().isTaiXuong()) {
            return true;
        }
        return !chiaSeDAO.layChiaSeConHanChoNguoiDung(tl.getMaTl(), tk.getMaTk()).isEmpty();
    }

    public boolean coTheSua(TaiKhoan tk, TaiLieu tl) {
        if (tk == null || tl == null) {
            return false;
        }
        LoaiVaiTro vaiTro = LoaiVaiTro.tuMa(tk.getTenVaiTro());
        if (vaiTro == LoaiVaiTro.QUAN_TRI || tl.getNguoiTao() == tk.getMaTk()) {
            return true;
        }
        if (vaiTro == LoaiVaiTro.QUAN_LY && tk.getMaPb() != null
                && tk.getMaPb().equals(tl.getMaPb())) {
            return true;
        }
        Optional<PhanQuyen> acl = phanQuyenDAO.timTheoTaiLieuVaTaiKhoan(tl.getMaTl(), tk.getMaTk());
        return acl.isPresent() && acl.get().isChinhSua();
    }

    public boolean coTheQuanLy(TaiKhoan tk, TaiLieu tl) {
        if (tk == null || tl == null) {
            return false;
        }
        LoaiVaiTro vaiTro = LoaiVaiTro.tuMa(tk.getTenVaiTro());
        if (vaiTro == LoaiVaiTro.QUAN_TRI) {
            return true;
        }
        if (vaiTro == LoaiVaiTro.QUAN_LY && tk.getMaPb() != null
                && tk.getMaPb().equals(tl.getMaPb())) {
            return true;
        }
        Optional<PhanQuyen> acl = phanQuyenDAO.timTheoTaiLieuVaTaiKhoan(tl.getMaTl(), tk.getMaTk());
        return acl.isPresent() && acl.get().isQuanLy();
    }

    public boolean coThePheDuyet(TaiKhoan tk) {
        if (tk == null) {
            return false;
        }
        LoaiVaiTro vaiTro = LoaiVaiTro.tuMa(tk.getTenVaiTro());
        return vaiTro == LoaiVaiTro.QUAN_TRI || vaiTro == LoaiVaiTro.QUAN_LY;
    }

    public boolean coTheQuanLyTaiKhoan(TaiKhoan tk) {
        return tk != null && LoaiVaiTro.tuMa(tk.getTenVaiTro()) == LoaiVaiTro.QUAN_TRI;
    }

    public boolean coTheQuanLyDanhMuc(TaiKhoan tk) {
        if (tk == null) {
            return false;
        }
        LoaiVaiTro vaiTro = LoaiVaiTro.tuMa(tk.getTenVaiTro());
        return vaiTro == LoaiVaiTro.QUAN_TRI || vaiTro == LoaiVaiTro.QUAN_LY;
    }

    public List<PhanQuyen> layTatCa() {
        return phanQuyenDAO.layTatCa();
    }

    public List<PhanQuyen> layTheoTaiLieu(int maTl) {
        return phanQuyenDAO.layTheoTaiLieu(maTl);
    }

    public PhanQuyen luuHoacCapNhat(PhanQuyen pq) {
        PhanQuyen daLuu = phanQuyenDAO.luuHoacCapNhat(pq);
        nhatKyService.ghi("CAP_NHAT_QUYEN", "TAI_LIEU", daLuu.getMaTl(),
                "Cập nhật quyền cho " + daLuu.getHoTenTk() + " trên " + daLuu.getSoHieuTl());
        return daLuu;
    }

    public boolean xoa(int maPq) {
        boolean ok = phanQuyenDAO.xoa(maPq);
        if (ok) {
            nhatKyService.ghi("THU_HOI_QUYEN", "PHAN_QUYEN", maPq,
                    "Thu hồi quyền truy cập #" + maPq);
        }
        return ok;
    }
}
