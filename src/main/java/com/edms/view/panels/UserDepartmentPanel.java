package com.edms.view.panels;

import com.edms.model.Department;
import com.edms.model.Role;
import com.edms.model.User;
import com.edms.service.ServiceFactory;
import com.edms.utils.DateTimeUtils;
import com.edms.utils.DialogUtils;
import com.edms.view.components.VectorIcons;
import com.edms.view.dialogs.DepartmentFormDialog;
import com.edms.view.dialogs.UserFormDialog;
import com.edms.view.theme.AppColors;
import com.edms.view.theme.UiStyler;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

/**
 * Phụ trách: Thành viên 1 (TV1) - Quản lý Tài khoản, Phòng ban & Vai trò (2 tab gọn).
 * Đã chuyển sang NetBeans GUI Builder (.java + .form).
 */
public class UserDepartmentPanel extends javax.swing.JPanel implements RefreshablePanel {

    private List<User> users = List.of();
    private List<Department> departments = List.of();

    public UserDepartmentPanel() {
        initComponents();
        setupUi();
        refreshData();
    }

    private void setupUi() {
        userToolbar.setBorder(BorderFactory.createLineBorder(AppColors.BORDER, 1, true));
        deptToolbar.setBorder(BorderFactory.createLineBorder(AppColors.BORDER, 1, true));
        applyCardBorder(userTableCard, 10, 10);
        applyCardBorder(deptCard, 12, 12);
        applyCardBorder(roleCard, 12, 12);

        UiStyler.stylePrimaryButton(btnAddUser, VectorIcons.Type.PLUS);
        UiStyler.styleSecondaryButton(btnEditUser, VectorIcons.Type.EDIT);
        UiStyler.styleSecondaryButton(btnLockUser, VectorIcons.Type.LOCK);
        UiStyler.styleSecondaryButton(btnResetPass, VectorIcons.Type.KEY);

        UiStyler.stylePrimaryButton(btnAddDept, VectorIcons.Type.PLUS);
        UiStyler.styleSecondaryButton(btnEditDept, VectorIcons.Type.EDIT);
        UiStyler.styleDangerButton(btnDeleteDept, VectorIcons.Type.TRASH);

        UiStyler.styleTable(userTable);
        userTable.getColumnModel().getColumn(0).setPreferredWidth(40);
        UiStyler.setStatusBadgeColumn(userTable, 6);

        UiStyler.styleTable(deptTable);
        deptTable.getColumnModel().getColumn(0).setPreferredWidth(40);
        UiStyler.setStatusBadgeColumn(deptTable, 4);

        UiStyler.styleTable(roleTable);
    }

