package com.edms.repository.mock;

import com.edms.model.Department;
import com.edms.repository.DepartmentRepository;
import java.util.List;
import java.util.Optional;

public class MockDepartmentRepository implements DepartmentRepository {

    private final MockDatabase db = MockDatabase.getInstance();

    private Department enrich(Department d) {
        d.setManagerName(db.getUserFullName(d.getManagerId()));
        return d;
    }

    @Override
    public List<Department> findAll() {
        return db.departments.stream().map(this::enrich).toList();
    }

    @Override
    public Optional<Department> findById(int departmentId) {
        return db.departments.stream()
                .filter(d -> d.getDepartmentId() == departmentId)
                .map(this::enrich)
                .findFirst();
    }

    @Override
    public Department save(Department department) {
        department.setDepartmentId(db.departmentSeq.getAndIncrement());
        if (department.getStatus() == null) {
            department.setStatus("ACTIVE");
        }
        db.departments.add(department);
        return enrich(department);
    }

    @Override
    public boolean update(Department department) {
        for (int i = 0; i < db.departments.size(); i++) {
            if (db.departments.get(i).getDepartmentId() == department.getDepartmentId()) {
                db.departments.set(i, department);
                enrich(department);
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean updateStatus(int departmentId, String status) {
        return findById(departmentId).map(d -> {
            d.setStatus(status);
            return true;
        }).orElse(false);
    }

    @Override
    public int countUsersInDepartment(int departmentId) {
        return (int) db.users.stream()
                .filter(u -> u.getDepartmentId() != null && u.getDepartmentId() == departmentId)
                .count();
    }

    @Override
    public int countDocumentsInDepartment(int departmentId) {
        return (int) db.documents.stream()
                .filter(d -> d.getDepartmentId() != null && d.getDepartmentId() == departmentId)
                .count();
    }

    @Override
    public boolean deleteById(int departmentId) {
        return db.departments.removeIf(d -> d.getDepartmentId() == departmentId);
    }
}
