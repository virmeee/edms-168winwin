package app.dao;

import app.db.DBConnect;
import app.model.DanhMuc;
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

public class DanhMucDAO {

    private static final String SELECT_BASE = """
            SELECT dm.ma_dm, dm.ten_dm, dm.ma_dm_cha, cha.ten_dm AS ten_dm_cha,
                   dm.mo_ta, dm.nguoi_tao, tk.ho_ten AS ten_nguoi_tao, dm.ngay_tao
            FROM danhmuc dm
            LEFT JOIN danhmuc cha ON dm.ma_dm_cha = cha.ma_dm
            LEFT JOIN taikhoan tk ON dm.nguoi_tao = tk.ma_tk
            """;

    public List<DanhMuc> layTatCa() {
        String sql = SELECT_BASE + " ORDER BY COALESCE(dm.ma_dm_cha, dm.ma_dm), dm.ma_dm_cha IS NOT NULL, dm.ten_dm";
        List<DanhMuc> ds = new ArrayList<>();
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ds.add(docDong(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi truy vấn danh sách danh mục: " + e.getMessage(), e);
        }
        return ds;
    }

    public Optional<DanhMuc> timTheoMa(int maDm) {
        String sql = SELECT_BASE + " WHERE dm.ma_dm = ?";
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, maDm);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(docDong(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi tìm danh mục #" + maDm + ": " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    public DanhMuc them(DanhMuc dm) {
        String sql = "INSERT INTO danhmuc (ten_dm, ma_dm_cha, mo_ta, nguoi_tao) VALUES (?, ?, ?, ?)";
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, dm.getTenDm());
            if (dm.getMaDmCha() == null) {
                ps.setNull(2, Types.INTEGER);
            } else {
                ps.setInt(2, dm.getMaDmCha());
            }
            ps.setString(3, dm.getMoTa());
            if (dm.getNguoiTao() == null) {
                ps.setNull(4, Types.INTEGER);
            } else {
                ps.setInt(4, dm.getNguoiTao());
            }
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    dm.setMaDm(keys.getInt(1));
                }
            }
            return dm;
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi thêm danh mục: " + e.getMessage(), e);
        }
    }

    public boolean sua(DanhMuc dm) {
        String sql = "UPDATE danhmuc SET ten_dm = ?, ma_dm_cha = ?, mo_ta = ? WHERE ma_dm = ?";
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, dm.getTenDm());
            if (dm.getMaDmCha() == null) {
                ps.setNull(2, Types.INTEGER);
            } else {
                ps.setInt(2, dm.getMaDmCha());
            }
            ps.setString(3, dm.getMoTa());
            ps.setInt(4, dm.getMaDm());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi cập nhật danh mục: " + e.getMessage(), e);
        }
    }

    public int demDanhMucCon(int maDm) {
        return demTheoCauTruyVan("SELECT COUNT(*) FROM danhmuc WHERE ma_dm_cha = ?", maDm);
    }

    public int demTaiLieu(int maDm) {
        return demTheoCauTruyVan("SELECT COUNT(*) FROM tailieu WHERE ma_dm = ?", maDm);
    }

    public boolean xoa(int maDm) {
        String sql = "DELETE FROM danhmuc WHERE ma_dm = ?";
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, maDm);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi xóa danh mục: " + e.getMessage(), e);
        }
    }

    private int demTheoCauTruyVan(String sql, int id) {
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi đếm dữ liệu tham chiếu: " + e.getMessage(), e);
        }
    }

    private DanhMuc docDong(ResultSet rs) throws SQLException {
        DanhMuc dm = new DanhMuc();
        dm.setMaDm(rs.getInt("ma_dm"));
        dm.setTenDm(rs.getString("ten_dm"));
        int cha = rs.getInt("ma_dm_cha");
        dm.setMaDmCha(rs.wasNull() ? null : cha);
        dm.setTenDmCha(rs.getString("ten_dm_cha"));
        dm.setMoTa(rs.getString("mo_ta"));
        int nt = rs.getInt("nguoi_tao");
        dm.setNguoiTao(rs.wasNull() ? null : nt);
        dm.setTenNguoiTao(rs.getString("ten_nguoi_tao"));
        Timestamp ts = rs.getTimestamp("ngay_tao");
        if (ts != null) {
            dm.setNgayTao(ts.toLocalDateTime());
        }
        return dm;
    }
}
