package app.dao;

import app.db.DBConnect;
import app.model.NhatKyHoatDong;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class NhatKyDAO {

    private static final String SELECT_BASE = """
            SELECT nk.ma_nk, nk.ma_tk, tk.ho_ten AS ho_ten_tk, nk.hanh_dong,
                   nk.loai_doi_tuong, nk.ma_doi_tuong, nk.chi_tiet, nk.ngay_tao
            FROM nhatky_hoatdong nk
            LEFT JOIN taikhoan tk ON nk.ma_tk = tk.ma_tk
            """;

    public void them(NhatKyHoatDong nk) {
        String sql = """
                INSERT INTO nhatky_hoatdong (ma_tk, hanh_dong, loai_doi_tuong, ma_doi_tuong, chi_tiet)
                VALUES (?, ?, ?, ?, ?)
                """;
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            if (nk.getMaTk() == null) {
                ps.setNull(1, Types.INTEGER);
            } else {
                ps.setInt(1, nk.getMaTk());
            }
            ps.setString(2, nk.getHanhDong());
            ps.setString(3, nk.getLoaiDoiTuong());
            if (nk.getMaDoiTuong() == null) {
                ps.setNull(4, Types.INTEGER);
            } else {
                ps.setInt(4, nk.getMaDoiTuong());
            }
            ps.setString(5, nk.getChiTiet());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi ghi nhật ký hoạt động: " + e.getMessage(), e);
        }
    }

    public List<NhatKyHoatDong> layTatCa() {
        String sql = SELECT_BASE + " ORDER BY nk.ngay_tao DESC, nk.ma_nk DESC LIMIT 500";
        List<NhatKyHoatDong> ds = new ArrayList<>();
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ds.add(docDong(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi truy vấn nhật ký: " + e.getMessage(), e);
        }
        return ds;
    }

    public List<NhatKyHoatDong> timKiem(String hanhDong, String tuKhoa) {
        StringBuilder sql = new StringBuilder(SELECT_BASE).append(" WHERE 1=1");
        List<Object> params = new ArrayList<>();
        if (hanhDong != null && !hanhDong.isBlank() && !"Tất cả".equalsIgnoreCase(hanhDong)) {
            sql.append(" AND nk.hanh_dong = ?");
            params.add(hanhDong.trim());
        }
        if (tuKhoa != null && !tuKhoa.isBlank()) {
            sql.append(" AND (nk.chi_tiet LIKE ? OR tk.ho_ten LIKE ? OR nk.hanh_dong LIKE ?)");
            String like = "%" + tuKhoa.trim() + "%";
            params.add(like);
            params.add(like);
            params.add(like);
        }
        sql.append(" ORDER BY nk.ngay_tao DESC, nk.ma_nk DESC LIMIT 500");

        List<NhatKyHoatDong> ds = new ArrayList<>();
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
            throw new RuntimeException("Lỗi tìm kiếm nhật ký: " + e.getMessage(), e);
        }
        return ds;
    }

    private NhatKyHoatDong docDong(ResultSet rs) throws SQLException {
        NhatKyHoatDong nk = new NhatKyHoatDong();
        nk.setMaNk(rs.getInt("ma_nk"));
        int maTk = rs.getInt("ma_tk");
        nk.setMaTk(rs.wasNull() ? null : maTk);
        nk.setHoTenTk(rs.getString("ho_ten_tk"));
        nk.setHanhDong(rs.getString("hanh_dong"));
        nk.setLoaiDoiTuong(rs.getString("loai_doi_tuong"));
        int maDt = rs.getInt("ma_doi_tuong");
        nk.setMaDoiTuong(rs.wasNull() ? null : maDt);
        nk.setChiTiet(rs.getString("chi_tiet"));
        Timestamp ts = rs.getTimestamp("ngay_tao");
        if (ts != null) {
            nk.setNgayTao(ts.toLocalDateTime());
        }
        return nk;
    }
}
