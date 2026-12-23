package com.edms.service;

import com.edms.model.Department;
import com.edms.repository.DepartmentRepository;
import com.edms.utils.ValidationUtils;
import java.util.List;

/**
 * Phụ trách: Thành viên 1 (TV1) - Quản lý phòng ban (MODULE MẪU).
 */
public class DepartmentService {

    private final DepartmentRepository departmentRepository;
    private final ActivityLogService logService;

    public DepartmentService(DepartmentRepository departmentRepository, ActivityLogService logService) {
        this.departmentRepository = departmentRepository;
        this.logService = logService;
    }

    public List<Department> findAll() {
        return departmentRepository.findAll();
    }

    public Department create(Department department) {
        if (ValidationUtils.isBlank(department.getDepartmentName())) {
            throw new IllegalArgumentException("Tên phòng ban không được để trống.");
        }
        department.setStatus("ACTIVE");
        Department saved = departmentRepository.save(department);
        logService.log("CREATE_DEPARTMENT", "DEPARTMENT", saved.getDepartmentId(),
                "Thêm phòng ban " + saved.getDepartmentName());
        return saved;
    }

    public boolean update(Department department) {
        if (ValidationUtils.isBlank(department.getDepartmentName())) {
            throw new IllegalArgumentException("Tên phòng ban không được để trống.");
        }
        boolean ok = departmentRepository.update(department);
        if (ok) {
            logService.log("UPDATE_DEPARTMENT", "DEPARTMENT", department.getDepartmentId(),
                    "Cập nhật phòng ban " + department.getDepartmentName());
        }
        return ok;
    }

    public boolean deactivateOrDelete(int departmentId) {
        int users = departmentRepository.countUsersInDepartment(departmentId);
        int docs = departmentRepository.countDocumentsInDepartment(departmentId);
        if (users > 0 || docs > 0) {
            throw new IllegalStateException(
                    "Không thể xóa phòng ban vì đang có " + users + " nhân viên và " + docs + " tài liệu tham chiếu.");
        }
        boolean ok = departmentRepository.deleteById(departmentId);
        if (ok) {
            logService.log("DELETE_DEPARTMENT", "DEPARTMENT", departmentId, "Xóa phòng ban #" + departmentId);
        }
        return ok;
    }
}
