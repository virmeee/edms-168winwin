package app.dao;

import app.db.DBConnect;
import app.model.PhanQuyen;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PhanQuyenDAO {

    private static final String SELECT_BASE = """
            SELECT pq.ma_pq, pq.ma_tl, tl.so_hieu, tl.tieu_de,
                   pq.ma_tk, tk.ho_ten, pq.xem, pq.tai_xuong, pq.chinh_sua, pq.quan_ly
            FROM phanquyen pq
            INNER JOIN tailieu tl ON pq.ma_tl = tl.ma_tl
            INNER JOIN taikhoan tk ON pq.ma_tk = tk.ma_tk
            """;

    public List<PhanQuyen> layTatCa() {
        String sql = SELECT_BASE + " ORDER BY pq.ma_pq DESC";
        List<PhanQuyen> ds = new ArrayList<>();
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ds.add(docDong(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi truy vấn danh sách phân quyền: " + e.getMessage(), e);
        }
        return ds;
    }

    public List<PhanQuyen> layTheoTaiLieu(int maTl) {
        String sql = SELECT_BASE + " WHERE pq.ma_tl = ? ORDER BY tk.ho_ten";
        List<PhanQuyen> ds = new ArrayList<>();
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, maTl);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ds.add(docDong(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi truy vấn phân quyền theo tài liệu: " + e.getMessage(), e);
        }
        return ds;
    }

    public Optional<PhanQuyen> timTheoTaiLieuVaTaiKhoan(int maTl, int maTk) {
        String sql = SELECT_BASE + " WHERE pq.ma_tl = ? AND pq.ma_tk = ?";
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, maTl);
            ps.setInt(2, maTk);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(docDong(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi kiểm tra phân quyền: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    public PhanQuyen luuHoacCapNhat(PhanQuyen pq) {
        String sql = """
                INSERT INTO phanquyen (ma_tl, ma_tk, xem, tai_xuong, chinh_sua, quan_ly)
                VALUES (?, ?, ?, ?, ?, ?)
                ON DUPLICATE KEY UPDATE
                    xem = VALUES(xem),
                    tai_xuong = VALUES(tai_xuong),
                    chinh_sua = VALUES(chinh_sua),
                    quan_ly = VALUES(quan_ly)
                """;
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, pq.getMaTl());
            ps.setInt(2, pq.getMaTk());
            ps.setBoolean(3, pq.isXem());
            ps.setBoolean(4, pq.isTaiXuong());
            ps.setBoolean(5, pq.isChinhSua());
            ps.setBoolean(6, pq.isQuanLy());
            ps.executeUpdate();
            return timTheoTaiLieuVaTaiKhoan(pq.getMaTl(), pq.getMaTk()).orElse(pq);
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi lưu phân quyền: " + e.getMessage(), e);
        }
    }

    public boolean xoa(int maPq) {
        String sql = "DELETE FROM phanquyen WHERE ma_pq = ?";
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, maPq);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi thu hồi phân quyền: " + e.getMessage(), e);
        }
    }

    private PhanQuyen docDong(ResultSet rs) throws SQLException {
        PhanQuyen pq = new PhanQuyen();
        pq.setMaPq(rs.getInt("ma_pq"));
        pq.setMaTl(rs.getInt("ma_tl"));
        pq.setSoHieuTl(rs.getString("so_hieu"));
        pq.setTieuDeTl(rs.getString("tieu_de"));
        pq.setMaTk(rs.getInt("ma_tk"));
        pq.setHoTenTk(rs.getString("ho_ten"));
        pq.setXem(rs.getBoolean("xem"));
        pq.setTaiXuong(rs.getBoolean("tai_xuong"));
        pq.setChinhSua(rs.getBoolean("chinh_sua"));
        pq.setQuanLy(rs.getBoolean("quan_ly"));
        return pq;
    }
}
