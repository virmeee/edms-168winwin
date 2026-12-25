package app.dao;

import app.db.DBConnect;
import app.model.TaiKhoan;
import app.util.MatKhauUtil;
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

public class TaiKhoanDAO {

    private static final String SELECT_BASE = """
            SELECT tk.ma_tk, tk.ten_dn, tk.salt, tk.mat_khau, tk.ho_ten, tk.email, tk.so_dt,
                   tk.ma_pb, pb.ten_pb, tk.ma_vai_tro, vt.ten_vai_tro, tk.trang_thai, tk.dang_nhap_cuoi
            FROM taikhoan tk
            LEFT JOIN phongban pb ON tk.ma_pb = pb.ma_pb
            INNER JOIN vaitro vt ON tk.ma_vai_tro = vt.ma_vai_tro
            """;

    public List<TaiKhoan> layTatCa() {
        String sql = SELECT_BASE + " ORDER BY tk.ma_tk";
        List<TaiKhoan> ds = new ArrayList<>();
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ds.add(docDong(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi truy vấn danh sách tài khoản: " + e.getMessage(), e);
        }
        return ds;
    }

    public Optional<TaiKhoan> timTheoMa(int maTk) {
        String sql = SELECT_BASE + " WHERE tk.ma_tk = ?";
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, maTk);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(docDong(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi tìm tài khoản #" + maTk + ": " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    public Optional<TaiKhoan> timTheoTenDN(String tenDN) {
        String sql = SELECT_BASE + " WHERE tk.ten_dn = ?";
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, tenDN);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(docDong(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi tìm tài khoản theo tên đăng nhập: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    public Optional<TaiKhoan> dangNhap(String tenDN, char[] matKhau) throws SQLException {
        String sql = SELECT_BASE + " WHERE tk.ten_dn = ?";
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, tenDN);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                TaiKhoan tk = docDong(rs);
                if (!MatKhauUtil.xacThuc(matKhau, tk.getSalt(), tk.getMatKhau())) {
                    return Optional.empty();
                }
                return Optional.of(tk);
            }
        }
    }

    public TaiKhoan them(TaiKhoan tk) {
        String sql = """
                INSERT INTO taikhoan (ten_dn, salt, mat_khau, ho_ten, email, so_dt, ma_pb, ma_vai_tro, trang_thai)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, tk.getTenDN());
            ps.setString(2, tk.getSalt());
            ps.setString(3, tk.getMatKhau());
            ps.setString(4, tk.getHoTen());
            ps.setString(5, tk.getEmail());
            ps.setString(6, tk.getSoDT());
            if (tk.getMaPb() == null) {
                ps.setNull(7, Types.INTEGER);
            } else {
                ps.setInt(7, tk.getMaPb());
            }
            ps.setInt(8, tk.getMaVaiTro());
            ps.setString(9, tk.getTrangThai() == null ? "HOAT_DONG" : tk.getTrangThai());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    tk.setMaTk(keys.getInt(1));
                }
            }
            return tk;
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new IllegalArgumentException("Tên đăng nhập hoặc email đã tồn tại!");
            }
            throw new RuntimeException("Lỗi thêm tài khoản: " + e.getMessage(), e);
        }
    }

    public boolean sua(TaiKhoan tk) {
        String sql = """
                UPDATE taikhoan
                SET ho_ten = ?, email = ?, so_dt = ?, ma_pb = ?, ma_vai_tro = ?
                WHERE ma_tk = ?
                """;
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, tk.getHoTen());
            ps.setString(2, tk.getEmail());
            ps.setString(3, tk.getSoDT());
            if (tk.getMaPb() == null) {
                ps.setNull(4, Types.INTEGER);
            } else {
                ps.setInt(4, tk.getMaPb());
            }
            ps.setInt(5, tk.getMaVaiTro());
            ps.setInt(6, tk.getMaTk());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new IllegalArgumentException("Email đã được sử dụng bởi tài khoản khác!");
            }
            throw new RuntimeException("Lỗi cập nhật tài khoản: " + e.getMessage(), e);
        }
    }

    public boolean capNhatTrangThai(int maTk, String trangThai) {
        String sql = "UPDATE taikhoan SET trang_thai = ? WHERE ma_tk = ?";
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, trangThai);
            ps.setInt(2, maTk);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi đổi trạng thái tài khoản: " + e.getMessage(), e);
        }
    }

    public boolean capNhatMatKhau(int maTk, String salt, String matKhauBam) {
        String sql = "UPDATE taikhoan SET salt = ?, mat_khau = ? WHERE ma_tk = ?";
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, salt);
            ps.setString(2, matKhauBam);
            ps.setInt(3, maTk);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi cập nhật mật khẩu: " + e.getMessage(), e);
        }
    }

    public void capNhatDangNhapCuoi(int maTk) {
        String sql = "UPDATE taikhoan SET dang_nhap_cuoi = NOW() WHERE ma_tk = ?";
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, maTk);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi cập nhật thời điểm đăng nhập cuối: " + e.getMessage(), e);
        }
    }

    private TaiKhoan docDong(ResultSet rs) throws SQLException {
        TaiKhoan tk = new TaiKhoan();
        tk.setMaTk(rs.getInt("ma_tk"));
        tk.setTenDN(rs.getString("ten_dn"));
        tk.setSalt(rs.getString("salt"));
        tk.setMatKhau(rs.getString("mat_khau"));
        tk.setHoTen(rs.getString("ho_ten"));
        tk.setEmail(rs.getString("email"));
        tk.setSoDT(rs.getString("so_dt"));
        int maPb = rs.getInt("ma_pb");
        tk.setMaPb(rs.wasNull() ? null : maPb);
        tk.setTenPb(rs.getString("ten_pb"));
        tk.setMaVaiTro(rs.getInt("ma_vai_tro"));
        tk.setTenVaiTro(rs.getString("ten_vai_tro"));
        tk.setTrangThai(rs.getString("trang_thai"));
        Timestamp ts = rs.getTimestamp("dang_nhap_cuoi");
        if (ts != null) {
            tk.setDangNhapCuoi(ts.toLocalDateTime());
        }
        return tk;
    }
}
