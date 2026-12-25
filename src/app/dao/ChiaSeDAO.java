package app.dao;

import app.db.DBConnect;
import app.model.ChiaSeTaiLieu;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class ChiaSeDAO {

    private static final String SELECT_BASE = """
            SELECT cs.ma_cs, cs.ma_tl, tl.so_hieu, tl.tieu_de,
                   cs.nguoi_chia_se, ncs.ho_ten AS ten_nguoi_chia_se,
                   cs.nguoi_nhan, nn.ho_ten AS ten_nguoi_nhan,
                   cs.ngay_tao, cs.ngay_het_han
            FROM chiase_tailieu cs
            INNER JOIN tailieu tl ON cs.ma_tl = tl.ma_tl
            INNER JOIN taikhoan ncs ON cs.nguoi_chia_se = ncs.ma_tk
            INNER JOIN taikhoan nn ON cs.nguoi_nhan = nn.ma_tk
            """;

    public List<ChiaSeTaiLieu> layTatCa() {
        String sql = SELECT_BASE + " ORDER BY cs.ngay_tao DESC, cs.ma_cs DESC";
        List<ChiaSeTaiLieu> ds = new ArrayList<>();
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ds.add(docDong(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi truy vấn danh sách chia sẻ: " + e.getMessage(), e);
        }
        return ds;
    }

    public List<ChiaSeTaiLieu> layChiaSeConHanChoNguoiDung(int maTl, int maTk) {
        String sql = SELECT_BASE + """
                WHERE cs.ma_tl = ? AND cs.nguoi_nhan = ?
                  AND (cs.ngay_het_han IS NULL OR cs.ngay_het_han > NOW())
                """;
        List<ChiaSeTaiLieu> ds = new ArrayList<>();
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, maTl);
            ps.setInt(2, maTk);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ds.add(docDong(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi kiểm tra chia sẻ tài liệu: " + e.getMessage(), e);
        }
        return ds;
    }

    public ChiaSeTaiLieu them(ChiaSeTaiLieu cs) {
        String sql = """
                INSERT INTO chiase_tailieu (ma_tl, nguoi_chia_se, nguoi_nhan, ngay_het_han)
                VALUES (?, ?, ?, ?)
                """;
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, cs.getMaTl());
            ps.setInt(2, cs.getNguoiChiaSe());
            ps.setInt(3, cs.getNguoiNhan());
            if (cs.getNgayHetHan() == null) {
                ps.setNull(4, Types.TIMESTAMP);
            } else {
                ps.setTimestamp(4, Timestamp.valueOf(cs.getNgayHetHan()));
            }
            ps.executeUpdate();
            int maCsMoi = 0;
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    maCsMoi = keys.getInt(1);
                    cs.setMaCs(maCsMoi);
                }
            }
            if (maCsMoi > 0) {
                String sqlLay = SELECT_BASE + " WHERE cs.ma_cs = ?";
                try (PreparedStatement ps2 = c.prepareStatement(sqlLay)) {
                    ps2.setInt(1, maCsMoi);
                    try (ResultSet rs = ps2.executeQuery()) {
                        if (rs.next()) {
                            return docDong(rs);
                        }
                    }
                }
            }
            return cs;
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi chia sẻ tài liệu: " + e.getMessage(), e);
        }
    }

    public boolean xoa(int maCs) {
        String sql = "DELETE FROM chiase_tailieu WHERE ma_cs = ?";
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, maCs);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi thu hồi chia sẻ: " + e.getMessage(), e);
        }
    }

    private ChiaSeTaiLieu docDong(ResultSet rs) throws SQLException {
        ChiaSeTaiLieu cs = new ChiaSeTaiLieu();
        cs.setMaCs(rs.getInt("ma_cs"));
        cs.setMaTl(rs.getInt("ma_tl"));
        cs.setSoHieuTl(rs.getString("so_hieu"));
        cs.setTieuDeTl(rs.getString("tieu_de"));
        cs.setNguoiChiaSe(rs.getInt("nguoi_chia_se"));
        cs.setTenNguoiChiaSe(rs.getString("ten_nguoi_chia_se"));
        cs.setNguoiNhan(rs.getInt("nguoi_nhan"));
        cs.setTenNguoiNhan(rs.getString("ten_nguoi_nhan"));
        Timestamp nt = rs.getTimestamp("ngay_tao");
        if (nt != null) {
            cs.setNgayTao(nt.toLocalDateTime());
        }
        Timestamp nhh = rs.getTimestamp("ngay_het_han");
        if (nhh != null) {
            cs.setNgayHetHan(nhh.toLocalDateTime());
        }
        return cs;
    }
}
