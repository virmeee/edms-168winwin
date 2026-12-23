package com.edms.repository.mock;

import com.edms.model.Document;
import com.edms.model.DocumentPermission;
import com.edms.model.User;
import com.edms.repository.PermissionRepository;
import java.util.List;
import java.util.Optional;

public class MockPermissionRepository implements PermissionRepository {

    private final MockDatabase db = MockDatabase.getInstance();

    private DocumentPermission enrich(DocumentPermission p) {
        Document doc = db.getDocument(p.getDocumentId());
        if (doc != null) {
            p.setDocumentCode(doc.getDocumentCode());
            p.setDocumentTitle(doc.getTitle());
        }
        db.users.stream().filter(u -> u.getUserId() == p.getUserId()).findFirst().ifPresent(u -> {
            p.setUserName(u.getUsername());
            p.setUserFullName(u.getFullName());
        });
        return p;
    }

    @Override
    public List<DocumentPermission> findByDocumentId(int documentId) {
        return db.permissions.stream()
                .filter(p -> p.getDocumentId() == documentId)
                .map(this::enrich)
                .toList();
    }

    @Override
    public List<DocumentPermission> findAll() {
        return db.permissions.stream().map(this::enrich).toList();
    }

    @Override
    public Optional<DocumentPermission> findByDocumentAndUser(int documentId, int userId) {
        return db.permissions.stream()
                .filter(p -> p.getDocumentId() == documentId && p.getUserId() == userId)
                .map(this::enrich)
                .findFirst();
    }

    @Override
    public DocumentPermission saveOrUpdate(DocumentPermission permission) {
        Optional<DocumentPermission> existing = db.permissions.stream()
                .filter(p -> p.getDocumentId() == permission.getDocumentId()
                        && p.getUserId() == permission.getUserId())
                .findFirst();
        if (existing.isPresent()) {
            DocumentPermission target = existing.get();
            target.setCanView(permission.isCanView());
            target.setCanDownload(permission.isCanDownload());
            target.setCanEdit(permission.isCanEdit());
            target.setCanManage(permission.isCanManage());
            return enrich(target);
        }
        permission.setPermissionId(db.permissionSeq.getAndIncrement());
        db.permissions.add(permission);
        return enrich(permission);
    }

    @Override
    public boolean deleteById(int permissionId) {
        return db.permissions.removeIf(p -> p.getPermissionId() == permissionId);
    }
}
