package com.edms.repository.jdbc;

import com.edms.config.DatabaseConnection;
import com.edms.model.Department;
import com.edms.repository.DepartmentRepository;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * FILE MẪU JDBC MYSQL (CHUẨN CHO CẢ 6 THÀNH VIÊN NHÂN BẢN)
 * --------------------------------------------------------
 * Khi TV nào muốn chuyển module mình từ Mock sang MySQL:
 * 1. Copy file này thành Jdbc<TenModule>Repository.java
 * 2. Implement đúng Interface tương ứng trong package com.edms.repository
 * 3. Dùng PreparedStatement + try-with-resources như mẫu bên dưới
 * 4. Đăng ký trong ServiceFactory.java và đổi module.<ten>=MYSQL trong config.properties
 */
public class JdbcDepartmentRepository implements DepartmentRepository {

    @Override
    public List<Department> findAll() {
        List<Department> list = new ArrayList<>();
        String sql = """
                SELECT d.department_id, d.department_name, d.manager_id,
                       u.full_name AS manager_name, d.description, d.status
                FROM departments d
                LEFT JOIN users u ON d.manager_id = u.user_id
                ORDER BY d.department_id
                """;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi truy vấn danh sách phòng ban: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public Optional<Department> findById(int departmentId) {
        String sql = """
                SELECT d.department_id, d.department_name, d.manager_id,
                       u.full_name AS manager_name, d.description, d.status
                FROM departments d
                LEFT JOIN users u ON d.manager_id = u.user_id
                WHERE d.department_id = ?
                """;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, departmentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi tìm phòng ban #" + departmentId + ": " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    @Override
    public Department save(Department department) {
        String sql = "INSERT INTO departments (department_name, manager_id, description, status) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, department.getDepartmentName());
            if (department.getManagerId() == null) {
                ps.setNull(2, Types.INTEGER);
            } else {
                ps.setInt(2, department.getManagerId());
            }
            ps.setString(3, department.getDescription());
            ps.setString(4, department.getStatus() == null ? "ACTIVE" : department.getStatus());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    department.setDepartmentId(keys.getInt(1));
                }
            }
            return department;
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi thêm phòng ban: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean update(Department department) {
        String sql = "UPDATE departments SET department_name = ?, manager_id = ?, description = ?, status = ? WHERE department_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, department.getDepartmentName());
            if (department.getManagerId() == null) {
                ps.setNull(2, Types.INTEGER);
            } else {
                ps.setInt(2, department.getManagerId());
            }
            ps.setString(3, department.getDescription());
            ps.setString(4, department.getStatus());
            ps.setInt(5, department.getDepartmentId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi cập nhật phòng ban: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean updateStatus(int departmentId, String status) {
        String sql = "UPDATE departments SET status = ? WHERE department_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, departmentId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi đổi trạng thái phòng ban: " + e.getMessage(), e);
        }
    }

    @Override
    public int countUsersInDepartment(int departmentId) {
        return countByQuery("SELECT COUNT(*) FROM users WHERE department_id = ?", departmentId);
    }

    @Override
    public int countDocumentsInDepartment(int departmentId) {
        return countByQuery("SELECT COUNT(*) FROM documents WHERE department_id = ?", departmentId);
    }

    @Override
    public boolean deleteById(int departmentId) {
        String sql = "DELETE FROM departments WHERE department_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, departmentId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi xóa phòng ban: " + e.getMessage(), e);
        }
    }

    private int countByQuery(String sql, int id) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi đếm dữ liệu tham chiếu: " + e.getMessage(), e);
        }
    }

    private Department mapRow(ResultSet rs) throws SQLException {
        Department d = new Department();
        d.setDepartmentId(rs.getInt("department_id"));
        d.setDepartmentName(rs.getString("department_name"));
        int managerId = rs.getInt("manager_id");
        d.setManagerId(rs.wasNull() ? null : managerId);
        d.setManagerName(rs.getString("manager_name"));
        d.setDescription(rs.getString("description"));
        d.setStatus(rs.getString("status"));
        return d;
    }
}
