package app.dao;

import app.db.DBConnect;
import app.model.VaiTro;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class VaiTroDAO {

    public List<VaiTro> layTatCa() {
        String sql = "SELECT ma_vai_tro, ten_vai_tro, mo_ta FROM vaitro ORDER BY ma_vai_tro";
        List<VaiTro> ds = new ArrayList<>();
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ds.add(docDong(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi truy vấn danh sách vai trò: " + e.getMessage(), e);
        }
        return ds;
    }

    public Optional<VaiTro> timTheoMa(int maVaiTro) {
        String sql = "SELECT ma_vai_tro, ten_vai_tro, mo_ta FROM vaitro WHERE ma_vai_tro = ?";
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, maVaiTro);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(docDong(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi tìm vai trò #" + maVaiTro + ": " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    private VaiTro docDong(ResultSet rs) throws SQLException {
        return new VaiTro(
                rs.getInt("ma_vai_tro"),
                rs.getString("ten_vai_tro"),
                rs.getString("mo_ta")
        );
    }
}
