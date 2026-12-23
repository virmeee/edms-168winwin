package com.edms.view;

import com.edms.config.AppConfig;
import com.edms.model.RoleType;
import com.edms.model.User;
import com.edms.service.ServiceFactory;
import com.edms.utils.DialogUtils;
import com.edms.utils.SessionManager;
import com.edms.view.components.VectorIcons;
import com.edms.view.dialogs.ChangePasswordDialog;
import com.edms.view.panels.*;
import com.edms.view.theme.AppColors;
import com.edms.view.theme.UiStyler;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;

/**
 * Cửa sổ chính duy nhất của EDMS 168winwin.
 * Đã chuyển sang NetBeans GUI Builder (.java + .form): mở tab Design để chỉnh sửa Sidebar & Header trực quan.
 */
public class MainFrame extends javax.swing.JFrame {

    private final Map<String, JButton> navButtons = new LinkedHashMap<>();
    private final Map<String, VectorIcons.Type> navIcons = new LinkedHashMap<>();
    private final Map<String, RefreshablePanel> panels = new LinkedHashMap<>();
    private SearchSharePanel searchSharePanel;

    public MainFrame() {
        initComponents();
        setupUi();
    }

    private void setupUi() {
        setSize(1340, 820);
        setLocationRelativeTo(null);

        headerPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, AppColors.BORDER),
                BorderFactory.createEmptyBorder(10, 24, 10, 24)
        ));
        sidebarFooter.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(0x23, 0x35, 0x4D)),
                BorderFactory.createEmptyBorder(10, 12, 14, 12)
        ));

        String modeText = "●  " + AppConfig.getModeBadgeText();
        lblSidebarMode.setText(modeText);
        lblHeaderMode.setText("  " + modeText + "  ");

        UiStyler.styleTextField(globalSearchField, "Tìm kiếm tài liệu nhanh... (Enter)", VectorIcons.Type.SEARCH);
        btnBell.setIcon(VectorIcons.of(VectorIcons.Type.BELL, 18, AppColors.TEXT_SECONDARY));
        btnBell.setText("");

        User current = SessionManager.getCurrentUser();
        lblUserName.setText(current == null ? "Khách" : current.getFullName());
        lblUserRole.setText(SessionManager.getCurrentRole().getDisplayName());

        // Đăng ký 9 panel vào CardLayout trung tâm
        registerPanel("DASHBOARD", new DashboardPanel());
        registerPanel("DOCUMENT", new DocumentPanel());
        searchSharePanel = new SearchSharePanel();
        registerPanel("SEARCH_SHARE", searchSharePanel);
        registerPanel("APPROVAL", new ApprovalPanel());
        registerPanel("CATEGORY", new CategoryPanel());
        registerPanel("USER_DEPT", new UserDepartmentPanel());
        registerPanel("PERMISSION", new PermissionPanel());
        registerPanel("LOG", new ActivityLogPanel());
        registerPanel("REPORT", new ReportPanel());

        // Map nút Sidebar với icon
        registerNav("DASHBOARD", btnNavDashboard, VectorIcons.Type.DASHBOARD);
        registerNav("DOCUMENT", btnNavDocument, VectorIcons.Type.DOCUMENT);
        registerNav("SEARCH_SHARE", btnNavSearchShare, VectorIcons.Type.SEARCH);
        registerNav("APPROVAL", btnNavApproval, VectorIcons.Type.CHECK);
        registerNav("CATEGORY", btnNavCategory, VectorIcons.Type.FOLDER);
        registerNav("USER_DEPT", btnNavUserDept, VectorIcons.Type.USERS);
        registerNav("PERMISSION", btnNavPermission, VectorIcons.Type.SHIELD);
        registerNav("LOG", btnNavLog, VectorIcons.Type.LOG);
        registerNav("REPORT", btnNavReport, VectorIcons.Type.CHART);

        UiStyler.styleSidebarButton(btnChangePass, VectorIcons.Type.KEY, false);
        UiStyler.styleSidebarButton(btnLogout, VectorIcons.Type.LOGOUT, false);

        // Phân quyền hiển thị menu theo vai trò
        RoleType role = SessionManager.getCurrentRole();
        btnNavApproval.setVisible(role != RoleType.VIEWER);
        boolean showAdmin = role == RoleType.ADMIN || role == RoleType.MANAGER;
        lblGroupAdmin.setVisible(showAdmin);
        btnNavCategory.setVisible(showAdmin);
        btnNavUserDept.setVisible(role == RoleType.ADMIN);
        btnNavPermission.setVisible(showAdmin);
        btnNavLog.setVisible(showAdmin);
        btnNavReport.setVisible(showAdmin);

        switchPanel("DOCUMENT");
    }

    private void registerPanel(String key, RefreshablePanel panel) {
        panels.put(key, panel);
        contentArea.add((Component) panel, key);
    }

    private void registerNav(String key, JButton button, VectorIcons.Type icon) {
        navButtons.put(key, button);
        navIcons.put(key, icon);
    }

    public void switchPanel(String key) {
        if (!panels.containsKey(key)) {
            return;
        }
        CardLayout layout = (CardLayout) contentArea.getLayout();
        layout.show(contentArea, key);
        navButtons.forEach((k, btn) -> UiStyler.styleSidebarButton(btn, navIcons.get(k), k.equals(key)));
        panels.get(key).refreshData();
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        sidebarPanel = new javax.swing.JPanel();
        sidebarTop = new javax.swing.JPanel();
        logoRow = new javax.swing.JPanel();
        lblLogo = new javax.swing.JLabel();
        lblEdms = new javax.swing.JLabel();
        unitCard = new javax.swing.JPanel();
        lblUnitTitle = new javax.swing.JLabel();
        lblUnitName = new javax.swing.JLabel();
        lblUnitSub = new javax.swing.JLabel();
        lblSidebarMode = new javax.swing.JLabel();
        navPanel = new javax.swing.JPanel();
        lblGroupOps = new javax.swing.JLabel();
        btnNavDashboard = new javax.swing.JButton();
        btnNavDocument = new javax.swing.JButton();
        btnNavSearchShare = new javax.swing.JButton();
        btnNavApproval = new javax.swing.JButton();
        lblGroupAdmin = new javax.swing.JLabel();
        btnNavCategory = new javax.swing.JButton();
        btnNavUserDept = new javax.swing.JButton();
        btnNavPermission = new javax.swing.JButton();
        btnNavLog = new javax.swing.JButton();
        btnNavReport = new javax.swing.JButton();
        sidebarFooter = new javax.swing.JPanel();
        btnChangePass = new javax.swing.JButton();
        btnLogout = new javax.swing.JButton();
        rightContainer = new javax.swing.JPanel();
        headerPanel = new javax.swing.JPanel();
        headerLeft = new javax.swing.JPanel();
        globalSearchField = new javax.swing.JTextField();
        lblHeaderMode = new javax.swing.JLabel();
        headerRight = new javax.swing.JPanel();
        btnBell = new javax.swing.JButton();
        userText = new javax.swing.JPanel();
        lblUserName = new javax.swing.JLabel();
        lblUserRole = new javax.swing.JLabel();
        contentArea = new javax.swing.JPanel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("168winwin EDMS — Hệ thống Quản lý Tài liệu Điện tử");
        setMinimumSize(new java.awt.Dimension(1120, 680));
        setPreferredSize(new java.awt.Dimension(1340, 820));

        sidebarPanel.setBackground(new java.awt.Color(20, 35, 54));
        sidebarPanel.setPreferredSize(new java.awt.Dimension(245, 820));
        sidebarPanel.setLayout(new java.awt.BorderLayout());

        sidebarTop.setBorder(javax.swing.BorderFactory.createEmptyBorder(18, 16, 10, 16));
        sidebarTop.setOpaque(false);
        sidebarTop.setLayout(new java.awt.BorderLayout(0, 12));

        logoRow.setOpaque(false);
        logoRow.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 0));

        lblLogo.setFont(new java.awt.Font("Segoe UI", 1, 19)); // NOI18N
        lblLogo.setForeground(new java.awt.Color(255, 255, 255));
        lblLogo.setText("168winwin");
        logoRow.add(lblLogo);

        lblEdms.setBackground(new java.awt.Color(36, 59, 85));
        lblEdms.setFont(new java.awt.Font("Segoe UI", 1, 10)); // NOI18N
        lblEdms.setForeground(new java.awt.Color(255, 255, 255));
        lblEdms.setText("  EDMS  ");
        lblEdms.setOpaque(true);
        logoRow.add(lblEdms);

        sidebarTop.add(logoRow, java.awt.BorderLayout.NORTH);

        unitCard.setBackground(new java.awt.Color(27, 46, 70));
        unitCard.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 12, 10, 12));
        unitCard.setLayout(new java.awt.GridLayout(4, 1, 0, 2));

        lblUnitTitle.setFont(new java.awt.Font("Segoe UI", 1, 10)); // NOI18N
        lblUnitTitle.setForeground(new java.awt.Color(124, 145, 171));
        lblUnitTitle.setText("ĐƠN VỊ");
        unitCard.add(lblUnitTitle);

        lblUnitName.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblUnitName.setForeground(new java.awt.Color(255, 255, 255));
        lblUnitName.setText("Nhóm 168winwin");
        unitCard.add(lblUnitName);

        lblUnitSub.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblUnitSub.setForeground(new java.awt.Color(203, 213, 225));
        lblUnitSub.setText("Quản lý Tài liệu");
        unitCard.add(lblUnitSub);

        lblSidebarMode.setFont(new java.awt.Font("Segoe UI", 1, 10)); // NOI18N
        lblSidebarMode.setForeground(new java.awt.Color(251, 191, 36));
        lblSidebarMode.setText("● CHẾ ĐỘ MOCK");
        unitCard.add(lblSidebarMode);

        sidebarTop.add(unitCard, java.awt.BorderLayout.CENTER);

        sidebarPanel.add(sidebarTop, java.awt.BorderLayout.NORTH);

        navPanel.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 12, 8, 12));
        navPanel.setOpaque(false);
        navPanel.setLayout(new java.awt.GridLayout(11, 1, 0, 3));

        lblGroupOps.setFont(new java.awt.Font("Segoe UI", 1, 10)); // NOI18N
        lblGroupOps.setForeground(new java.awt.Color(124, 145, 171));
        lblGroupOps.setText("   NGHIỆP VỤ");
        navPanel.add(lblGroupOps);

        btnNavDashboard.setBackground(new java.awt.Color(20, 35, 54));
        btnNavDashboard.setForeground(new java.awt.Color(203, 213, 225));
        btnNavDashboard.setText("Tổng quan");
        btnNavDashboard.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnNavDashboard.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNavDashboardActionPerformed(evt);
            }
        });
        navPanel.add(btnNavDashboard);

        btnNavDocument.setBackground(new java.awt.Color(36, 59, 85));
        btnNavDocument.setForeground(new java.awt.Color(255, 255, 255));
        btnNavDocument.setText("Tài liệu");
        btnNavDocument.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnNavDocument.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNavDocumentActionPerformed(evt);
            }
        });
        navPanel.add(btnNavDocument);

        btnNavSearchShare.setBackground(new java.awt.Color(20, 35, 54));
        btnNavSearchShare.setForeground(new java.awt.Color(203, 213, 225));
        btnNavSearchShare.setText("Tìm kiếm & Chia sẻ");
        btnNavSearchShare.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnNavSearchShare.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNavSearchShareActionPerformed(evt);
            }
        });
        navPanel.add(btnNavSearchShare);

        btnNavApproval.setBackground(new java.awt.Color(20, 35, 54));
        btnNavApproval.setForeground(new java.awt.Color(203, 213, 225));
        btnNavApproval.setText("Phê duyệt");
        btnNavApproval.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnNavApproval.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNavApprovalActionPerformed(evt);
            }
        });
        navPanel.add(btnNavApproval);

        lblGroupAdmin.setFont(new java.awt.Font("Segoe UI", 1, 10)); // NOI18N
        lblGroupAdmin.setForeground(new java.awt.Color(124, 145, 171));
        lblGroupAdmin.setText("   QUẢN TRỊ");
        navPanel.add(lblGroupAdmin);

        btnNavCategory.setBackground(new java.awt.Color(20, 35, 54));
        btnNavCategory.setForeground(new java.awt.Color(203, 213, 225));
        btnNavCategory.setText("Danh mục");
        btnNavCategory.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnNavCategory.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNavCategoryActionPerformed(evt);
            }
        });
        navPanel.add(btnNavCategory);

        btnNavUserDept.setBackground(new java.awt.Color(20, 35, 54));
        btnNavUserDept.setForeground(new java.awt.Color(203, 213, 225));
        btnNavUserDept.setText("Tài khoản & Phòng ban");
        btnNavUserDept.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnNavUserDept.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNavUserDeptActionPerformed(evt);
            }
        });
        navPanel.add(btnNavUserDept);

        btnNavPermission.setBackground(new java.awt.Color(20, 35, 54));
        btnNavPermission.setForeground(new java.awt.Color(203, 213, 225));
        btnNavPermission.setText("Phân quyền");
        btnNavPermission.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnNavPermission.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNavPermissionActionPerformed(evt);
            }
        });
        navPanel.add(btnNavPermission);

        btnNavLog.setBackground(new java.awt.Color(20, 35, 54));
        btnNavLog.setForeground(new java.awt.Color(203, 213, 225));
        btnNavLog.setText("Nhật ký hoạt động");
        btnNavLog.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnNavLog.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNavLogActionPerformed(evt);
            }
        });
        navPanel.add(btnNavLog);

        btnNavReport.setBackground(new java.awt.Color(20, 35, 54));
        btnNavReport.setForeground(new java.awt.Color(203, 213, 225));
        btnNavReport.setText("Báo cáo & Thống kê");
        btnNavReport.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnNavReport.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNavReportActionPerformed(evt);
            }
        });
        navPanel.add(btnNavReport);

        sidebarPanel.add(navPanel, java.awt.BorderLayout.CENTER);

        sidebarFooter.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 12, 14, 12));
        sidebarFooter.setOpaque(false);
        sidebarFooter.setLayout(new java.awt.GridLayout(2, 1, 0, 4));

        btnChangePass.setBackground(new java.awt.Color(20, 35, 54));
        btnChangePass.setForeground(new java.awt.Color(203, 213, 225));
        btnChangePass.setText("Đổi mật khẩu");
        btnChangePass.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnChangePass.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnChangePassActionPerformed(evt);
            }
        });
        sidebarFooter.add(btnChangePass);

        btnLogout.setBackground(new java.awt.Color(20, 35, 54));
        btnLogout.setForeground(new java.awt.Color(203, 213, 225));
        btnLogout.setText("Đăng xuất");
        btnLogout.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnLogout.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLogoutActionPerformed(evt);
            }
        });
        sidebarFooter.add(btnLogout);

        sidebarPanel.add(sidebarFooter, java.awt.BorderLayout.SOUTH);

        getContentPane().add(sidebarPanel, java.awt.BorderLayout.WEST);

        rightContainer.setBackground(new java.awt.Color(244, 246, 250));
        rightContainer.setLayout(new java.awt.BorderLayout());

        headerPanel.setBackground(new java.awt.Color(255, 255, 255));
        headerPanel.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 24, 10, 24));
        headerPanel.setPreferredSize(new java.awt.Dimension(1000, 62));
        headerPanel.setLayout(new java.awt.BorderLayout(16, 0));

        headerLeft.setOpaque(false);
        headerLeft.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 12, 2));

        globalSearchField.setPreferredSize(new java.awt.Dimension(290, 36));
        globalSearchField.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                globalSearchFieldActionPerformed(evt);
            }
        });
        headerLeft.add(globalSearchField);

        lblHeaderMode.setBackground(new java.awt.Color(254, 243, 199));
        lblHeaderMode.setFont(new java.awt.Font("Segoe UI", 1, 11)); // NOI18N
        lblHeaderMode.setForeground(new java.awt.Color(146, 64, 14));
        lblHeaderMode.setText("  ● CHẾ ĐỘ MOCK  ");
        lblHeaderMode.setOpaque(true);
        headerLeft.add(lblHeaderMode);

        headerPanel.add(headerLeft, java.awt.BorderLayout.WEST);

        headerRight.setOpaque(false);
        headerRight.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 12, 2));

        btnBell.setText("Thông báo");
        btnBell.setBorderPainted(false);
        btnBell.setContentAreaFilled(false);
        btnBell.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBellActionPerformed(evt);
            }
        });
        headerRight.add(btnBell);

        userText.setOpaque(false);
        userText.setLayout(new java.awt.GridLayout(2, 1));

        lblUserName.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblUserName.setForeground(new java.awt.Color(15, 23, 42));
        lblUserName.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblUserName.setText("Nguyễn Minh Anh");
        userText.add(lblUserName);

        lblUserRole.setFont(new java.awt.Font("Segoe UI", 1, 10)); // NOI18N
        lblUserRole.setForeground(new java.awt.Color(148, 163, 184));
        lblUserRole.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblUserRole.setText("Quản trị viên");
        userText.add(lblUserRole);

        headerRight.add(userText);

        headerPanel.add(headerRight, java.awt.BorderLayout.EAST);

        rightContainer.add(headerPanel, java.awt.BorderLayout.NORTH);

        contentArea.setBackground(new java.awt.Color(244, 246, 250));
        contentArea.setLayout(new java.awt.CardLayout());
        rightContainer.add(contentArea, java.awt.BorderLayout.CENTER);

        getContentPane().add(rightContainer, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnNavDashboardActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNavDashboardActionPerformed
        switchPanel("DASHBOARD");
    }//GEN-LAST:event_btnNavDashboardActionPerformed

    private void btnNavDocumentActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNavDocumentActionPerformed
        switchPanel("DOCUMENT");
    }//GEN-LAST:event_btnNavDocumentActionPerformed

    private void btnNavSearchShareActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNavSearchShareActionPerformed
        switchPanel("SEARCH_SHARE");
    }//GEN-LAST:event_btnNavSearchShareActionPerformed

    private void btnNavApprovalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNavApprovalActionPerformed
        switchPanel("APPROVAL");
    }//GEN-LAST:event_btnNavApprovalActionPerformed

    private void btnNavCategoryActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNavCategoryActionPerformed
        switchPanel("CATEGORY");
    }//GEN-LAST:event_btnNavCategoryActionPerformed

    private void btnNavUserDeptActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNavUserDeptActionPerformed
        switchPanel("USER_DEPT");
    }//GEN-LAST:event_btnNavUserDeptActionPerformed

    private void btnNavPermissionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNavPermissionActionPerformed
        switchPanel("PERMISSION");
    }//GEN-LAST:event_btnNavPermissionActionPerformed

    private void btnNavLogActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNavLogActionPerformed
        switchPanel("LOG");
    }//GEN-LAST:event_btnNavLogActionPerformed

    private void btnNavReportActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNavReportActionPerformed
        switchPanel("REPORT");
    }//GEN-LAST:event_btnNavReportActionPerformed

    private void btnChangePassActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnChangePassActionPerformed
        new ChangePasswordDialog(this).setVisible(true);
    }//GEN-LAST:event_btnChangePassActionPerformed

    private void btnLogoutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLogoutActionPerformed
        if (DialogUtils.confirm(this, "Bạn muốn đăng xuất khỏi hệ thống?")) {
            ServiceFactory.getInstance().authService.logout();
            new LoginFrame().setVisible(true);
            dispose();
        }
    }//GEN-LAST:event_btnLogoutActionPerformed

    private void globalSearchFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_globalSearchFieldActionPerformed
        String kw = globalSearchField.getText().trim();
        switchPanel("SEARCH_SHARE");
        searchSharePanel.applyQuickSearch(kw);
    }//GEN-LAST:event_globalSearchFieldActionPerformed

    private void btnBellActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBellActionPerformed
        long pending = ServiceFactory.getInstance().reportService.getSummary().pendingDocuments();
        int shares = ServiceFactory.getInstance().shareService.findAll().size();
        DialogUtils.info(this, "Thông báo hệ thống:\n• Tài liệu đang chờ phê duyệt: " + pending
                + "\n• Lượt chia sẻ đang lưu: " + shares);
    }//GEN-LAST:event_btnBellActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBell;
    private javax.swing.JButton btnChangePass;
    private javax.swing.JButton btnLogout;
    private javax.swing.JButton btnNavApproval;
    private javax.swing.JButton btnNavCategory;
    private javax.swing.JButton btnNavDashboard;
    private javax.swing.JButton btnNavDocument;
    private javax.swing.JButton btnNavLog;
    private javax.swing.JButton btnNavPermission;
    private javax.swing.JButton btnNavReport;
    private javax.swing.JButton btnNavSearchShare;
    private javax.swing.JButton btnNavUserDept;
    private javax.swing.JPanel contentArea;
    private javax.swing.JTextField globalSearchField;
    private javax.swing.JPanel headerLeft;
    private javax.swing.JPanel headerPanel;
    private javax.swing.JPanel headerRight;
    private javax.swing.JLabel lblEdms;
    private javax.swing.JLabel lblGroupAdmin;
    private javax.swing.JLabel lblGroupOps;
    private javax.swing.JLabel lblHeaderMode;
    private javax.swing.JLabel lblLogo;
    private javax.swing.JLabel lblSidebarMode;
    private javax.swing.JLabel lblUnitName;
    private javax.swing.JLabel lblUnitSub;
    private javax.swing.JLabel lblUnitTitle;
    private javax.swing.JLabel lblUserName;
    private javax.swing.JLabel lblUserRole;
    private javax.swing.JPanel logoRow;
    private javax.swing.JPanel navPanel;
    private javax.swing.JPanel rightContainer;
    private javax.swing.JPanel sidebarFooter;
    private javax.swing.JPanel sidebarPanel;
    private javax.swing.JPanel sidebarTop;
    private javax.swing.JPanel unitCard;
    private javax.swing.JPanel userText;
    // End of variables declaration//GEN-END:variables
}
