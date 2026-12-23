package com.edms.repository;

import com.edms.model.Department;
import java.util.List;
import java.util.Optional;

/**
 * Phụ trách: Thành viên 1 (TV1)
 * Đây là module MẪU đã có sẵn cả MockDepartmentRepository và JdbcDepartmentRepository.
 */
public interface DepartmentRepository {
    List<Department> findAll();
    Optional<Department> findById(int departmentId);
    Department save(Department department);
    boolean update(Department department);
    boolean updateStatus(int departmentId, String status);
    int countUsersInDepartment(int departmentId);
    int countDocumentsInDepartment(int departmentId);
    boolean deleteById(int departmentId);
}
