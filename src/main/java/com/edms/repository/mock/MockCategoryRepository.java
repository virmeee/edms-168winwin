package com.edms.repository.mock;

import com.edms.model.Category;
import com.edms.repository.CategoryRepository;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class MockCategoryRepository implements CategoryRepository {

    private final MockDatabase db = MockDatabase.getInstance();

    private Category enrich(Category c) {
        if (c.getParentId() != null) {
            c.setParentName(db.getCategoryName(c.getParentId()));
        } else {
            c.setParentName("— (Danh mục gốc)");
        }
        c.setCreatedByName(db.getUserFullName(c.getCreatedBy()));
        return c;
    }

    @Override
    public List<Category> findAll() {
        return db.categories.stream()
                .map(this::enrich)
                .sorted(Comparator
                        .comparing((Category c) -> c.getParentId() == null ? c.getCategoryId() : c.getParentId())
                        .thenComparing(c -> c.getParentId() == null ? 0 : 1)
                        .thenComparing(Category::getCategoryName))
                .toList();
    }

    @Override
    public Optional<Category> findById(int categoryId) {
        return db.categories.stream()
                .filter(c -> c.getCategoryId() == categoryId)
                .map(this::enrich)
                .findFirst();
    }

    @Override
    public Category save(Category category) {
        category.setCategoryId(db.categorySeq.getAndIncrement());
        if (category.getCreatedAt() == null) {
            category.setCreatedAt(LocalDateTime.now());
        }
        db.categories.add(category);
        return enrich(category);
    }

    @Override
    public boolean update(Category category) {
        for (int i = 0; i < db.categories.size(); i++) {
            if (db.categories.get(i).getCategoryId() == category.getCategoryId()) {
                db.categories.set(i, category);
                enrich(category);
                return true;
            }
        }
        return false;
    }

    @Override
    public int countChildren(int categoryId) {
        return (int) db.categories.stream()
                .filter(c -> c.getParentId() != null && c.getParentId() == categoryId)
                .count();
    }

    @Override
    public int countDocuments(int categoryId) {
        return (int) db.documents.stream()
                .filter(d -> d.getCategoryId() != null && d.getCategoryId() == categoryId)
                .count();
    }

    @Override
    public boolean deleteById(int categoryId) {
        return db.categories.removeIf(c -> c.getCategoryId() == categoryId);
    }
}
