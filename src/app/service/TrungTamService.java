package app.service;

import app.dao.*;

/**
 * Trung tâm khởi tạo 10 lớp DAO JDBC (100% MySQL thật) và 11 lớp Service nghiệp vụ.
 */
public final class TrungTamService {

    private static TrungTamService instance;

    public final VaiTroDAO vaiTroDAO;
    public final PhongBanDAO phongBanDAO;
    public final TaiKhoanDAO taiKhoanDAO;
    public final PhanQuyenDAO phanQuyenDAO;
    public final NhatKyDAO nhatKyDAO;
    public final DanhMucDAO danhMucDAO;
    public final TaiLieuDAO taiLieuDAO;
    public final TepPhienBanDAO tepPhienBanDAO;
    public final ChiaSeDAO chiaSeDAO;
    public final PheDuyetDAO pheDuyetDAO;

    public final NhatKyService nhatKyService;
    public final PhanQuyenService phanQuyenService;
    public final DangNhapService dangNhapService;
    public final TaiKhoanService taiKhoanService;
    public final PhongBanService phongBanService;
    public final DanhMucService danhMucService;
    public final TaiLieuService taiLieuService;
    public final TepPhienBanService tepPhienBanService;
    public final ChiaSeService chiaSeService;
    public final PheDuyetService pheDuyetService;
    public final BaoCaoService baoCaoService;

    private TrungTamService() {
        this.vaiTroDAO = new VaiTroDAO();
        this.phongBanDAO = new PhongBanDAO();
        this.taiKhoanDAO = new TaiKhoanDAO();
        this.phanQuyenDAO = new PhanQuyenDAO();
        this.nhatKyDAO = new NhatKyDAO();
        this.danhMucDAO = new DanhMucDAO();
        this.taiLieuDAO = new TaiLieuDAO();
        this.tepPhienBanDAO = new TepPhienBanDAO();
        this.chiaSeDAO = new ChiaSeDAO();
        this.pheDuyetDAO = new PheDuyetDAO();

        this.nhatKyService = new NhatKyService(nhatKyDAO);
        this.phanQuyenService = new PhanQuyenService(phanQuyenDAO, chiaSeDAO, nhatKyService);
        this.dangNhapService = new DangNhapService(taiKhoanDAO, nhatKyService);
        this.taiKhoanService = new TaiKhoanService(taiKhoanDAO, vaiTroDAO, nhatKyService);
        this.phongBanService = new PhongBanService(phongBanDAO, nhatKyService);
        this.danhMucService = new DanhMucService(danhMucDAO, nhatKyService);
        this.taiLieuService = new TaiLieuService(taiLieuDAO, phanQuyenService, nhatKyService);
        this.tepPhienBanService = new TepPhienBanService(tepPhienBanDAO, taiLieuDAO, phanQuyenService, nhatKyService);
        this.chiaSeService = new ChiaSeService(chiaSeDAO, nhatKyService);
        this.pheDuyetService = new PheDuyetService(pheDuyetDAO, taiLieuDAO, phanQuyenService, nhatKyService);
        this.baoCaoService = new BaoCaoService(taiLieuDAO, taiKhoanDAO, danhMucDAO, phanQuyenService, nhatKyDAO);
    }

    public static synchronized TrungTamService lay() {
        if (instance == null) {
            instance = new TrungTamService();
        }
        return instance;
    }

    public static synchronized TrungTamService getInstance() {
        return lay();
    }
}
