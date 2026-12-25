package app.dao;

import app.db.DBConnect;
import app.model.PhienBanTaiLieu;
import app.model.TepTaiLieu;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class TepPhienBanDAO {

    private static final String SELECT_BASE = """
            SELECT pb.ma_pb_tl, pb.ma_tl, pb.so_phien_ban, pb.ma_tep,
                   t.ten_tep, t.duong_dan, t.loai_tep, t.kich_thuoc, t.ma_bam,
                   pb.nguoi_cap_nhat, tk.ho_ten AS ten_nguoi_cap_nhat,
                   pb.ghi_chu_thay_doi, pb.ngay_tao
            FROM phienban_tailieu pb
            INNER JOIN tep_tailieu t ON pb.ma_tep = t.ma_tep
            INNER JOIN taikhoan tk ON pb.nguoi_cap_nhat = tk.ma_tk
            """;

    public List<PhienBanTaiLieu> layPhienBanTheoTaiLieu(int maTl) {
        String sql = SELECT_BASE + " WHERE pb.ma_tl = ? ORDER BY pb.so_phien_ban DESC";
        List<PhienBanTaiLieu> ds = new ArrayList<>();
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, maTl);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ds.add(docDong(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi truy vấn lịch sử phiên bản: " + e.getMessage(), e);
        }
        return ds;
    }

    public Optional<PhienBanTaiLieu> layPhienBanMoiNhat(int maTl) {
        String sql = SELECT_BASE + " WHERE pb.ma_tl = ? ORDER BY pb.so_phien_ban DESC LIMIT 1";
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, maTl);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(docDong(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi truy vấn phiên bản mới nhất: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    public Optional<PhienBanTaiLieu> timPhienBanTheoMa(int maPbTl) {
        String sql = SELECT_BASE + " WHERE pb.ma_pb_tl = ?";
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, maPbTl);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(docDong(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi tìm phiên bản #" + maPbTl + ": " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    public int laySoPhienBanTiepTheo(int maTl) {
        String sql = "SELECT COALESCE(MAX(so_phien_ban), 0) + 1 FROM phienban_tailieu WHERE ma_tl = ?";
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, maTl);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 1;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi tính số phiên bản tiếp theo: " + e.getMessage(), e);
        }
    }

    /**
     * Lưu đồng thời tep_tailieu và phienban_tailieu trong 1 transaction JDBC an toàn.
     */
    public PhienBanTaiLieu luuTepVaPhienBan(TepTaiLieu tep, int maNguoiCapNhat, String ghiChu) {
        String sqlTep = """
                INSERT INTO tep_tailieu (ma_tl, ten_tep, duong_dan, loai_tep, kich_thuoc, ma_bam)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        String sqlMaxVer = "SELECT COALESCE(MAX(so_phien_ban), 0) + 1 FROM phienban_tailieu WHERE ma_tl = ?";
        String sqlPb = """
                INSERT INTO phienban_tailieu (ma_tl, so_phien_ban, ma_tep, nguoi_cap_nhat, ghi_chu_thay_doi)
                VALUES (?, ?, ?, ?, ?)
                """;
        try (Connection c = DBConnect.getConnection()) {
            c.setAutoCommit(false);
            try {
                int maTepMoi;
                try (PreparedStatement ps = c.prepareStatement(sqlTep, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, tep.getMaTl());
                    ps.setString(2, tep.getTenTep());
                    ps.setString(3, tep.getDuongDan());
                    ps.setString(4, tep.getLoaiTep());
                    ps.setLong(5, tep.getKichThuoc());
                    ps.setString(6, tep.getMaBam());
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("Không lấy được mã tệp vừa thêm.");
                        }
                        maTepMoi = keys.getInt(1);
                    }
                }

                int soPhienBan;
                try (PreparedStatement ps = c.prepareStatement(sqlMaxVer)) {
                    ps.setInt(1, tep.getMaTl());
                    try (ResultSet rs = ps.executeQuery()) {
                        soPhienBan = rs.next() ? rs.getInt(1) : 1;
                    }
                }

                int maPbMoi;
                try (PreparedStatement ps = c.prepareStatement(sqlPb, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, tep.getMaTl());
                    ps.setInt(2, soPhienBan);
                    ps.setInt(3, maTepMoi);
                    ps.setInt(4, maNguoiCapNhat);
                    ps.setString(5, ghiChu);
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("Không lấy được mã phiên bản vừa thêm.");
                        }
                        maPbMoi = keys.getInt(1);
                    }
                }

                c.commit();
                return timPhienBanTheoMa(maPbMoi).orElseGet(() -> {
                    PhienBanTaiLieu pb = new PhienBanTaiLieu();
                    pb.setMaPbTl(maPbMoi);
                    pb.setMaTl(tep.getMaTl());
                    pb.setSoPhienBan(soPhienBan);
                    pb.setMaTep(maTepMoi);
                    pb.setTenTep(tep.getTenTep());
                    pb.setDuongDan(tep.getDuongDan());
                    pb.setLoaiTep(tep.getLoaiTep());
                    pb.setKichThuoc(tep.getKichThuoc());
                    pb.setMaBam(tep.getMaBam());
                    pb.setNguoiCapNhat(maNguoiCapNhat);
                    pb.setGhiChuThayDoi(ghiChu);
                    return pb;
                });
            } catch (SQLException e) {
                c.rollback();
                throw e;
            } finally {
                c.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi lưu tệp và phiên bản: " + e.getMessage(), e);
        }
    }

    private PhienBanTaiLieu docDong(ResultSet rs) throws SQLException {
        PhienBanTaiLieu pb = new PhienBanTaiLieu();
        pb.setMaPbTl(rs.getInt("ma_pb_tl"));
        pb.setMaTl(rs.getInt("ma_tl"));
        pb.setSoPhienBan(rs.getInt("so_phien_ban"));
        pb.setMaTep(rs.getInt("ma_tep"));
        pb.setTenTep(rs.getString("ten_tep"));
        pb.setDuongDan(rs.getString("duong_dan"));
        pb.setLoaiTep(rs.getString("loai_tep"));
        pb.setKichThuoc(rs.getLong("kich_thuoc"));
        pb.setMaBam(rs.getString("ma_bam"));
        pb.setNguoiCapNhat(rs.getInt("nguoi_cap_nhat"));
        pb.setTenNguoiCapNhat(rs.getString("ten_nguoi_cap_nhat"));
        pb.setGhiChuThayDoi(rs.getString("ghi_chu_thay_doi"));
        Timestamp ts = rs.getTimestamp("ngay_tao");
        if (ts != null) {
            pb.setNgayTao(ts.toLocalDateTime());
        }
        return pb;
    }
}
