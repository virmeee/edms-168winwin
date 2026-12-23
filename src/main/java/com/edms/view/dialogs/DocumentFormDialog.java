package com.edms.view.dialogs;

import com.edms.model.Category;
import com.edms.model.Department;
import com.edms.model.Document;
import com.edms.model.DocumentStatus;
import com.edms.service.ServiceFactory;
import com.edms.utils.DialogUtils;
import com.edms.view.components.ActionButton;
import com.edms.view.theme.AppColors;
import com.edms.view.theme.AppFonts;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/**
 * Phụ trách: Thành viên 2 (TV2) - Thêm / Sửa thông tin tài liệu.
 */
public class DocumentFormDialog extends JDialog {

    private final Document editing;
    private final JTextField codeField = new JTextField(20);
    private final JTextField titleField = new JTextField(20);
    private final JComboBox<Category> categoryBox = new JComboBox<>();
    private final JComboBox<Department> deptBox = new JComboBox<>();
    private final JComboBox<DocumentStatus> statusBox = new JComboBox<>(DocumentStatus.values());
    private final JTextArea descArea = new JTextArea(4, 20);
    private boolean saved = false;
    private Document resultDocument;

    public DocumentFormDialog(Window owner, Document doc) {
        super(owner, doc == null ? "Thêm tài liệu mới" : "Cập nhật thông tin tài liệu", ModalityType.APPLICATION_MODAL);
        this.editing = doc;
        setSize(500, 420);
        setLocationRelativeTo(owner);
        setResizable(false);
        getContentPane().setBackground(AppColors.SURFACE);

        ServiceFactory sf = ServiceFactory.getInstance();
        for (Category c : sf.categoryService.findAll()) {
            categoryBox.addItem(c);
        }
        for (Department d : sf.departmentService.findAll()) {
            deptBox.addItem(d);
        }

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        form.setBorder(new EmptyBorder(18, 22, 12, 22));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 4, 6, 4);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.NORTHWEST;

        addRow(form, g, 0, "Mã tài liệu *:", codeField);
        addRow(form, g, 1, "Tiêu đề *:", titleField);
        addRow(form, g, 2, "Danh mục:", categoryBox);
        addRow(form, g, 3, "Phòng ban:", deptBox);
        addRow(form, g, 4, "Trạng thái:", statusBox);

        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        JScrollPane sp = new JScrollPane(descArea);
        sp.setPreferredSize(new Dimension(280, 90));
        addRow(form, g, 5, "Mô tả:", sp);

        if (editing != null) {
            codeField.setText(editing.getDocumentCode());
            codeField.setEnabled(false);
            titleField.setText(editing.getTitle());
            descArea.setText(editing.getDescription() == null ? "" : editing.getDescription());
            statusBox.setSelectedItem(editing.getStatus());
            selectCategory(editing.getCategoryId());
            selectDepartment(editing.getDepartmentId());
        } else {
            codeField.setText("TL-2026-" + String.format("%03d", sf.documentService.findAll().size() + 1));
            statusBox.setSelectedItem(DocumentStatus.DRAFT);
        }

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 12));
        footer.setBackground(AppColors.SURFACE_ALT);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, AppColors.BORDER));
        JButton btnCancel = ActionButton.secondary("Hủy", null);
        btnCancel.addActionListener(e -> dispose());
        JButton btnSave = ActionButton.primary("Lưu tài liệu", null);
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
            comp.setPreferredSize(new Dimension(280, 32));
        }
        panel.add(comp, g);
    }

    private void selectCategory(Integer catId) {
        if (catId == null) return;
        for (int i = 0; i < categoryBox.getItemCount(); i++) {
            if (categoryBox.getItemAt(i).getCategoryId() == catId) {
                categoryBox.setSelectedIndex(i);
                break;
            }
        }
    }

    private void selectDepartment(Integer deptId) {
        if (deptId == null) return;
        for (int i = 0; i < deptBox.getItemCount(); i++) {
            if (deptBox.getItemAt(i).getDepartmentId() == deptId) {
                deptBox.setSelectedIndex(i);
                break;
            }
        }
    }

    private void onSave() {
        try {
            Document d = editing == null ? new Document() : editing;
            if (editing == null) {
                d.setDocumentCode(codeField.getText().trim());
            }
            d.setTitle(titleField.getText().trim());
            Category cat = (Category) categoryBox.getSelectedItem();
            d.setCategoryId(cat == null ? null : cat.getCategoryId());
            Department dept = (Department) deptBox.getSelectedItem();
            d.setDepartmentId(dept == null ? null : dept.getDepartmentId());
            d.setStatus((DocumentStatus) statusBox.getSelectedItem());
            d.setDescription(descArea.getText().trim());

            ServiceFactory sf = ServiceFactory.getInstance();
            if (editing == null) {
                resultDocument = sf.documentService.create(d);
            } else {
                sf.documentService.update(d);
                resultDocument = d;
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

    public Document getResultDocument() {
        return resultDocument;
    }
}
