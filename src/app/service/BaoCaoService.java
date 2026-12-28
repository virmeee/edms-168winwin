package app.service;

import app.dao.DanhMucDAO;
import app.dao.NhatKyDAO;
import app.dao.TaiKhoanDAO;
import app.dao.TaiLieuDAO;
import app.model.LoaiVaiTro;
import app.model.NhatKyHoatDong;
import app.model.TaiKhoan;
import app.model.TaiLieu;
import app.model.TrangThaiTaiLieu;
import app.util.KiemTraUtil;
import app.util.PhienDangNhap;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Phụ trách: Thành viên 6 (TV6) - Thống kê tổng quan và báo cáo.
 * Đáp ứng đầy đủ 6.1 -> 6.5:
 *  - 6.1: Giới hạn dữ liệu theo quyền người đăng nhập; chặn báo cáo chi tiết/xuất tệp ngoài QUAN_TRI & QUAN_LY
 *  - 6.2: Kiểm tra ngày có thật (ResolverStyle.STRICT, chặn 31/02/2026), chặn ngày đầu > ngày cuối, tính cả hai đầu
 *  - 6.3: Mỗi tài liệu tính 1 lần theo ma_tl; phân biệt nhóm trùng tên bằng mã
 *  - 6.4: Tổng hợp đủ 5 trạng thái và tỷ lệ % trên tổng đã lọc
 */
public class BaoCaoService {

