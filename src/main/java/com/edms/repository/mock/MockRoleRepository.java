package com.edms.repository.mock;

import com.edms.model.Role;
import com.edms.repository.RoleRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MockRoleRepository implements RoleRepository {

    private final MockDatabase db = MockDatabase.getInstance();

    @Override
    public List<Role> findAll() {
        return new ArrayList<>(db.roles);
    }

    @Override
    public Optional<Role> findById(int roleId) {
        return db.roles.stream().filter(r -> r.getRoleId() == roleId).findFirst();
    }

    @Override
    public Optional<Role> findByName(String roleName) {
        return db.roles.stream().filter(r -> r.getRoleName().equalsIgnoreCase(roleName)).findFirst();
    }
}
