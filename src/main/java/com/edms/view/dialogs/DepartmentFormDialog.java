package com.edms.view.dialogs;

import com.edms.model.Department;
import com.edms.model.User;
import com.edms.service.ServiceFactory;
import com.edms.utils.DialogUtils;
import com.edms.view.components.ActionButton;
import com.edms.view.theme.AppColors;
import com.edms.view.theme.AppFonts;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/**
 * Phụ trách: Thành viên 1 (TV1) - Thêm / Sửa phòng ban (MODULE MẪU).
 */
public class DepartmentFormDialog extends JDialog {

    private final Department editing;
    private final JTextField nameField = new JTextField(20);
    private final JComboBox<User> managerBox = new JComboBox<>();
    private final JTextArea descArea = new JTextArea(3, 20);
    private boolean saved = false;

    public DepartmentFormDialog(Window owner, Department dept) {
        super(owner, dept == null ? "Thêm phòng ban" : "Cập nhật phòng ban", ModalityType.APPLICATION_MODAL);
        this.editing = dept;
        setSize(440, 310);
        setLocationRelativeTo(owner);
        setResizable(false);
        getContentPane().setBackground(AppColors.SURFACE);

        managerBox.addItem(null);
        for (User u : ServiceFactory.getInstance().userService.findAll()) {
            managerBox.addItem(u);
        }

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        form.setBorder(new EmptyBorder(18, 22, 12, 22));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 4, 6, 4);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.NORTHWEST;

        addRow(form, g, 0, "Tên phòng ban *:", nameField);
        addRow(form, g, 1, "Người phụ trách:", managerBox);
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        JScrollPane sp = new JScrollPane(descArea);
        sp.setPreferredSize(new Dimension(240, 74));
        addRow(form, g, 2, "Mô tả:", sp);

        if (editing != null) {
            nameField.setText(editing.getDepartmentName());
            descArea.setText(editing.getDescription() == null ? "" : editing.getDescription());
            if (editing.getManagerId() != null) {
                for (int i = 1; i < managerBox.getItemCount(); i++) {
                    if (managerBox.getItemAt(i).getUserId() == editing.getManagerId()) {
                        managerBox.setSelectedIndex(i);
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
        JButton btnSave = ActionButton.primary("Lưu phòng ban", null);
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
            Department d = editing == null ? new Department() : editing;
            d.setDepartmentName(nameField.getText().trim());
            User mgr = (User) managerBox.getSelectedItem();
            d.setManagerId(mgr == null ? null : mgr.getUserId());
            d.setDescription(descArea.getText().trim());
            if (editing == null) {
                ServiceFactory.getInstance().departmentService.create(d);
            } else {
                ServiceFactory.getInstance().departmentService.update(d);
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
}