    private static final DateTimeFormatter NGAY_VN_NGHIEM_NGAT =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter NGAY_ISO_NGHIEM_NGAT =
            DateTimeFormatter.ofPattern("uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT);

    private final TaiLieuDAO taiLieuDAO;
    private final TaiKhoanDAO taiKhoanDAO;
    private final DanhMucDAO danhMucDAO;
    private final PhanQuyenService phanQuyenService;
    private final NhatKyDAO nhatKyDAO;

    public BaoCaoService(TaiLieuDAO taiLieuDAO, TaiKhoanDAO taiKhoanDAO, DanhMucDAO danhMucDAO) {
        this(taiLieuDAO, taiKhoanDAO, danhMucDAO, null, null);
    }

    public BaoCaoService(TaiLieuDAO taiLieuDAO,
                         TaiKhoanDAO taiKhoanDAO,
                         DanhMucDAO danhMucDAO,
                         PhanQuyenService phanQuyenService,
                         NhatKyDAO nhatKyDAO) {
        this.taiLieuDAO = taiLieuDAO;
        this.taiKhoanDAO = taiKhoanDAO;
        this.danhMucDAO = danhMucDAO;
        this.phanQuyenService = phanQuyenService;
        this.nhatKyDAO = nhatKyDAO;
    }

    public static boolean coQuyenXemBaoCao(TaiKhoan tk) {
        if (tk == null) {
            return false;
        }
        LoaiVaiTro vaiTro = LoaiVaiTro.tuMa(tk.getTenVaiTro());
        return vaiTro == LoaiVaiTro.QUAN_TRI || vaiTro == LoaiVaiTro.QUAN_LY;
    }

    public TaiKhoan kiemTraQuyenXemBaoCao() {
        TaiKhoan hienTai = yeuCauDangNhap();
        if (!coQuyenXemBaoCao(hienTai)) {
            throw new SecurityException("Chỉ Quản trị viên hoặc Quản lý mới có quyền xem báo cáo chi tiết hoặc xuất tệp.");
        }
        return hienTai;
    }

    public ThongKeTongQuan layThongKeTongQuan() {
        TaiKhoan hienTai = yeuCauDangNhap();
        LoaiVaiTro vaiTro = LoaiVaiTro.tuMa(hienTai.getTenVaiTro());
        List<TaiLieu> dsDuocXem = layTaiLieuTrongPhamVi(hienTai);

        Integer tongTaiKhoan;
        if (vaiTro == LoaiVaiTro.QUAN_TRI) {
            tongTaiKhoan = taiKhoanDAO.layTatCa().size();
        } else if (vaiTro == LoaiVaiTro.QUAN_LY && hienTai.getMaPb() != null) {
            tongTaiKhoan = (int) taiKhoanDAO.layTatCa().stream()
                    .filter(tk -> hienTai.getMaPb().equals(tk.getMaPb()))
                    .count();
        } else {
            // Không hiển thị tổng tài khoản quản trị cho Nhân viên / Người xem
            tongTaiKhoan = null;
        }

        long tongDanhMuc;
        if (vaiTro == LoaiVaiTro.QUAN_TRI || vaiTro == LoaiVaiTro.QUAN_LY) {
            tongDanhMuc = danhMucDAO.layTatCa().size();
        } else {
            tongDanhMuc = dsDuocXem.stream()
                    .map(TaiLieu::getMaDm)
                    .filter(Objects::nonNull)
                    .distinct()
                    .count();
        }

        return tinhThongKeTuDanhSach(dsDuocXem, tongTaiKhoan, tongDanhMuc);
    }

    public List<NhatKyHoatDong> layHoatDongTongQuan(int gioiHan) {
        TaiKhoan hienTai = yeuCauDangNhap();
        if (nhatKyDAO == null || gioiHan <= 0) {
            return List.of();
        }
        Set<Integer> maTlDuocXem = layTaiLieuTrongPhamVi(hienTai).stream()
                .map(TaiLieu::getMaTl)
                .collect(Collectors.toSet());
        return locHoatDongTheoQuyen(nhatKyDAO.layTatCa(), hienTai, maTlDuocXem, gioiHan);
    }

    public ThongKeTongQuan layThongKeBaoCao(LocalDate tuNgay, LocalDate denNgay) {
        TaiKhoan hienTai = kiemTraQuyenXemBaoCao();
        List<TaiLieu> ds = locTheoKhoangNgay(layTaiLieuTrongPhamVi(hienTai), tuNgay, denNgay);
        LoaiVaiTro vaiTro = LoaiVaiTro.tuMa(hienTai.getTenVaiTro());
        Integer tongTk = vaiTro == LoaiVaiTro.QUAN_TRI ? taiKhoanDAO.layTatCa().size() : null;
        long tongDm = danhMucDAO.layTatCa().size();
        return tinhThongKeTuDanhSach(ds, tongTk, tongDm);
    }

    public Map<String, Long> demTheoTrangThai(LocalDate tuNgay, LocalDate denNgay) {
        TaiKhoan hienTai = kiemTraQuyenXemBaoCao();
        List<TaiLieu> ds = locTheoKhoangNgay(layTaiLieuTrongPhamVi(hienTai), tuNgay, denNgay);
        return thongKeTheoTrangThai(ds);
    }

    public Map<String, Long> demTheoDanhMuc(LocalDate tuNgay, LocalDate denNgay) {
        TaiKhoan hienTai = kiemTraQuyenXemBaoCao();
        List<TaiLieu> ds = locTheoKhoangNgay(layTaiLieuTrongPhamVi(hienTai), tuNgay, denNgay);
        return thongKeTheoDanhMuc(ds);
    }

    public Map<String, Long> demTheoPhongBan(LocalDate tuNgay, LocalDate denNgay) {
        TaiKhoan hienTai = kiemTraQuyenXemBaoCao();
        List<TaiLieu> ds = locTheoKhoangNgay(layTaiLieuTrongPhamVi(hienTai), tuNgay, denNgay);
        return thongKeTheoPhongBan(ds);
    }

    public Map<String, Long> demTheoNguoiTao(LocalDate tuNgay, LocalDate denNgay) {
        TaiKhoan hienTai = kiemTraQuyenXemBaoCao();
        List<TaiLieu> ds = locTheoKhoangNgay(layTaiLieuTrongPhamVi(hienTai), tuNgay, denNgay);
        return thongKeTheoNguoiTao(ds);
    }

    // ==================== CÁC HÀM XỬ LÝ THUẦN (DỄ KIỂM THỬ) ====================

    public static LocalDate docNgayHopLe(String chuoi) {
        if (KiemTraUtil.laRong(chuoi)) {
            return null;
        }
        String s = chuoi.trim();
        try {
            return LocalDate.parse(s, NGAY_VN_NGHIEM_NGAT);
        } catch (DateTimeParseException ignored) {
            // Thử thêm định dạng ISO nghiêm ngặt uuuu-MM-dd
        }
        try {
            return LocalDate.parse(s, NGAY_ISO_NGHIEM_NGAT);
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException(
                    "Ngày không hợp lệ hoặc không có thật: \"" + s + "\". Vui lòng nhập theo dạng dd/MM/yyyy (ví dụ: 15/03/2026).");
        }
    }

    public static void kiemTraKhoangNgay(LocalDate tuNgay, LocalDate denNgay) {
        if (tuNgay != null && denNgay != null && tuNgay.isAfter(denNgay)) {
            throw new IllegalArgumentException("Ngày bắt đầu không được sau ngày kết thúc.");
        }
    }

    public static List<TaiLieu> khongTrungTaiLieu(List<TaiLieu> nguon) {
        if (nguon == null || nguon.isEmpty()) {
            return List.of();
        }
        List<TaiLieu> ketQua = new ArrayList<>();
        Set<Integer> daThay = new HashSet<>();
        for (TaiLieu tl : nguon) {
            if (tl == null) {
                continue;
            }
            if (tl.getMaTl() > 0) {
                if (daThay.add(tl.getMaTl())) {
                    ketQua.add(tl);
                }
            } else {
                ketQua.add(tl);
            }
        }
        return ketQua;
    }

    public static List<TaiLieu> locTheoKhoangNgay(List<TaiLieu> nguon, LocalDate tuNgay, LocalDate denNgay) {
        kiemTraKhoangNgay(tuNgay, denNgay);
        List<TaiLieu> duyNhat = khongTrungTaiLieu(nguon);
        if (duyNhat.isEmpty()) {
            return List.of();
        }
        return duyNhat.stream().filter(d -> {
            if (d.getNgayTao() == null) {
                return tuNgay == null && denNgay == null;
            }
            LocalDate ngay = d.getNgayTao().toLocalDate();
            if (tuNgay != null && ngay.isBefore(tuNgay)) {
                return false;
            }
            return denNgay == null || !ngay.isAfter(denNgay);
        }).toList();
    }

    public static List<NhatKyHoatDong> locHoatDongTheoQuyen(
            List<NhatKyHoatDong> tatCa,
            TaiKhoan hienTai,
            Set<Integer> maTaiLieuDuocXem,
            int gioiHan) {
        if (tatCa == null || tatCa.isEmpty() || hienTai == null || gioiHan <= 0) {
            return List.of();
        }
        LoaiVaiTro vaiTro = LoaiVaiTro.tuMa(hienTai.getTenVaiTro());
        List<NhatKyHoatDong> ketQua = new ArrayList<>();
        for (NhatKyHoatDong nk : tatCa) {
            if (nk == null) {
                continue;
            }
            boolean duocXem;
            if (vaiTro == LoaiVaiTro.QUAN_TRI) {
                duocXem = true;
            } else if (vaiTro == LoaiVaiTro.QUAN_LY) {
                boolean cuaMinh = nk.getMaTk() != null && nk.getMaTk() == hienTai.getMaTk();
                boolean thuocTaiLieuPhamVi = "TAI_LIEU".equalsIgnoreCase(nk.getLoaiDoiTuong())
                        && nk.getMaDoiTuong() != null
                        && maTaiLieuDuocXem != null
                        && maTaiLieuDuocXem.contains(nk.getMaDoiTuong());
                duocXem = cuaMinh || thuocTaiLieuPhamVi;
            } else {
                // Nhân viên và Người xem chỉ thấy hoạt động do chính mình thực hiện
                duocXem = nk.getMaTk() != null && nk.getMaTk() == hienTai.getMaTk();
            }
            if (duocXem) {
                ketQua.add(nk);
                if (ketQua.size() >= gioiHan) {
                    break;
                }
            }
        }
        return ketQua;
    }

    public static Map<String, Long> thongKeTheoTrangThai(List<TaiLieu> ds) {
        List<TaiLieu> duyNhat = khongTrungTaiLieu(ds);
        Map<String, Long> dem = new LinkedHashMap<>();
        for (TaiLieu tl : duyNhat) {
            String ten = tl.getTrangThai() == null ? "Không xác định" : tl.getTrangThai().getTenHienThi();
            dem.merge(ten, 1L, Long::sum);
        }
        return sapXepGiamDan(dem);
    }

    public static Map<String, Long> thongKeTheoDanhMuc(List<TaiLieu> ds) {
        return thongKeTheoNhomCoMa(
                ds,
                tl -> tl.getMaDm() == null ? "NULL" : "DM:" + tl.getMaDm(),
                TaiLieu::getTenDm,
                TaiLieu::getMaDm,
                "Chưa phân loại"
        );
    }

    public static Map<String, Long> thongKeTheoPhongBan(List<TaiLieu> ds) {
        return thongKeTheoNhomCoMa(
                ds,
                tl -> tl.getMaPb() == null ? "NULL" : "PB:" + tl.getMaPb(),
                TaiLieu::getTenPb,
                TaiLieu::getMaPb,
                "Chưa gán"
        );
    }

    public static Map<String, Long> thongKeTheoNguoiTao(List<TaiLieu> ds) {
        return thongKeTheoNhomCoMa(
                ds,
                tl -> tl.getNguoiTao() <= 0 ? "NULL" : "TK:" + tl.getNguoiTao(),
                TaiLieu::getTenNguoiTao,
                tl -> tl.getNguoiTao() <= 0 ? null : tl.getNguoiTao(),
                "Không xác định"
        );
    }

    private static Map<String, Long> thongKeTheoNhomCoMa(
            List<TaiLieu> ds,
            Function<TaiLieu, String> layKhoa,
            Function<TaiLieu, String> layTen,
            Function<TaiLieu, Integer> layMa,
            String tenMacDinh) {
        List<TaiLieu> duyNhat = khongTrungTaiLieu(ds);
        if (duyNhat.isEmpty()) {
            return new LinkedHashMap<>();
        }
        Map<String, Long> demTheoKhoa = new LinkedHashMap<>();
        Map<String, String> tenTheoKhoa = new HashMap<>();
        Map<String, Integer> maTheoKhoa = new HashMap<>();

        for (TaiLieu tl : duyNhat) {
            String khoa = layKhoa.apply(tl);
            String ten = layTen.apply(tl);
            if (ten == null || ten.isBlank()) {
                ten = tenMacDinh;
            } else {
                ten = ten.trim();
            }
            demTheoKhoa.merge(khoa, 1L, Long::sum);
            tenTheoKhoa.putIfAbsent(khoa, ten);
            maTheoKhoa.putIfAbsent(khoa, layMa.apply(tl));
        }

        // Đếm số lượng mã khác nhau có cùng tên hiển thị
        Map<String, Integer> soMaTrungTen = new HashMap<>();
        for (String ten : tenTheoKhoa.values()) {
            soMaTrungTen.merge(ten, 1, Integer::sum);
        }

        Map<String, Long> ketQua = new LinkedHashMap<>();
        for (Map.Entry<String, Long> e : demTheoKhoa.entrySet()) {
            String khoa = e.getKey();
            String ten = tenTheoKhoa.get(khoa);
            Integer ma = maTheoKhoa.get(khoa);
            String nhan = (soMaTrungTen.getOrDefault(ten, 0) > 1 && ma != null)
                    ? ten + " (Mã #" + ma + ")"
                    : ten;
            ketQua.put(nhan, e.getValue());
        }
        return sapXepGiamDan(ketQua);
    }

    public static Map<String, Long> sapXepGiamDan(Map<String, Long> duLieu) {
        if (duLieu == null || duLieu.isEmpty()) {
            return new LinkedHashMap<>();
        }
        return duLieu.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue(Comparator.reverseOrder())
                        .thenComparing(Map.Entry.comparingByKey()))
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (a, b) -> a,
                        LinkedHashMap::new
                ));
    }

    public static ThongKeTongQuan tinhThongKeTuDanhSach(List<TaiLieu> ds, Integer tongTaiKhoan, long tongDanhMuc) {
        List<TaiLieu> duyNhat = khongTrungTaiLieu(ds);
        long choDuyet = duyNhat.stream().filter(d -> d.getTrangThai() == TrangThaiTaiLieu.CHO_DUYET).count();
        long daDuyet = duyNhat.stream().filter(d -> d.getTrangThai() == TrangThaiTaiLieu.DA_DUYET).count();
        long tuChoi = duyNhat.stream().filter(d -> d.getTrangThai() == TrangThaiTaiLieu.TU_CHOI).count();
        long banNhap = duyNhat.stream().filter(d -> d.getTrangThai() == TrangThaiTaiLieu.NHAP).count();
        long luuTru = duyNhat.stream().filter(d -> d.getTrangThai() == TrangThaiTaiLieu.LUU_TRU).count();
        return new ThongKeTongQuan(
                duyNhat.size(),
                tongTaiKhoan,
                tongDanhMuc,
                choDuyet,
                daDuyet,
                tuChoi,
                banNhap,
                luuTru
        );
    }

    private TaiKhoan yeuCauDangNhap() {
        TaiKhoan hienTai = PhienDangNhap.layNguoiDungHienTai();
        if (hienTai == null) {
            throw new SecurityException("Vui lòng đăng nhập trước khi thực hiện thao tác này.");
        }
        return hienTai;
    }

    private List<TaiLieu> layTaiLieuTrongPhamVi(TaiKhoan hienTai) {
        List<TaiLieu> tatCa = khongTrungTaiLieu(taiLieuDAO.layTatCa());
        if (LoaiVaiTro.tuMa(hienTai.getTenVaiTro()) == LoaiVaiTro.QUAN_TRI || phanQuyenService == null) {
            return tatCa;
        }
        return tatCa.stream()
                .filter(tl -> phanQuyenService.coTheXem(hienTai, tl))
                .toList();
    }

    public record ThongKeTongQuan(
            long tongTaiLieu,
            Integer tongTaiKhoan,
            long tongDanhMuc,
            long choDuyet,
            long daDuyet,
            long tuChoi,
            long banNhap,
            long luuTru
    ) {
        public double tyLePheDuyet() {
            return tongTaiLieu == 0 ? 0.0 : (daDuyet * 100.0) / tongTaiLieu;
        }
    }
}
