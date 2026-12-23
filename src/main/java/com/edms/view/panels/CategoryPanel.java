package com.edms.view.panels;

import com.edms.model.Category;
import com.edms.service.ServiceFactory;
import com.edms.utils.DateTimeUtils;
import com.edms.utils.DialogUtils;
import com.edms.view.components.ActionButton;
import com.edms.view.components.RoundedPanel;
import com.edms.view.components.StyledTable;
import com.edms.view.components.VectorIcons;
import com.edms.view.dialogs.CategoryFormDialog;
import com.edms.view.theme.AppColors;
import com.edms.view.theme.AppFonts;
import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/**
 * Phụ trách: Thành viên 2 (TV2) - Quản lý danh mục tài liệu (2 cấp cha/con).
 */
public class CategoryPanel extends JPanel implements RefreshablePanel {

    private final DefaultTableModel model;
    private final StyledTable table;
    private List<Category> categories = List.of();

    public CategoryPanel() {
        setLayout(new BorderLayout(0, 14));
        setBackground(AppColors.CONTENT_BG);
        setBorder(new EmptyBorder(20, 24, 20, 24));

        JPanel header = new JPanel(new GridLayout(2, 1, 0, 2));
        header.setOpaque(false);
        JLabel title = new JLabel("Quản lý danh mục");
        title.setFont(AppFonts.PAGE_TITLE);
        title.setForeground(AppColors.TEXT_PRIMARY);
        JLabel sub = new JLabel("Hỗ trợ tối đa 2 cấp (Danh mục cha → Danh mục con), tự động kiểm tra ràng buộc khi xóa");
        sub.setFont(AppFonts.SUBTITLE);
        sub.setForeground(AppColors.TEXT_SECONDARY);
        header.add(title);
        header.add(sub);

        RoundedPanel bar = new RoundedPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        JButton btnAdd = ActionButton.primary("Thêm danh mục", VectorIcons.Type.PLUS);
        btnAdd.addActionListener(e -> openForm(null));
        JButton btnEdit = ActionButton.secondary("Sửa", VectorIcons.Type.EDIT);
        btnEdit.addActionListener(e -> {
            Category c = getSelected();
            if (c != null) openForm(c);
        });
        JButton btnDelete = ActionButton.danger("Xóa", VectorIcons.Type.TRASH);
        btnDelete.addActionListener(e -> deleteSelected());
        bar.add(btnAdd);
        bar.add(btnEdit);
        bar.add(btnDelete);

        model = new DefaultTableModel(new String[]{"ID", "Tên danh mục", "Danh mục cha", "Mô tả", "Người tạo", "Ngày tạo"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new StyledTable(model);
        table.getColumnModel().getColumn(0).setPreferredWidth(45);

        RoundedPanel card = new RoundedPanel(new BorderLayout());
        card.setBorder(new EmptyBorder(10, 10, 10, 10));
        card.add(StyledTable.wrap(table), BorderLayout.CENTER);

        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.setOpaque(false);
        body.add(bar, BorderLayout.NORTH);
        body.add(card, BorderLayout.CENTER);

        add(header, BorderLayout.NORTH);
        add(body, BorderLayout.CENTER);
        refreshData();
    }

    @Override
    public void refreshData() {
        categories = ServiceFactory.getInstance().categoryService.findAll();
        model.setRowCount(0);
        for (Category c : categories) {
            model.addRow(new Object[]{
                    c.getCategoryId(),
                    c.getParentId() == null ? c.getCategoryName() : "   ↳ " + c.getCategoryName(),
                    c.getParentName(),
                    c.getDescription(),
                    c.getCreatedByName(),
                    DateTimeUtils.formatDate(c.getCreatedAt())
            });
        }
    }

    private Category getSelected() {
        int row = table.getSelectedModelRow();
        if (row < 0) {
            DialogUtils.warn(this, "Vui lòng chọn một danh mục.");
            return null;
        }
        return categories.get(row);
    }

    private void openForm(Category cat) {
        CategoryFormDialog dlg = new CategoryFormDialog(SwingUtilities.getWindowAncestor(this), cat);
        dlg.setVisible(true);
        if (dlg.isSaved()) refreshData();
    }

    private void deleteSelected() {
        Category c = getSelected();
        if (c == null) return;
        if (DialogUtils.confirm(this, "Bạn có chắc muốn xóa danh mục \"" + c.getCategoryName() + "\"?")) {
            try {
                ServiceFactory.getInstance().categoryService.delete(c.getCategoryId());
                refreshData();
            } catch (Exception ex) {
                DialogUtils.error(this, ex.getMessage());
            }
        }
    }
}
