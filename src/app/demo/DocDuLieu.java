package app.demo;

import app.db.DBConnect;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DocDuLieu {
    public static void main(String[] args) {
        String sql = "SELECT ma_tl, so_hieu, tieu_de, trang_thai FROM tailieu ORDER BY ma_tl";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            System.out.printf("%-4s | %-12s | %-42s | %s%n", "Mã", "Số hiệu", "Tiêu đề", "Trạng thái");
            System.out.println("--------------------------------------------------------------------------");
            while (rs.next()) {
                System.out.printf("%-4d | %-12s | %-42s | %s%n",
                        rs.getInt("ma_tl"),
                        rs.getString("so_hieu"),
                        rs.getString("tieu_de"),
                        rs.getString("trang_thai"));
            }
        } catch (SQLException e) {
            System.out.println("Lỗi đọc dữ liệu: " + e.getMessage());
        }
    }
}
