package com.edms.view.dialogs;

import com.edms.service.ServiceFactory;
import com.edms.utils.DialogUtils;
import com.edms.view.components.ActionButton;
import com.edms.view.theme.AppColors;
import com.edms.view.theme.AppFonts;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/**
 * Phụ trách: Thành viên 1 (TV1) - Hộp thoại đổi mật khẩu.
 */
public class ChangePasswordDialog extends JDialog {

    private final JPasswordField oldPassField = new JPasswordField(20);
    private final JPasswordField newPassField = new JPasswordField(20);
    private final JPasswordField confirmPassField = new JPasswordField(20);

    public ChangePasswordDialog(Window owner) {
        super(owner, "Đổi mật khẩu", ModalityType.APPLICATION_MODAL);
        setSize(420, 290);
        setLocationRelativeTo(owner);
        setResizable(false);
        getContentPane().setBackground(AppColors.SURFACE);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        form.setBorder(new EmptyBorder(18, 22, 12, 22));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 4, 6, 4);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.WEST;

        addRow(form, g, 0, "Mật khẩu hiện tại:", oldPassField);
        addRow(form, g, 1, "Mật khẩu mới:", newPassField);
        addRow(form, g, 2, "Xác nhận mật khẩu:", confirmPassField);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 12));
        footer.setBackground(AppColors.SURFACE_ALT);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, AppColors.BORDER));

        JButton btnCancel = ActionButton.secondary("Hủy", null);
        btnCancel.addActionListener(e -> dispose());

        JButton btnSave = ActionButton.primary("Lưu thay đổi", null);
        btnSave.addActionListener(e -> save());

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
        field.setPreferredSize(new Dimension(220, 34));
        panel.add(field, g);
    }

    private void save() {
        try {
            ServiceFactory.getInstance().authService.changePassword(
                    new String(oldPassField.getPassword()),
                    new String(newPassField.getPassword()),
                    new String(confirmPassField.getPassword())
            );
            DialogUtils.info(this, "Đổi mật khẩu thành công!");
            dispose();
        } catch (Exception ex) {
            DialogUtils.error(this, ex.getMessage());
        }
    }
}
