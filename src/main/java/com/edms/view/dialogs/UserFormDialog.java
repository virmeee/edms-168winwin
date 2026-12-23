package com.edms.view.dialogs;

import com.edms.model.Department;
import com.edms.model.Role;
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
 * Phụ trách: Thành viên 1 (TV1) - Thêm / Sửa tài khoản người dùng.
 */
public class UserFormDialog extends JDialog {

    private final User editingUser;
    private final JTextField usernameField = new JTextField(20);
    private final JPasswordField passwordField = new JPasswordField(20);
    private final JTextField fullNameField = new JTextField(20);
    private final JTextField emailField = new JTextField(20);
    private final JTextField phoneField = new JTextField(20);
    private final JComboBox<Department> deptBox = new JComboBox<>();
    private final JComboBox<Role> roleBox = new JComboBox<>();
    private boolean saved = false;

    public UserFormDialog(Window owner, User userToEdit) {
        super(owner, userToEdit == null ? "Thêm tài khoản mới" : "Cập nhật tài khoản", ModalityType.APPLICATION_MODAL);
        this.editingUser = userToEdit;
        setSize(460, userToEdit == null ? 410 : 370);
        setLocationRelativeTo(owner);
        setResizable(false);
        getContentPane().setBackground(AppColors.SURFACE);

        ServiceFactory sf = ServiceFactory.getInstance();
        for (Department d : sf.departmentService.findAll()) {
            deptBox.addItem(d);
        }
        for (Role r : sf.userService.findAllRoles()) {
            roleBox.addItem(r);
        }

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        form.setBorder(new EmptyBorder(18, 22, 12, 22));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 4, 6, 4);
        g.fill = GridBagConstraints.HORIZONTAL;

        int row = 0;
        addRow(form, g, row++, "Tên đăng nhập *:", usernameField);
        if (editingUser == null) {
            addRow(form, g, row++, "Mật khẩu *:", passwordField);
        }
        addRow(form, g, row++, "Họ và tên *:", fullNameField);
        addRow(form, g, row++, "Email *:", emailField);
        addRow(form, g, row++, "Số điện thoại:", phoneField);
        addRow(form, g, row++, "Phòng ban:", deptBox);
        addRow(form, g, row, "Vai trò:", roleBox);

        if (editingUser != null) {
            usernameField.setText(editingUser.getUsername());
            usernameField.setEnabled(false);
            fullNameField.setText(editingUser.getFullName());
            emailField.setText(editingUser.getEmail());
            phoneField.setText(editingUser.getPhone() == null ? "" : editingUser.getPhone());
            selectDepartment(editingUser.getDepartmentId());
            selectRole(editingUser.getRoleId());
        }

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 12));
        footer.setBackground(AppColors.SURFACE_ALT);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, AppColors.BORDER));

        JButton btnCancel = ActionButton.secondary("Hủy", null);
        btnCancel.addActionListener(e -> dispose());
        JButton btnSave = ActionButton.primary("Lưu tài khoản", null);
        btnSave.addActionListener(e -> onSave());
        footer.add(btnCancel);
        footer.add(btnSave);

        add(form, BorderLayout.CENTER);
        add(footer, BorderLayout.SOUTH);
    }

    private void addRow(JPanel panel, GridBagConstraints g, int row, String label, JComponent field) {
        g.gridx = 0;
        g.gridy = row;
        g.weightx = 0;
        JLabel lbl = new JLabel(label);
        lbl.setFont(AppFonts.BODY_BOLD);
        lbl.setForeground(AppColors.TEXT_SECONDARY);
        panel.add(lbl, g);
        g.gridx = 1;
        g.weightx = 1;
        field.setPreferredSize(new Dimension(240, 32));
        panel.add(field, g);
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

    private void selectRole(int roleId) {
        for (int i = 0; i < roleBox.getItemCount(); i++) {
            if (roleBox.getItemAt(i).getRoleId() == roleId) {
                roleBox.setSelectedIndex(i);
                break;
            }
        }
    }

    private void onSave() {
        try {
            ServiceFactory sf = ServiceFactory.getInstance();
            User u = editingUser == null ? new User() : editingUser;
            if (editingUser == null) {
                u.setUsername(usernameField.getText().trim());
            }
            u.setFullName(fullNameField.getText().trim());
            u.setEmail(emailField.getText().trim());
            u.setPhone(phoneField.getText().trim());
            Department dept = (Department) deptBox.getSelectedItem();
            u.setDepartmentId(dept == null ? null : dept.getDepartmentId());
            Role role = (Role) roleBox.getSelectedItem();
            if (role != null) {
                u.setRoleId(role.getRoleId());
                u.setRoleName(role.getRoleName());
            }

            if (editingUser == null) {
                sf.userService.create(u, new String(passwordField.getPassword()));
                DialogUtils.info(this, "Đã tạo tài khoản thành công!");
            } else {
                sf.userService.update(u);
                DialogUtils.info(this, "Đã cập nhật tài khoản thành công!");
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
