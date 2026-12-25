package app.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnect {
    private static final String URL = "jdbc:mysql://localhost:3306/qltl"
            + "?useUnicode=true&characterEncoding=UTF-8";
    private static final String USER = "root";
    // XAMPP mặc định không có mật khẩu
    private static final String PASS = "";

    // Mỗi lần gọi trả về một kết nối mới;
    // người gọi phải đóng bằng try-with-resources
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }
}
