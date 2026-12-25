package app.dao;

import app.db.DBConnect;
import app.model.PheDuyet;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PheDuyetDAO {

    private static final String SELECT_BASE = """
            SELECT pd.ma_pd, pd.ma_tl, tl.so_hieu, tl.tieu_de,
                   pd.nguoi_gui, ng.ho_ten AS ten_nguoi_gui,
                   pd.nguoi_duyet, nd.ho_ten AS ten_nguoi_duyet,
                   pd.trang_thai, pd.nhan_xet, pd.ngay_tao, pd.ngay_duyet
            FROM pheduyet pd
            INNER JOIN tailieu tl ON pd.ma_tl = tl.ma_tl
            INNER JOIN taikhoan ng ON pd.nguoi_gui = ng.ma_tk
            LEFT JOIN taikhoan nd ON pd.nguoi_duyet = nd.ma_tk
            """;

    public List<PheDuyet> layTatCa() {
        String sql = SELECT_BASE + " ORDER BY pd.ngay_tao DESC, pd.ma_pd DESC";
        List<PheDuyet> ds = new ArrayList<>();
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ds.add(docDong(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi truy vấn danh sách phê duyệt: " + e.getMessage(), e);
        }
        return ds;
    }

    public List<PheDuyet> layTheoTrangThai(String trangThai) {
        String sql = SELECT_BASE + " WHERE pd.trang_thai = ? ORDER BY pd.ngay_tao DESC, pd.ma_pd DESC";
        List<PheDuyet> ds = new ArrayList<>();
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, trangThai);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ds.add(docDong(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi lọc phê duyệt theo trạng thái: " + e.getMessage(), e);
        }
        return ds;
    }

    public Optional<PheDuyet> timTheoMa(int maPd) {
        String sql = SELECT_BASE + " WHERE pd.ma_pd = ?";
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, maPd);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(docDong(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi tìm yêu cầu phê duyệt #" + maPd + ": " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    public PheDuyet them(PheDuyet pd) {
        String sql = """
                INSERT INTO pheduyet (ma_tl, nguoi_gui, trang_thai, nhan_xet)
                VALUES (?, ?, ?, ?)
                """;
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, pd.getMaTl());
            ps.setInt(2, pd.getNguoiGui());
            ps.setString(3, pd.getTrangThai() == null ? "CHO_DUYET" : pd.getTrangThai());
            ps.setString(4, pd.getNhanXet());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    pd.setMaPd(keys.getInt(1));
                }
            }
            return pd;
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi gửi yêu cầu phê duyệt: " + e.getMessage(), e);
        }
    }

    public boolean capNhat(PheDuyet pd) {
        String sql = """
                UPDATE pheduyet
                SET nguoi_duyet = ?, trang_thai = ?, nhan_xet = ?, ngay_duyet = ?
                WHERE ma_pd = ?
                """;
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            if (pd.getNguoiDuyet() == null) {
                ps.setNull(1, Types.INTEGER);
            } else {
                ps.setInt(1, pd.getNguoiDuyet());
            }
            ps.setString(2, pd.getTrangThai());
            ps.setString(3, pd.getNhanXet());
            if (pd.getNgayDuyet() == null) {
                ps.setNull(4, Types.TIMESTAMP);
            } else {
                ps.setTimestamp(4, Timestamp.valueOf(pd.getNgayDuyet()));
            }
            ps.setInt(5, pd.getMaPd());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi cập nhật phê duyệt: " + e.getMessage(), e);
        }
    }

    private PheDuyet docDong(ResultSet rs) throws SQLException {
        PheDuyet pd = new PheDuyet();
        pd.setMaPd(rs.getInt("ma_pd"));
        pd.setMaTl(rs.getInt("ma_tl"));
        pd.setSoHieuTl(rs.getString("so_hieu"));
        pd.setTieuDeTl(rs.getString("tieu_de"));
        pd.setNguoiGui(rs.getInt("nguoi_gui"));
        pd.setTenNguoiGui(rs.getString("ten_nguoi_gui"));
        int nd = rs.getInt("nguoi_duyet");
        pd.setNguoiDuyet(rs.wasNull() ? null : nd);
        pd.setTenNguoiDuyet(rs.getString("ten_nguoi_duyet"));
        pd.setTrangThai(rs.getString("trang_thai"));
        pd.setNhanXet(rs.getString("nhan_xet"));
        Timestamp nt = rs.getTimestamp("ngay_tao");
        if (nt != null) {
            pd.setNgayTao(nt.toLocalDateTime());
        }
        Timestamp ndy = rs.getTimestamp("ngay_duyet");
        if (ndy != null) {
            pd.setNgayDuyet(ndy.toLocalDateTime());
        }
        return pd;
    }
}
