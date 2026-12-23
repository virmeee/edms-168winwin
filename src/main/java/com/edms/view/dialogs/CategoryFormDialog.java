package com.edms.view.dialogs;

import com.edms.model.Category;
import com.edms.service.ServiceFactory;
import com.edms.utils.DialogUtils;
import com.edms.view.components.ActionButton;
import com.edms.view.theme.AppColors;
import com.edms.view.theme.AppFonts;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/**
 * Phụ trách: Thành viên 2 (TV2) - Thêm / Sửa danh mục (2 cấp).
 */
public class CategoryFormDialog extends JDialog {

    private final Category editing;
    private final JTextField nameField = new JTextField(20);
    private final JComboBox<CategoryItem> parentBox = new JComboBox<>();
    private final JTextArea descArea = new JTextArea(3, 20);
    private boolean saved = false;

    public CategoryFormDialog(Window owner, Category category) {
        super(owner, category == null ? "Thêm danh mục mới" : "Cập nhật danh mục", ModalityType.APPLICATION_MODAL);
        this.editing = category;
        setSize(440, 310);
        setLocationRelativeTo(owner);
        setResizable(false);
        getContentPane().setBackground(AppColors.SURFACE);

        parentBox.addItem(new CategoryItem(null, "— (Danh mục gốc)"));
        for (Category root : ServiceFactory.getInstance().categoryService.findRootCategories()) {
            if (editing != null && root.getCategoryId() == editing.getCategoryId()) {
                continue;
            }
            parentBox.addItem(new CategoryItem(root.getCategoryId(), root.getCategoryName()));
        }

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        form.setBorder(new EmptyBorder(18, 22, 12, 22));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 4, 6, 4);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.NORTHWEST;

        addRow(form, g, 0, "Tên danh mục *:", nameField);
        addRow(form, g, 1, "Danh mục cha:", parentBox);
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        JScrollPane sp = new JScrollPane(descArea);
        sp.setPreferredSize(new Dimension(240, 74));
        addRow(form, g, 2, "Mô tả:", sp);

        if (editing != null) {
            nameField.setText(editing.getCategoryName());
            descArea.setText(editing.getDescription() == null ? "" : editing.getDescription());
            if (editing.getParentId() != null) {
                for (int i = 0; i < parentBox.getItemCount(); i++) {
                    if (editing.getParentId().equals(parentBox.getItemAt(i).id())) {
                        parentBox.setSelectedIndex(i);
                        break;
                    }
                }
            }
        }

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 12));
        footer.setBackground(AppColors.SURFACE_ALT);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, AppColors.BORDER));
        JButton btnCancel = ActionButton.secondary("Hủy", null);
        btnCancel.addActionListener(e -> dispose());
        JButton btnSave = ActionButton.primary("Lưu danh mục", null);
        btnSave.addActionListener(e -> onSave());
        footer.add(btnCancel);
        footer.add(btnSave);

        add(form, BorderLayout.CENTER);
        add(footer, BorderLayout.SOUTH);
    }

    private void addRow(JPanel panel, GridBagConstraints g, int row, String label, JComponent comp) {
        g.gridx = 0;
        g.gridy = row;
        g.weightx = 0;
        JLabel lbl = new JLabel(label);
        lbl.setFont(AppFonts.BODY_BOLD);
        lbl.setForeground(AppColors.TEXT_SECONDARY);
        panel.add(lbl, g);
        g.gridx = 1;
        g.weightx = 1;
        if (!(comp instanceof JScrollPane)) {
            comp.setPreferredSize(new Dimension(240, 32));
        }
        panel.add(comp, g);
    }

    private void onSave() {
        try {
            Category c = editing == null ? new Category() : editing;
            c.setCategoryName(nameField.getText().trim());
            CategoryItem parent = (CategoryItem) parentBox.getSelectedItem();
            c.setParentId(parent == null ? null : parent.id());
            c.setDescription(descArea.getText().trim());
            if (editing == null) {
                ServiceFactory.getInstance().categoryService.create(c);
            } else {
                ServiceFactory.getInstance().categoryService.update(c);
            }
            saved = true;
            dispose();
        } catch (Exception ex) {
            DialogUtils.error(this, ex.getMessage());
        }
    }

    public boolean isSaved() {
        return saved;
    }

    private record CategoryItem(Integer id, String label) {
        @Override
        public String toString() {
            return label;
        }
    }
}
