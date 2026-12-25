package app.service;

import app.dao.PheDuyetDAO;
import app.dao.TaiLieuDAO;
import app.model.PheDuyet;
import app.model.TaiKhoan;
import app.model.TaiLieu;
import app.model.TrangThaiTaiLieu;
import app.util.KiemTraUtil;
import app.util.PhienDangNhap;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Phụ trách: Thành viên 5 (TV5) - Quy trình phê duyệt tài liệu.
 */
public class PheDuyetService {

    private final PheDuyetDAO pheDuyetDAO;
    private final TaiLieuDAO taiLieuDAO;
    private final PhanQuyenService phanQuyenService;
    private final NhatKyService nhatKyService;

    public PheDuyetService(PheDuyetDAO pheDuyetDAO,
                           TaiLieuDAO taiLieuDAO,
                           PhanQuyenService phanQuyenService,
                           NhatKyService nhatKyService) {
        this.pheDuyetDAO = pheDuyetDAO;
        this.taiLieuDAO = taiLieuDAO;
        this.phanQuyenService = phanQuyenService;
        this.nhatKyService = nhatKyService;
    }

    public List<PheDuyet> layTatCa() {
        return pheDuyetDAO.layTatCa();
    }

    public List<PheDuyet> layTheoTrangThai(String trangThai) {
        if (KiemTraUtil.laRong(trangThai) || "Tất cả".equalsIgnoreCase(trangThai)) {
            return pheDuyetDAO.layTatCa();
        }
        return pheDuyetDAO.layTheoTrangThai(trangThai);
    }

    public PheDuyet guiDuyet(int maTl, String ghiChu) {
        TaiLieu tl = taiLieuDAO.timTheoMa(maTl)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy tài liệu."));
        if (tl.getTrangThai() == TrangThaiTaiLieu.CHO_DUYET) {
            throw new IllegalStateException("Tài liệu đang ở trạng thái Chờ phê duyệt.");
        }
        if (tl.getTrangThai() == TrangThaiTaiLieu.LUU_TRU) {
            throw new IllegalStateException("Không thể gửi duyệt tài liệu đã ngừng sử dụng.");
        }
        TaiKhoan hienTai = PhienDangNhap.layNguoiDungHienTai();
        PheDuyet pd = new PheDuyet();
        pd.setMaTl(maTl);
        pd.setNguoiGui(hienTai == null ? tl.getNguoiTao() : hienTai.getMaTk());
        pd.setTrangThai("CHO_DUYET");
        pd.setNhanXet(KiemTraUtil.laRong(ghiChu) ? "Gửi yêu cầu phê duyệt." : ghiChu.trim());
        PheDuyet daLuu = pheDuyetDAO.them(pd);
        taiLieuDAO.capNhatTrangThai(maTl, TrangThaiTaiLieu.CHO_DUYET);
        nhatKyService.ghi("GUI_DUYET", "TAI_LIEU", maTl, "Gửi duyệt tài liệu " + tl.getSoHieu());
        return daLuu;
    }

    public void pheDuyet(int maPd, String nhanXet) {
        TaiKhoan hienTai = PhienDangNhap.layNguoiDungHienTai();
        if (hienTai == null || !phanQuyenService.coThePheDuyet(hienTai)) {
            throw new SecurityException("Chỉ Quản trị viên hoặc Quản lý mới có quyền phê duyệt.");
        }
        PheDuyet pd = pheDuyetDAO.timTheoMa(maPd)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy yêu cầu phê duyệt."));
        if (!"CHO_DUYET".equalsIgnoreCase(pd.getTrangThai())) {
            throw new IllegalStateException("Yêu cầu này đã được xử lý trước đó.");
        }
        pd.setTrangThai("DA_DUYET");
        pd.setNguoiDuyet(hienTai.getMaTk());
        pd.setNgayDuyet(LocalDateTime.now());
        pd.setNhanXet(KiemTraUtil.laRong(nhanXet) ? "Đã phê duyệt." : nhanXet.trim());
        pheDuyetDAO.capNhat(pd);
        taiLieuDAO.capNhatTrangThai(pd.getMaTl(), TrangThaiTaiLieu.DA_DUYET);
        nhatKyService.ghi("PHE_DUYET", "TAI_LIEU", pd.getMaTl(),
                "Phê duyệt tài liệu " + pd.getSoHieuTl());
    }

    public void tuChoi(int maPd, String lyDo) {
        TaiKhoan hienTai = PhienDangNhap.layNguoiDungHienTai();
        if (hienTai == null || !phanQuyenService.coThePheDuyet(hienTai)) {
            throw new SecurityException("Chỉ Quản trị viên hoặc Quản lý mới có quyền từ chối duyệt.");
        }
        if (KiemTraUtil.laRong(lyDo)) {
            throw new IllegalArgumentException("Vui lòng nhập lý do từ chối phê duyệt.");
        }
        PheDuyet pd = pheDuyetDAO.timTheoMa(maPd)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy yêu cầu phê duyệt."));
        if (!"CHO_DUYET".equalsIgnoreCase(pd.getTrangThai())) {
            throw new IllegalStateException("Yêu cầu này đã được xử lý trước đó.");
        }
        pd.setTrangThai("TU_CHOI");
        pd.setNguoiDuyet(hienTai.getMaTk());
        pd.setNgayDuyet(LocalDateTime.now());
        pd.setNhanXet(lyDo.trim());
        pheDuyetDAO.capNhat(pd);
        taiLieuDAO.capNhatTrangThai(pd.getMaTl(), TrangThaiTaiLieu.TU_CHOI);
        nhatKyService.ghi("TU_CHOI", "TAI_LIEU", pd.getMaTl(),
                "Từ chối tài liệu " + pd.getSoHieuTl() + ": " + lyDo.trim());
    }
}
