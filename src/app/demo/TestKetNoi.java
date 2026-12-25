package app.demo;

import app.db.DBConnect;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.SQLException;

public class TestKetNoi {
    public static void main(String[] args) {
        try (Connection conn = DBConnect.getConnection()) {
            DatabaseMetaData md = conn.getMetaData();
            System.out.println("Kết nối thành công!");
            System.out.println("CSDL   : " + conn.getCatalog());
            System.out.println("Máy chủ: " + md.getDatabaseProductName()
                    + " " + md.getDatabaseProductVersion());
        } catch (SQLException e) {
            System.out.println("Lỗi kết nối: " + e.getMessage());
        }
    }
}
