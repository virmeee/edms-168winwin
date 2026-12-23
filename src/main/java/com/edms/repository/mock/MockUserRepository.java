package com.edms.repository.mock;

import com.edms.model.User;
import com.edms.repository.UserRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class MockUserRepository implements UserRepository {

    private final MockDatabase db = MockDatabase.getInstance();

    private User enrich(User u) {
        u.setRoleName(db.getRoleCode(u.getRoleId()));
        u.setDepartmentName(db.getDepartmentName(u.getDepartmentId()));
        return u;
    }

    @Override
    public List<User> findAll() {
        return db.users.stream().map(this::enrich).toList();
    }

    @Override
    public Optional<User> findById(int userId) {
        return db.users.stream().filter(u -> u.getUserId() == userId).map(this::enrich).findFirst();
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return db.users.stream()
                .filter(u -> u.getUsername().equalsIgnoreCase(username))
                .map(this::enrich)
                .findFirst();
    }

    @Override
    public User save(User user) {
        user.setUserId(db.userSeq.getAndIncrement());
        if (user.getStatus() == null) {
            user.setStatus("ACTIVE");
        }
        db.users.add(user);
        return enrich(user);
    }

    @Override
    public boolean update(User user) {
        for (int i = 0; i < db.users.size(); i++) {
            if (db.users.get(i).getUserId() == user.getUserId()) {
                db.users.set(i, user);
                enrich(user);
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean updatePassword(int userId, String passwordHash) {
        return findById(userId).map(u -> {
            u.setPasswordHash(passwordHash);
            return true;
        }).orElse(false);
    }

    @Override
    public boolean updateStatus(int userId, String status) {
        return findById(userId).map(u -> {
            u.setStatus(status);
            return true;
        }).orElse(false);
    }

    @Override
    public void updateLastLogin(int userId) {
        findById(userId).ifPresent(u -> u.setLastLoginAt(LocalDateTime.now()));
    }
}
