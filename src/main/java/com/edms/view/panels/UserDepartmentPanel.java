package com.edms.view.panels;

import com.edms.model.Department;
import com.edms.model.Role;
import com.edms.model.User;
import com.edms.service.ServiceFactory;
import com.edms.utils.DateTimeUtils;
import com.edms.utils.DialogUtils;
import com.edms.view.components.ActionButton;
import com.edms.view.components.PillBadgeCellRenderer;
import com.edms.view.components.RoundedPanel;
import com.edms.view.components.StyledTable;
import com.edms.view.components.VectorIcons;
import com.edms.view.dialogs.DepartmentFormDialog;
import com.edms.view.dialogs.UserFormDialog;
import com.edms.view.theme.AppColors;
import com.edms.view.theme.AppFonts;
import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/**
 * Phụ trách: Thành viên 1 (TV1) - Quản lý Tài khoản, Phòng ban & Vai trò (2 tab gọn).
 */
public class UserDepartmentPanel extends JPanel implements RefreshablePanel {

    private final DefaultTableModel userModel;
    private final StyledTable userTable;
    private List<User> users = List.of();

    private final DefaultTableModel deptModel;
    private final StyledTable deptTable;
    private List<Department> departments = List.of();

    private final DefaultTableModel roleModel;

    public UserDepartmentPanel() {
        setLayout(new BorderLayout(0, 14));
        setBackground(AppColors.CONTENT_BG);
        setBorder(new EmptyBorder(20, 24, 20, 24));

        JPanel header = new JPanel(new GridLayout(2, 1, 0, 2));
        header.setOpaque(false);
        JLabel title = new JLabel("Tài khoản & Phòng ban");
        title.setFont(AppFonts.PAGE_TITLE);
        title.setForeground(AppColors.TEXT_PRIMARY);
        JLabel sub = new JLabel("Quản lý người dùng, khóa/mở khóa, đặt lại mật khẩu, phòng ban và danh sách vai trò");
        sub.setFont(AppFonts.SUBTITLE);
        sub.setForeground(AppColors.TEXT_SECONDARY);
        header.add(title);
        header.add(sub);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(AppFonts.BODY_BOLD);

        userModel = new DefaultTableModel(new String[]{"ID", "Tên đăng nhập", "Họ tên", "Email", "Phòng ban", "Vai trò", "Trạng thái", "Đăng nhập cuối"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        userTable = new StyledTable(userModel);
        userTable.getColumnModel().getColumn(0).setPreferredWidth(40);
        userTable.getColumnModel().getColumn(6).setCellRenderer(new PillBadgeCellRenderer(AppColors::statusBadgeColor));
        tabs.addTab("Tài khoản người dùng", buildUsersTab());

        deptModel = new DefaultTableModel(new String[]{"ID", "Tên phòng ban", "Người phụ trách", "Mô tả", "Trạng thái"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        deptTable = new StyledTable(deptModel);
        deptTable.getColumnModel().getColumn(0).setPreferredWidth(40);
        deptTable.getColumnModel().getColumn(4).setCellRenderer(new PillBadgeCellRenderer(AppColors::statusBadgeColor));

        roleModel = new DefaultTableModel(new String[]{"ID", "Mã vai trò", "Mô tả quyền hạn"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabs.addTab("Phòng ban & Vai trò", buildDeptRoleTab());

        add(header, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
        refreshData();
    }

    private JPanel buildUsersTab() {
        JPanel p = new JPanel(new BorderLayout(0, 12));
        p.setBackground(AppColors.CONTENT_BG);
        p.setBorder(new EmptyBorder(12, 0, 0, 0));

        RoundedPanel bar = new RoundedPanel(new FlowLayout(FlowLayout.LEFT, 8, 10));
        JButton btnAdd = ActionButton.primary("Thêm tài khoản", VectorIcons.Type.PLUS);
        btnAdd.addActionListener(e -> openUserForm(null));
        JButton btnEdit = ActionButton.secondary("Sửa", VectorIcons.Type.EDIT);
        btnEdit.addActionListener(e -> {
            User u = getSelectedUser();
            if (u != null) openUserForm(u);
        });
        JButton btnLock = ActionButton.secondary("Khóa / Mở khóa", VectorIcons.Type.LOCK);
        btnLock.addActionListener(e -> toggleLockUser());
        JButton btnReset = ActionButton.secondary("Đặt lại MK", VectorIcons.Type.KEY);
        btnReset.addActionListener(e -> resetPassword());
        bar.add(btnAdd);
        bar.add(btnEdit);
        bar.add(btnLock);
        bar.add(btnReset);

        RoundedPanel card = new RoundedPanel(new BorderLayout());
        card.setBorder(new EmptyBorder(10, 10, 10, 10));
        card.add(StyledTable.wrap(userTable), BorderLayout.CENTER);

        p.add(bar, BorderLayout.NORTH);
        p.add(card, BorderLayout.CENTER);
        return p;
    }

    private JPanel buildDeptRoleTab() {
        JPanel p = new JPanel(new BorderLayout(0, 12));
        p.setBackground(AppColors.CONTENT_BG);
        p.setBorder(new EmptyBorder(12, 0, 0, 0));

        RoundedPanel bar = new RoundedPanel(new FlowLayout(FlowLayout.LEFT, 8, 10));
        JButton btnAdd = ActionButton.primary("Thêm phòng ban", VectorIcons.Type.PLUS);
        btnAdd.addActionListener(e -> openDeptForm(null));
        JButton btnEdit = ActionButton.secondary("Sửa", VectorIcons.Type.EDIT);
        btnEdit.addActionListener(e -> {
            Department d = getSelectedDept();
            if (d != null) openDeptForm(d);
        });
        JButton btnDelete = ActionButton.danger("Xóa", VectorIcons.Type.TRASH);
        btnDelete.addActionListener(e -> deleteDept());
        bar.add(btnAdd);
        bar.add(btnEdit);
        bar.add(btnDelete);

        RoundedPanel deptCard = new RoundedPanel(new BorderLayout(0, 8));
        deptCard.setBorder(new EmptyBorder(12, 12, 12, 12));
        JLabel deptLbl = new JLabel("Danh sách phòng ban (Module mẫu đã có sẵn JdbcDepartmentRepository)");
        deptLbl.setFont(AppFonts.SECTION_TITLE);
        deptCard.add(deptLbl, BorderLayout.NORTH);
        deptCard.add(StyledTable.wrap(deptTable), BorderLayout.CENTER);

        RoundedPanel roleCard = new RoundedPanel(new BorderLayout(0, 8));
        roleCard.setPreferredSize(new Dimension(0, 210));
        roleCard.setBorder(new EmptyBorder(12, 12, 12, 12));
        JLabel roleLbl = new JLabel("Danh sách vai trò hệ thống (4 vai trò cố định)");
        roleLbl.setFont(AppFonts.SECTION_TITLE);
        roleCard.add(roleLbl, BorderLayout.NORTH);
        roleCard.add(StyledTable.wrap(new StyledTable(roleModel)), BorderLayout.CENTER);

        JPanel center = new JPanel(new BorderLayout(0, 12));
        center.setOpaque(false);
        center.add(deptCard, BorderLayout.CENTER);
        center.add(roleCard, BorderLayout.SOUTH);

        p.add(bar, BorderLayout.NORTH);
        p.add(center, BorderLayout.CENTER);
        return p;
    }

    @Override
    public void refreshData() {
        ServiceFactory sf = ServiceFactory.getInstance();
        users = sf.userService.findAll();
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
        deptModel.setRowCount(0);
        for (Department d : departments) {
            deptModel.addRow(new Object[]{
                    d.getDepartmentId(), d.getDepartmentName(), d.getManagerName(),
                    d.getDescription(), "ACTIVE".equalsIgnoreCase(d.getStatus()) ? "Hoạt động" : "Ngừng sử dụng"
            });
        }

        roleModel.setRowCount(0);
        for (Role r : sf.userService.findAllRoles()) {
            roleModel.addRow(new Object[]{r.getRoleId(), r.getRoleName(), r.getDescription()});
        }
    }

    private User getSelectedUser() {
        int row = userTable.getSelectedModelRow();
        if (row < 0) {
            DialogUtils.warn(this, "Vui lòng chọn một tài khoản.");
            return null;
        }
        return users.get(row);
    }

    private Department getSelectedDept() {
        int row = deptTable.getSelectedModelRow();
        if (row < 0) {
            DialogUtils.warn(this, "Vui lòng chọn một phòng ban.");
            return null;
        }
        return departments.get(row);
    }

    private void openUserForm(User u) {
        UserFormDialog dlg = new UserFormDialog(SwingUtilities.getWindowAncestor(this), u);
        dlg.setVisible(true);
        if (dlg.isSaved()) refreshData();
    }

    private void toggleLockUser() {
        User u = getSelectedUser();
        if (u == null) return;
        boolean lock = u.isActive();
        ServiceFactory.getInstance().userService.toggleLock(u.getUserId(), lock);
        refreshData();
    }

    private void resetPassword() {
        User u = getSelectedUser();
        if (u == null) return;
        String newPass = JOptionPane.showInputDialog(this, "Nhập mật khẩu mới cho " + u.getUsername() + ":", "123456");
        if (newPass == null) return;
        try {
            ServiceFactory.getInstance().userService.resetPassword(u.getUserId(), newPass);
            DialogUtils.info(this, "Đã đặt lại mật khẩu thành công!");
        } catch (Exception ex) {
            DialogUtils.error(this, ex.getMessage());
        }
    }

    private void openDeptForm(Department d) {
        DepartmentFormDialog dlg = new DepartmentFormDialog(SwingUtilities.getWindowAncestor(this), d);
        dlg.setVisible(true);
        if (dlg.isSaved()) refreshData();
    }

    private void deleteDept() {
        Department d = getSelectedDept();
        if (d == null) return;
        if (DialogUtils.confirm(this, "Xóa phòng ban \"" + d.getDepartmentName() + "\"?")) {
            try {
                ServiceFactory.getInstance().departmentService.deactivateOrDelete(d.getDepartmentId());
                refreshData();
            } catch (Exception ex) {
                DialogUtils.error(this, ex.getMessage());
            }
        }
    }
}
