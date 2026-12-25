package app.dao;

import app.db.DBConnect;
import app.model.PhongBan;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PhongBanDAO {

    public List<PhongBan> layTatCa() {
        String sql = """
                SELECT pb.ma_pb, pb.ten_pb, pb.ma_truong_phong,
                       tk.ho_ten AS ten_truong_phong, pb.mo_ta, pb.trang_thai
                FROM phongban pb
                LEFT JOIN taikhoan tk ON pb.ma_truong_phong = tk.ma_tk
                ORDER BY pb.ma_pb
                """;
        List<PhongBan> ds = new ArrayList<>();
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ds.add(docDong(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi truy vấn danh sách phòng ban: " + e.getMessage(), e);
        }
        return ds;
    }

    public Optional<PhongBan> timTheoMa(int maPb) {
        String sql = """
                SELECT pb.ma_pb, pb.ten_pb, pb.ma_truong_phong,
                       tk.ho_ten AS ten_truong_phong, pb.mo_ta, pb.trang_thai
                FROM phongban pb
                LEFT JOIN taikhoan tk ON pb.ma_truong_phong = tk.ma_tk
                WHERE pb.ma_pb = ?
                """;
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, maPb);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(docDong(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi tìm phòng ban #" + maPb + ": " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    public PhongBan them(PhongBan pb) {
        String sql = "INSERT INTO phongban (ten_pb, ma_truong_phong, mo_ta, trang_thai) VALUES (?, ?, ?, ?)";
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, pb.getTenPb());
            if (pb.getMaTruongPhong() == null) {
                ps.setNull(2, Types.INTEGER);
            } else {
                ps.setInt(2, pb.getMaTruongPhong());
            }
            ps.setString(3, pb.getMoTa());
            ps.setString(4, pb.getTrangThai() == null ? "HOAT_DONG" : pb.getTrangThai());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    pb.setMaPb(keys.getInt(1));
                }
            }
            return pb;
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new IllegalArgumentException("Tên phòng ban đã tồn tại!");
            }
            throw new RuntimeException("Lỗi thêm phòng ban: " + e.getMessage(), e);
        }
    }

    public boolean sua(PhongBan pb) {
        String sql = "UPDATE phongban SET ten_pb = ?, ma_truong_phong = ?, mo_ta = ?, trang_thai = ? WHERE ma_pb = ?";
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, pb.getTenPb());
            if (pb.getMaTruongPhong() == null) {
                ps.setNull(2, Types.INTEGER);
            } else {
                ps.setInt(2, pb.getMaTruongPhong());
            }
            ps.setString(3, pb.getMoTa());
            ps.setString(4, pb.getTrangThai() == null ? "HOAT_DONG" : pb.getTrangThai());
            ps.setInt(5, pb.getMaPb());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new IllegalArgumentException("Tên phòng ban đã tồn tại!");
            }
            throw new RuntimeException("Lỗi cập nhật phòng ban: " + e.getMessage(), e);
        }
    }

    public boolean capNhatTrangThai(int maPb, String trangThai) {
        String sql = "UPDATE phongban SET trang_thai = ? WHERE ma_pb = ?";
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, trangThai);
            ps.setInt(2, maPb);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi đổi trạng thái phòng ban: " + e.getMessage(), e);
        }
    }

    public int demTaiKhoan(int maPb) {
        return demTheoCauTruyVan("SELECT COUNT(*) FROM taikhoan WHERE ma_pb = ?", maPb);
    }

    public int demTaiLieu(int maPb) {
        return demTheoCauTruyVan("SELECT COUNT(*) FROM tailieu WHERE ma_pb = ?", maPb);
    }

    public boolean xoa(int maPb) {
        String sql = "DELETE FROM phongban WHERE ma_pb = ?";
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, maPb);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi xóa phòng ban: " + e.getMessage(), e);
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

    private PhongBan docDong(ResultSet rs) throws SQLException {
        PhongBan pb = new PhongBan();
        pb.setMaPb(rs.getInt("ma_pb"));
        pb.setTenPb(rs.getString("ten_pb"));
        int maTp = rs.getInt("ma_truong_phong");
        pb.setMaTruongPhong(rs.wasNull() ? null : maTp);
        pb.setTenTruongPhong(rs.getString("ten_truong_phong"));
        pb.setMoTa(rs.getString("mo_ta"));
        pb.setTrangThai(rs.getString("trang_thai"));
        return pb;
    }
}
