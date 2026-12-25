package app.service;

import app.dao.DanhMucDAO;
import app.dao.TaiKhoanDAO;
import app.dao.TaiLieuDAO;
import app.model.TaiLieu;
import app.model.TrangThaiTaiLieu;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Phụ trách: Thành viên 6 (TV6) - Thống kê tổng quan và báo cáo.
 */
public class BaoCaoService {

    private final TaiLieuDAO taiLieuDAO;
    private final TaiKhoanDAO taiKhoanDAO;
    private final DanhMucDAO danhMucDAO;

    public BaoCaoService(TaiLieuDAO taiLieuDAO, TaiKhoanDAO taiKhoanDAO, DanhMucDAO danhMucDAO) {
        this.taiLieuDAO = taiLieuDAO;
        this.taiKhoanDAO = taiKhoanDAO;
        this.danhMucDAO = danhMucDAO;
    }

    public ThongKeTongQuan layThongKeTongQuan() {
        List<TaiLieu> ds = taiLieuDAO.layTatCa();
        long choDuyet = ds.stream().filter(d -> d.getTrangThai() == TrangThaiTaiLieu.CHO_DUYET).count();
        long daDuyet = ds.stream().filter(d -> d.getTrangThai() == TrangThaiTaiLieu.DA_DUYET).count();
        long tuChoi = ds.stream().filter(d -> d.getTrangThai() == TrangThaiTaiLieu.TU_CHOI).count();
        return new ThongKeTongQuan(
                ds.size(),
                taiKhoanDAO.layTatCa().size(),
                danhMucDAO.layTatCa().size(),
                choDuyet,
                daDuyet,
                tuChoi
        );
    }

    public Map<String, Long> demTheoTrangThai(LocalDate tuNgay, LocalDate denNgay) {
        return locTheoNgay(tuNgay, denNgay).stream()
                .collect(Collectors.groupingBy(
                        d -> d.getTrangThai().getTenHienThi(),
                        LinkedHashMap::new,
                        Collectors.counting()
                ));
    }

    public Map<String, Long> demTheoDanhMuc(LocalDate tuNgay, LocalDate denNgay) {
        return locTheoNgay(tuNgay, denNgay).stream()
                .collect(Collectors.groupingBy(
                        d -> d.getTenDm() == null ? "Chưa phân loại" : d.getTenDm(),
                        LinkedHashMap::new,
                        Collectors.counting()
                ));
    }

    public Map<String, Long> demTheoPhongBan(LocalDate tuNgay, LocalDate denNgay) {
        return locTheoNgay(tuNgay, denNgay).stream()
                .collect(Collectors.groupingBy(
                        d -> d.getTenPb() == null ? "Chưa gán" : d.getTenPb(),
                        LinkedHashMap::new,
                        Collectors.counting()
                ));
    }

    public Map<String, Long> demTheoNguoiTao(LocalDate tuNgay, LocalDate denNgay) {
        return locTheoNgay(tuNgay, denNgay).stream()
                .collect(Collectors.groupingBy(
                        d -> d.getTenNguoiTao() == null ? "—" : d.getTenNguoiTao(),
                        LinkedHashMap::new,
                        Collectors.counting()
                ));
    }

    private List<TaiLieu> locTheoNgay(LocalDate tuNgay, LocalDate denNgay) {
        return taiLieuDAO.layTatCa().stream().filter(d -> {
            if (d.getNgayTao() == null) {
                return true;
            }
            LocalDate ngay = d.getNgayTao().toLocalDate();
            if (tuNgay != null && ngay.isBefore(tuNgay)) {
                return false;
            }
            return denNgay == null || !ngay.isAfter(denNgay);
        }).toList();
    }

    public record ThongKeTongQuan(
            long tongTaiLieu,
            long tongTaiKhoan,
            long tongDanhMuc,
            long choDuyet,
            long daDuyet,
            long tuChoi
    ) {
    }
}
