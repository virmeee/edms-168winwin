package app.dao;

import app.db.DBConnect;
import app.model.TaiLieu;
import app.model.TrangThaiTaiLieu;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class TaiLieuDAO {

    private static final String SELECT_BASE = """
            SELECT tl.ma_tl, tl.so_hieu, tl.tieu_de, tl.mo_ta,
                   tl.ma_dm, dm.ten_dm, tl.ma_pb, pb.ten_pb,
                   tl.nguoi_tao, tk.ho_ten AS ten_nguoi_tao,
                   tl.trang_thai, tl.ngay_tao, tl.ngay_cap_nhat
            FROM tailieu tl
            LEFT JOIN danhmuc dm ON tl.ma_dm = dm.ma_dm
            LEFT JOIN phongban pb ON tl.ma_pb = pb.ma_pb
            INNER JOIN taikhoan tk ON tl.nguoi_tao = tk.ma_tk
            """;

    public List<TaiLieu> layTatCa() {
        String sql = SELECT_BASE + " ORDER BY tl.ngay_cap_nhat DESC, tl.ma_tl DESC";
        List<TaiLieu> ds = new ArrayList<>();
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ds.add(docDong(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi truy vấn danh sách tài liệu: " + e.getMessage(), e);
        }
        return ds;
    }

    public Optional<TaiLieu> timTheoMa(int maTl) {
        String sql = SELECT_BASE + " WHERE tl.ma_tl = ?";
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, maTl);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(docDong(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi tìm tài liệu #" + maTl + ": " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    public Optional<TaiLieu> timTheoSoHieu(String soHieu) {
        String sql = SELECT_BASE + " WHERE tl.so_hieu = ?";
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, soHieu);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(docDong(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi tìm tài liệu theo số hiệu: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    public List<TaiLieu> timKiem(String tuKhoa, Integer maDm, Integer maPb,
                                 TrangThaiTaiLieu trangThai, LocalDate tuNgay, LocalDate denNgay) {
        StringBuilder sql = new StringBuilder(SELECT_BASE).append(" WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (tuKhoa != null && !tuKhoa.isBlank()) {
            sql.append(" AND (tl.so_hieu LIKE ? OR tl.tieu_de LIKE ? OR tl.mo_ta LIKE ?)");
            String like = "%" + tuKhoa.trim() + "%";
            params.add(like);
            params.add(like);
            params.add(like);
        }
        if (maDm != null) {
            sql.append(" AND tl.ma_dm = ?");
            params.add(maDm);
        }
        if (maPb != null) {
            sql.append(" AND tl.ma_pb = ?");
            params.add(maPb);
        }
        if (trangThai != null) {
            sql.append(" AND tl.trang_thai = ?");
            params.add(trangThai.name());
        }
        if (tuNgay != null) {
            sql.append(" AND DATE(tl.ngay_tao) >= ?");
            params.add(Date.valueOf(tuNgay));
        }
        if (denNgay != null) {
            sql.append(" AND DATE(tl.ngay_tao) <= ?");
            params.add(Date.valueOf(denNgay));
        }
        sql.append(" ORDER BY tl.ngay_cap_nhat DESC, tl.ma_tl DESC");

        List<TaiLieu> ds = new ArrayList<>();
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ds.add(docDong(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi tìm kiếm tài liệu: " + e.getMessage(), e);
        }
        return ds;
    }

    public TaiLieu them(TaiLieu tl) {
        String sql = """
                INSERT INTO tailieu (so_hieu, tieu_de, mo_ta, ma_dm, ma_pb, nguoi_tao, trang_thai)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, tl.getSoHieu());
            ps.setString(2, tl.getTieuDe());
            ps.setString(3, tl.getMoTa());
            if (tl.getMaDm() == null) {
                ps.setNull(4, Types.INTEGER);
            } else {
                ps.setInt(4, tl.getMaDm());
            }
            if (tl.getMaPb() == null) {
                ps.setNull(5, Types.INTEGER);
            } else {
                ps.setInt(5, tl.getMaPb());
            }
            ps.setInt(6, tl.getNguoiTao());
            ps.setString(7, (tl.getTrangThai() == null ? TrangThaiTaiLieu.NHAP : tl.getTrangThai()).name());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    tl.setMaTl(keys.getInt(1));
                }
            }
            return tl;
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new IllegalArgumentException("Số hiệu tài liệu đã tồn tại!");
            }
            throw new RuntimeException("Lỗi thêm tài liệu: " + e.getMessage(), e);
        }
    }

    public boolean sua(TaiLieu tl) {
        String sql = """
                UPDATE tailieu
                SET tieu_de = ?, mo_ta = ?, ma_dm = ?, ma_pb = ?
                WHERE ma_tl = ?
                """;
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, tl.getTieuDe());
            ps.setString(2, tl.getMoTa());
            if (tl.getMaDm() == null) {
                ps.setNull(3, Types.INTEGER);
            } else {
                ps.setInt(3, tl.getMaDm());
            }
            if (tl.getMaPb() == null) {
                ps.setNull(4, Types.INTEGER);
            } else {
                ps.setInt(4, tl.getMaPb());
            }
            ps.setInt(5, tl.getMaTl());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi cập nhật tài liệu: " + e.getMessage(), e);
        }
    }

    public boolean capNhatTrangThai(int maTl, TrangThaiTaiLieu trangThai) {
        String sql = "UPDATE tailieu SET trang_thai = ? WHERE ma_tl = ?";
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, trangThai.name());
            ps.setInt(2, maTl);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi cập nhật trạng thái tài liệu: " + e.getMessage(), e);
        }
    }

    private TaiLieu docDong(ResultSet rs) throws SQLException {
        TaiLieu tl = new TaiLieu();
        tl.setMaTl(rs.getInt("ma_tl"));
        tl.setSoHieu(rs.getString("so_hieu"));
        tl.setTieuDe(rs.getString("tieu_de"));
        tl.setMoTa(rs.getString("mo_ta"));
        int maDm = rs.getInt("ma_dm");
        tl.setMaDm(rs.wasNull() ? null : maDm);
        tl.setTenDm(rs.getString("ten_dm"));
        int maPb = rs.getInt("ma_pb");
        tl.setMaPb(rs.wasNull() ? null : maPb);
        tl.setTenPb(rs.getString("ten_pb"));
        tl.setNguoiTao(rs.getInt("nguoi_tao"));
        tl.setTenNguoiTao(rs.getString("ten_nguoi_tao"));
        tl.setTrangThai(TrangThaiTaiLieu.tuMa(rs.getString("trang_thai")));
        Timestamp nt = rs.getTimestamp("ngay_tao");
        if (nt != null) {
            tl.setNgayTao(nt.toLocalDateTime());
        }
        Timestamp ncn = rs.getTimestamp("ngay_cap_nhat");
        if (ncn != null) {
            tl.setNgayCapNhat(ncn.toLocalDateTime());
        }
        return tl;
    }
}
