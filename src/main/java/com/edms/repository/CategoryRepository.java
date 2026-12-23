package com.edms.repository;

import com.edms.model.Category;
import java.util.List;
import java.util.Optional;

/**
 * Phụ trách: Thành viên 2 (TV2)
 */
public interface CategoryRepository {
    List<Category> findAll();
    Optional<Category> findById(int categoryId);
    Category save(Category category);
    boolean update(Category category);
    int countChildren(int categoryId);
    int countDocuments(int categoryId);
    boolean deleteById(int categoryId);
}
