package com.edms.service;

import com.edms.model.Category;
import com.edms.model.User;
import com.edms.repository.CategoryRepository;
import com.edms.utils.SessionManager;
import com.edms.utils.ValidationUtils;
import java.util.List;

/**
 * Phụ trách: Thành viên 2 (TV2) - Quản lý danh mục 2 cấp (Cha -> Con).
 */
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final ActivityLogService logService;

    public CategoryService(CategoryRepository categoryRepository, ActivityLogService logService) {
        this.categoryRepository = categoryRepository;
        this.logService = logService;
    }

    public List<Category> findAll() {
        return categoryRepository.findAll();
    }

    public List<Category> findRootCategories() {
        return categoryRepository.findAll().stream()
                .filter(c -> c.getParentId() == null)
                .toList();
    }

    public Category create(Category category) {
        validate(category, null);
        User current = SessionManager.getCurrentUser();
        category.setCreatedBy(current == null ? null : current.getUserId());
        Category saved = categoryRepository.save(category);
        logService.log("CREATE_CATEGORY", "CATEGORY", saved.getCategoryId(),
                "Thêm danh mục " + saved.getCategoryName());
        return saved;
    }

    public boolean update(Category category) {
        validate(category, category.getCategoryId());
        boolean ok = categoryRepository.update(category);
        if (ok) {
            logService.log("UPDATE_CATEGORY", "CATEGORY", category.getCategoryId(),
                    "Cập nhật danh mục " + category.getCategoryName());
        }
        return ok;
    }

    public boolean delete(int categoryId) {
        int children = categoryRepository.countChildren(categoryId);
        if (children > 0) {
            throw new IllegalStateException("Không thể xóa danh mục cha vì đang có " + children + " danh mục con.");
        }
        int docs = categoryRepository.countDocuments(categoryId);
        if (docs > 0) {
            throw new IllegalStateException("Không thể xóa danh mục vì đang có " + docs + " tài liệu thuộc danh mục này.");
        }
        boolean ok = categoryRepository.deleteById(categoryId);
        if (ok) {
            logService.log("DELETE_CATEGORY", "CATEGORY", categoryId, "Xóa danh mục #" + categoryId);
        }
        return ok;
    }

    private void validate(Category category, Integer selfId) {
        if (ValidationUtils.isBlank(category.getCategoryName())) {
            throw new IllegalArgumentException("Tên danh mục không được để trống.");
        }
        Integer parentId = category.getParentId();
        if (parentId != null) {
            if (selfId != null && selfId.equals(parentId)) {
                throw new IllegalArgumentException("Danh mục không thể tự làm danh mục cha của chính nó.");
            }
            Category parent = categoryRepository.findById(parentId)
                    .orElseThrow(() -> new IllegalArgumentException("Danh mục cha không tồn tại."));
            if (parent.getParentId() != null) {
                throw new IllegalArgumentException("Hệ thống chỉ hỗ trợ tối đa 2 cấp danh mục (Cha → Con).");
            }
        }
    }
}