    private void applyCardBorder(javax.swing.JPanel p, int v, int h) {
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppColors.BORDER, 1, true),
                BorderFactory.createEmptyBorder(v, h, v, h)
        ));
    }

    @Override
    public void refreshData() {
        ServiceFactory sf = ServiceFactory.getInstance();
        users = sf.userService.findAll();
        DefaultTableModel userModel = (DefaultTableModel) userTable.getModel();
        userModel.setRowCount(0);
        for (User u : users) {
            userModel.addRow(new Object[]{
                    u.getUserId(), u.getUsername(), u.getFullName(), u.getEmail(),
                    u.getDepartmentName(), u.getRoleName(),
                    u.isActive() ? "Hoạt động" : "Đã khóa",
                    DateTimeUtils.formatDateTime(u.getLastLoginAt())
            });
        }

        departments = sf.departmentService.findAll();
        DefaultTableModel deptModel = (DefaultTableModel) deptTable.getModel();
        deptModel.setRowCount(0);
        for (Department d : departments) {
            deptModel.addRow(new Object[]{
                    d.getDepartmentId(), d.getDepartmentName(), d.getManagerName(),
                    d.getDescription(), "ACTIVE".equalsIgnoreCase(d.getStatus()) ? "Hoạt động" : "Ngừng sử dụng"
            });
        }

        DefaultTableModel roleModel = (DefaultTableModel) roleTable.getModel();
        roleModel.setRowCount(0);
        for (Role r : sf.userService.findAllRoles()) {
            roleModel.addRow(new Object[]{r.getRoleId(), r.getRoleName(), r.getDescription()});
        }
    }

    private User getSelectedUser() {
        int row = UiStyler.getSelectedModelRow(userTable);
        if (row < 0) {
            DialogUtils.warn(this, "Vui lòng chọn một tài khoản.");
            return null;
        }
        return users.get(row);
    }

    private Department getSelectedDept() {
        int row = UiStyler.getSelectedModelRow(deptTable);
        if (row < 0) {
            DialogUtils.warn(this, "Vui lòng chọn một phòng ban.");
            return null;
        }
        return departments.get(row);
    }

    private void openUserForm(User u) {
        UserFormDialog dlg = new UserFormDialog(SwingUtilities.getWindowAncestor(this), u);
        dlg.setVisible(true);
        if (dlg.isSaved()) {
            refreshData();
        }
    }

    private void openDeptForm(Department d) {
        DepartmentFormDialog dlg = new DepartmentFormDialog(SwingUtilities.getWindowAncestor(this), d);
        dlg.setVisible(true);
        if (dlg.isSaved()) {
            refreshData();
        }
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        headerPanel = new javax.swing.JPanel();
        lblTitle = new javax.swing.JLabel();
        lblSub = new javax.swing.JLabel();
        tabs = new javax.swing.JTabbedPane();
        usersTab = new javax.swing.JPanel();
        userToolbar = new javax.swing.JPanel();
        btnAddUser = new javax.swing.JButton();
        btnEditUser = new javax.swing.JButton();
        btnLockUser = new javax.swing.JButton();
        btnResetPass = new javax.swing.JButton();
        userTableCard = new javax.swing.JPanel();
        userScroll = new javax.swing.JScrollPane();
        userTable = new javax.swing.JTable();
        deptRoleTab = new javax.swing.JPanel();
        deptToolbar = new javax.swing.JPanel();
        btnAddDept = new javax.swing.JButton();
        btnEditDept = new javax.swing.JButton();
        btnDeleteDept = new javax.swing.JButton();
        deptCenter = new javax.swing.JPanel();
        deptCard = new javax.swing.JPanel();
        lblDeptHeading = new javax.swing.JLabel();
        deptScroll = new javax.swing.JScrollPane();
        deptTable = new javax.swing.JTable();
        roleCard = new javax.swing.JPanel();
        lblRoleHeading = new javax.swing.JLabel();
        roleScroll = new javax.swing.JScrollPane();
        roleTable = new javax.swing.JTable();

        setBackground(new java.awt.Color(244, 246, 250));
        setBorder(javax.swing.BorderFactory.createEmptyBorder(20, 24, 20, 24));
        setLayout(new java.awt.BorderLayout(0, 14));

        headerPanel.setOpaque(false);
        headerPanel.setLayout(new java.awt.GridLayout(2, 1, 0, 2));

        lblTitle.setFont(new java.awt.Font("Segoe UI", 1, 22)); // NOI18N
        lblTitle.setForeground(new java.awt.Color(15, 23, 42));
        lblTitle.setText("Tài khoản & Phòng ban");
        headerPanel.add(lblTitle);

        lblSub.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblSub.setForeground(new java.awt.Color(71, 85, 105));
        lblSub.setText("Quản lý người dùng, khóa/mở khóa, đặt lại mật khẩu, phòng ban và vai trò");
        headerPanel.add(lblSub);

        add(headerPanel, java.awt.BorderLayout.NORTH);

        tabs.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N

        usersTab.setBackground(new java.awt.Color(244, 246, 250));
        usersTab.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 0, 0, 0));
        usersTab.setLayout(new java.awt.BorderLayout(0, 12));

        userToolbar.setBackground(new java.awt.Color(255, 255, 255));
        userToolbar.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 10));

        btnAddUser.setBackground(new java.awt.Color(37, 99, 235));
        btnAddUser.setForeground(new java.awt.Color(255, 255, 255));
        btnAddUser.setText("Thêm tài khoản");
        btnAddUser.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAddUserActionPerformed(evt);
            }
        });
        userToolbar.add(btnAddUser);

        btnEditUser.setText("Sửa");
        btnEditUser.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEditUserActionPerformed(evt);
            }
        });
        userToolbar.add(btnEditUser);

        btnLockUser.setText("Khóa / Mở khóa");
        btnLockUser.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLockUserActionPerformed(evt);
            }
        });
        userToolbar.add(btnLockUser);

        btnResetPass.setText("Đặt lại MK");
        btnResetPass.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnResetPassActionPerformed(evt);
            }
        });
        userToolbar.add(btnResetPass);

        usersTab.add(userToolbar, java.awt.BorderLayout.NORTH);

        userTableCard.setBackground(new java.awt.Color(255, 255, 255));
        userTableCard.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 10, 10, 10));
        userTableCard.setLayout(new java.awt.BorderLayout());

        userTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID", "Tên đăng nhập", "Họ tên", "Email", "Phòng ban", "Vai trò", "Trạng thái", "Đăng nhập cuối"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        userScroll.setViewportView(userTable);

        userTableCard.add(userScroll, java.awt.BorderLayout.CENTER);

        usersTab.add(userTableCard, java.awt.BorderLayout.CENTER);

        tabs.addTab("Tài khoản người dùng", usersTab);

        deptRoleTab.setBackground(new java.awt.Color(244, 246, 250));
        deptRoleTab.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 0, 0, 0));
        deptRoleTab.setLayout(new java.awt.BorderLayout(0, 12));

        deptToolbar.setBackground(new java.awt.Color(255, 255, 255));
        deptToolbar.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 10));

        btnAddDept.setBackground(new java.awt.Color(37, 99, 235));
        btnAddDept.setForeground(new java.awt.Color(255, 255, 255));
        btnAddDept.setText("Thêm phòng ban");
        btnAddDept.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAddDeptActionPerformed(evt);
            }
        });
        deptToolbar.add(btnAddDept);

        btnEditDept.setText("Sửa");
        btnEditDept.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEditDeptActionPerformed(evt);
            }
        });
        deptToolbar.add(btnEditDept);

        btnDeleteDept.setBackground(new java.awt.Color(254, 226, 226));
        btnDeleteDept.setForeground(new java.awt.Color(220, 38, 38));
        btnDeleteDept.setText("Xóa");
        btnDeleteDept.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDeleteDeptActionPerformed(evt);
            }
        });
        deptToolbar.add(btnDeleteDept);

        deptRoleTab.add(deptToolbar, java.awt.BorderLayout.NORTH);

        deptCenter.setOpaque(false);
        deptCenter.setLayout(new java.awt.BorderLayout(0, 12));

        deptCard.setBackground(new java.awt.Color(255, 255, 255));
        deptCard.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 12, 12, 12));
        deptCard.setLayout(new java.awt.BorderLayout(0, 8));

        lblDeptHeading.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblDeptHeading.setText("Danh sách phòng ban (Module mẫu đã có JdbcDepartmentRepository)");
        deptCard.add(lblDeptHeading, java.awt.BorderLayout.NORTH);

        deptTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID", "Tên phòng ban", "Người phụ trách", "Mô tả", "Trạng thái"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        deptScroll.setViewportView(deptTable);

        deptCard.add(deptScroll, java.awt.BorderLayout.CENTER);

        deptCenter.add(deptCard, java.awt.BorderLayout.CENTER);

        roleCard.setBackground(new java.awt.Color(255, 255, 255));
        roleCard.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 12, 12, 12));
        roleCard.setPreferredSize(new java.awt.Dimension(0, 210));
        roleCard.setLayout(new java.awt.BorderLayout(0, 8));

        lblRoleHeading.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblRoleHeading.setText("Danh sách vai trò hệ thống (4 vai trò cố định)");
        roleCard.add(lblRoleHeading, java.awt.BorderLayout.NORTH);

        roleTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID", "Mã vai trò", "Mô tả quyền hạn"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        roleScroll.setViewportView(roleTable);

        roleCard.add(roleScroll, java.awt.BorderLayout.CENTER);

        deptCenter.add(roleCard, java.awt.BorderLayout.SOUTH);

        deptRoleTab.add(deptCenter, java.awt.BorderLayout.CENTER);

        tabs.addTab("Phòng ban & Vai trò", deptRoleTab);

        add(tabs, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    private void btnAddUserActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddUserActionPerformed
        openUserForm(null);
    }//GEN-LAST:event_btnAddUserActionPerformed

    private void btnEditUserActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditUserActionPerformed
        User u = getSelectedUser();
        if (u != null) {
            openUserForm(u);
        }
    }//GEN-LAST:event_btnEditUserActionPerformed

    private void btnLockUserActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLockUserActionPerformed
        User u = getSelectedUser();
        if (u == null) {
            return;
        }
        ServiceFactory.getInstance().userService.toggleLock(u.getUserId(), u.isActive());
        refreshData();
    }//GEN-LAST:event_btnLockUserActionPerformed

    private void btnResetPassActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnResetPassActionPerformed
        User u = getSelectedUser();
        if (u == null) {
            return;
        }
        String newPass = JOptionPane.showInputDialog(this, "Nhập mật khẩu mới cho " + u.getUsername() + ":", "123456");
        if (newPass == null) {
            return;
        }
        try {
            ServiceFactory.getInstance().userService.resetPassword(u.getUserId(), newPass);
            DialogUtils.info(this, "Đã đặt lại mật khẩu thành công!");
        } catch (Exception ex) {
            DialogUtils.error(this, ex.getMessage());
        }
    }//GEN-LAST:event_btnResetPassActionPerformed

    private void btnAddDeptActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddDeptActionPerformed
        openDeptForm(null);
    }//GEN-LAST:event_btnAddDeptActionPerformed

    private void btnEditDeptActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditDeptActionPerformed
        Department d = getSelectedDept();
        if (d != null) {
            openDeptForm(d);
        }
    }//GEN-LAST:event_btnEditDeptActionPerformed

    private void btnDeleteDeptActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeleteDeptActionPerformed
        Department d = getSelectedDept();
        if (d == null) {
            return;
        }
        if (DialogUtils.confirm(this, "Xóa phòng ban \"" + d.getDepartmentName() + "\"?")) {
            try {
                ServiceFactory.getInstance().departmentService.deactivateOrDelete(d.getDepartmentId());
                refreshData();
            } catch (Exception ex) {
                DialogUtils.error(this, ex.getMessage());
            }
        }
    }//GEN-LAST:event_btnDeleteDeptActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAddDept;
    private javax.swing.JButton btnAddUser;
    private javax.swing.JButton btnDeleteDept;
    private javax.swing.JButton btnEditDept;
    private javax.swing.JButton btnEditUser;
    private javax.swing.JButton btnLockUser;
    private javax.swing.JButton btnResetPass;
    private javax.swing.JPanel deptCard;
    private javax.swing.JPanel deptCenter;
    private javax.swing.JPanel deptRoleTab;
    private javax.swing.JScrollPane deptScroll;
    private javax.swing.JTable deptTable;
    private javax.swing.JPanel deptToolbar;
    private javax.swing.JPanel headerPanel;
    private javax.swing.JLabel lblDeptHeading;
    private javax.swing.JLabel lblRoleHeading;
    private javax.swing.JLabel lblSub;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JPanel roleCard;
    private javax.swing.JScrollPane roleScroll;
    private javax.swing.JTable roleTable;
    private javax.swing.JTabbedPane tabs;
    private javax.swing.JScrollPane userScroll;
    private javax.swing.JTable userTable;
    private javax.swing.JPanel userTableCard;
    private javax.swing.JPanel userToolbar;
    private javax.swing.JPanel usersTab;
    // End of variables declaration//GEN-END:variables
}
