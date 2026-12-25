package app.demo;

import app.db.DBConnect;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class SqlInjection {
    public static void main(String[] args) throws SQLException {
        // Giả lập chuỗi tấn công SQL Injection nhập vào ô số hiệu tài liệu
        String soHieu = "x' OR '1'='1";
        try (Connection conn = DBConnect.getConnection()) {
            // SAI: nối chuỗi người dùng nhập vào câu SQL
            String sql = "SELECT COUNT(*) FROM tailieu"
                    + " WHERE so_hieu = '" + soHieu + "'";
            System.out.println(sql);
            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery(sql)) {
                rs.next();
                System.out.println("Statement: " + rs.getInt(1) + " dòng");
            }

            // ĐÚNG: PreparedStatement coi giá trị là dữ liệu
            String sql2 = "SELECT COUNT(*) FROM tailieu WHERE so_hieu = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql2)) {
                ps.setString(1, soHieu);
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    System.out.println("Prepared : " + rs.getInt(1) + " dòng");
                }
            }
        }
    }
}
