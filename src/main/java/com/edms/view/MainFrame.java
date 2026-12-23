package com.edms.view;

import com.edms.config.AppConfig;
import com.edms.model.RoleType;
import com.edms.model.User;
import com.edms.service.ServiceFactory;
import com.edms.utils.DialogUtils;
import com.edms.utils.SessionManager;
import com.edms.view.components.PillBadge;
import com.edms.view.components.RoundedPanel;
import com.edms.view.components.SidebarNavButton;
import com.edms.view.components.VectorIcons;
import com.edms.view.dialogs.ChangePasswordDialog;
import com.edms.view.panels.*;
import com.edms.view.theme.AppColors;
import com.edms.view.theme.AppFonts;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/**
 * Cửa sổ chính duy nhất của EDMS 168winwin.
 * Bố cục bám sát ảnh mẫu: Sidebar xanh navy đậm (2 nhóm) + Header trắng + CardLayout trung tâm.
 */
public class MainFrame extends JFrame {

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentArea = new JPanel(cardLayout);
    private final Map<String, SidebarNavButton> navButtons = new LinkedHashMap<>();
    private final Map<String, RefreshablePanel> panels = new LinkedHashMap<>();
    private final JTextField globalSearchField = new JTextField();

    private SearchSharePanel searchSharePanel;

    public MainFrame() {
        User current = SessionManager.getCurrentUser();
        setTitle("168winwin EDMS — Hệ thống Quản lý Tài liệu Điện tử");
        setSize(1340, 820);
        setMinimumSize(new Dimension(1120, 680));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(AppColors.CONTENT_BG);

        initPanels();

        JPanel sidebar = buildSidebar(current);
        JPanel header = buildHeader(current);

        JPanel rightContainer = new JPanel(new BorderLayout());
        rightContainer.setBackground(AppColors.CONTENT_BG);
        rightContainer.add(header, BorderLayout.NORTH);
        rightContainer.add(contentArea, BorderLayout.CENTER);

        root.add(sidebar, BorderLayout.WEST);
        root.add(rightContainer, BorderLayout.CENTER);
        setContentPane(root);

        switchPanel("DOCUMENT");
    }

    private void initPanels() {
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
    }

    private void registerPanel(String key, RefreshablePanel panel) {
        panels.put(key, panel);
        contentArea.add((Component) panel, key);
    }

    private JPanel buildSidebar(User current) {
        RoleType role = SessionManager.getCurrentRole();

        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(245, 0));
        sidebar.setBackground(AppColors.SIDEBAR_BG);

        // Top Brand + Workspace card
        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setOpaque(false);
        top.setBorder(new EmptyBorder(18, 16, 12, 16));

        JPanel logoRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        logoRow.setOpaque(false);
        logoRow.setAlignmentX(LEFT_ALIGNMENT);
        JLabel logo = new JLabel("168winwin");
        logo.setFont(new Font(AppFonts.FAMILY, Font.BOLD, 19));
        logo.setForeground(Color.WHITE);
        logoRow.add(logo);
        logoRow.add(new PillBadge("EDMS", AppColors.SIDEBAR_ACTIVE, Color.WHITE));

        RoundedPanel unitCard = new RoundedPanel(10, AppColors.SIDEBAR_CARD, null);
        unitCard.setLayout(new BoxLayout(unitCard, BoxLayout.Y_AXIS));
        unitCard.setBorder(new EmptyBorder(10, 12, 10, 12));
        unitCard.setAlignmentX(LEFT_ALIGNMENT);
        unitCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));

        JLabel unitLabel = new JLabel("ĐƠN VỊ");
        unitLabel.setFont(AppFonts.TINY_BOLD);
        unitLabel.setForeground(AppColors.SIDEBAR_MUTED);

        JLabel unitName = new JLabel("Nhóm 168winwin");
        unitName.setFont(AppFonts.BODY_BOLD);
        unitName.setForeground(Color.WHITE);

        JLabel unitSub = new JLabel("Quản lý Tài liệu");
        unitSub.setFont(AppFonts.SMALL);
        unitSub.setForeground(AppColors.SIDEBAR_TEXT);

        PillBadge modeBadge = new PillBadge("● " + AppConfig.getModeBadgeText(),
                new Color(0x45, 0x33, 0x0A), new Color(0xFB, 0xBF, 0x24));
        modeBadge.setAlignmentX(LEFT_ALIGNMENT);

        unitCard.add(unitLabel);
        unitCard.add(Box.createVerticalStrut(2));
        unitCard.add(unitName);
        unitCard.add(unitSub);
        unitCard.add(Box.createVerticalStrut(6));
        unitCard.add(modeBadge);

        top.add(logoRow);
        top.add(Box.createVerticalStrut(14));
        top.add(unitCard);

        // Menu 2 nhóm giống ảnh mẫu
        JPanel navList = new JPanel();
        navList.setLayout(new BoxLayout(navList, BoxLayout.Y_AXIS));
        navList.setOpaque(false);
        navList.setBorder(new EmptyBorder(8, 12, 8, 12));

        navList.add(makeSectionLabel("NGHIỆP VỤ"));
        addNav(navList, "DASHBOARD", "Tổng quan", VectorIcons.Type.DASHBOARD, true);
        addNav(navList, "DOCUMENT", "Tài liệu", VectorIcons.Type.DOCUMENT, true);
        addNav(navList, "SEARCH_SHARE", "Tìm kiếm & Chia sẻ", VectorIcons.Type.SEARCH, true);
        addNav(navList, "APPROVAL", "Phê duyệt", VectorIcons.Type.CHECK, role != RoleType.VIEWER);

        navList.add(Box.createVerticalStrut(14));
        boolean showAdminGroup = role == RoleType.ADMIN || role == RoleType.MANAGER;
        if (showAdminGroup) {
            navList.add(makeSectionLabel("QUẢN TRỊ"));
            addNav(navList, "CATEGORY", "Danh mục", VectorIcons.Type.FOLDER, true);
            addNav(navList, "USER_DEPT", "Tài khoản & Phòng ban", VectorIcons.Type.USERS, role == RoleType.ADMIN);
            addNav(navList, "PERMISSION", "Phân quyền", VectorIcons.Type.SHIELD, true);
            addNav(navList, "LOG", "Nhật ký hoạt động", VectorIcons.Type.LOG, true);
            addNav(navList, "REPORT", "Báo cáo & Thống kê", VectorIcons.Type.CHART, true);
        }

        // Footer: Đổi mật khẩu & Đăng xuất
        JPanel footer = new JPanel();
        footer.setLayout(new BoxLayout(footer, BoxLayout.Y_AXIS));
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(0x23, 0x35, 0x4D)),
                new EmptyBorder(10, 12, 14, 12)
        ));

        SidebarNavButton btnChangePass = new SidebarNavButton("Đổi mật khẩu", VectorIcons.Type.KEY);
        btnChangePass.addActionListener(e -> new ChangePasswordDialog(this).setVisible(true));

        SidebarNavButton btnLogout = new SidebarNavButton("Đăng xuất", VectorIcons.Type.LOGOUT);
        btnLogout.addActionListener(e -> {
            if (DialogUtils.confirm(this, "Bạn muốn đăng xuất khỏi hệ thống?")) {
                ServiceFactory.getInstance().authService.logout();
                new LoginFrame().setVisible(true);
                dispose();
            }
        });
        footer.add(btnChangePass);
        footer.add(Box.createVerticalStrut(2));
        footer.add(btnLogout);

        JScrollPane navScroll = new JScrollPane(navList);
        navScroll.setBorder(null);
        navScroll.setOpaque(false);
        navScroll.getViewport().setOpaque(false);

        sidebar.add(top, BorderLayout.NORTH);
        sidebar.add(navScroll, BorderLayout.CENTER);
        sidebar.add(footer, BorderLayout.SOUTH);
        return sidebar;
    }

    private JLabel makeSectionLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(AppFonts.TINY_BOLD);
        l.setForeground(AppColors.SIDEBAR_MUTED);
        l.setBorder(new EmptyBorder(8, 12, 6, 0));
        l.setAlignmentX(LEFT_ALIGNMENT);
        return l;
    }

    private void addNav(JPanel container, String key, String label, VectorIcons.Type icon, boolean visible) {
        if (!visible) {
            return;
        }
        SidebarNavButton btn = new SidebarNavButton(label, icon);
        btn.setAlignmentX(LEFT_ALIGNMENT);
        btn.addActionListener(e -> switchPanel(key));
        navButtons.put(key, btn);
        container.add(btn);
        container.add(Box.createVerticalStrut(3));
    }

    private JPanel buildHeader(User current) {
        JPanel header = new JPanel(new BorderLayout(16, 0));
        header.setPreferredSize(new Dimension(0, 62));
        header.setBackground(AppColors.HEADER_BG);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, AppColors.BORDER),
                new EmptyBorder(10, 24, 10, 24)
        ));

        // Left: Global search + Mode badge
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        left.setOpaque(false);
        globalSearchField.setPreferredSize(new Dimension(290, 36));
        globalSearchField.setFont(AppFonts.BODY);
        globalSearchField.putClientProperty("JTextField.placeholderText", "Tìm kiếm tài liệu nhanh... (Enter)");
        globalSearchField.putClientProperty("JTextField.leadingIcon", VectorIcons.of(VectorIcons.Type.SEARCH, 15, AppColors.TEXT_MUTED));
        globalSearchField.addActionListener(e -> {
            String kw = globalSearchField.getText().trim();
            switchPanel("SEARCH_SHARE");
            searchSharePanel.applyQuickSearch(kw);
        });

        PillBadge demoPill = new PillBadge("●  " + AppConfig.getModeBadgeText(),
                AppColors.DEMO_BADGE_BG, AppColors.DEMO_BADGE_TEXT);
        left.add(globalSearchField);
        left.add(demoPill);

        // Right: Bell + User profile
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 0));
        right.setOpaque(false);

        JButton btnBell = new JButton(VectorIcons.of(VectorIcons.Type.BELL, 18, AppColors.TEXT_SECONDARY));
        btnBell.setContentAreaFilled(false);
        btnBell.setBorderPainted(false);
        btnBell.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnBell.setToolTipText("Thông báo");
        btnBell.addActionListener(e -> {
            long pending = ServiceFactory.getInstance().reportService.getSummary().pendingDocuments();
            int shares = ServiceFactory.getInstance().shareService.findAll().size();
            DialogUtils.info(this, "Thông báo hệ thống:\n• Tài liệu đang chờ phê duyệt: " + pending
                    + "\n• Lượt chia sẻ đang lưu: " + shares);
        });

        String fullName = current == null ? "Khách" : current.getFullName();
        String roleText = SessionManager.getCurrentRole().getDisplayName();
        String initials = buildInitials(fullName);

        RoundedPanel avatar = new RoundedPanel(36, AppColors.WARNING, null);
        avatar.setPreferredSize(new Dimension(36, 36));
        avatar.setLayout(new GridBagLayout());
        JLabel initLbl = new JLabel(initials);
        initLbl.setFont(AppFonts.SMALL_BOLD);
        initLbl.setForeground(Color.WHITE);
        avatar.add(initLbl);

        JPanel userText = new JPanel(new GridLayout(2, 1));
        userText.setOpaque(false);
        JLabel nameLbl = new JLabel(fullName);
        nameLbl.setFont(AppFonts.SMALL_BOLD);
        nameLbl.setForeground(AppColors.TEXT_PRIMARY);
        JLabel roleLbl = new JLabel(roleText);
        roleLbl.setFont(AppFonts.TINY_BOLD);
        roleLbl.setForeground(AppColors.TEXT_MUTED);
        userText.add(nameLbl);
        userText.add(roleLbl);

        right.add(btnBell);
        right.add(avatar);
        right.add(userText);

        header.add(left, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    private String buildInitials(String fullName) {
        if (fullName == null || fullName.isBlank()) {
            return "U";
        }
        String[] parts = fullName.trim().split("\\s+");
        if (parts.length == 1) {
            return parts[0].substring(0, 1).toUpperCase();
        }
        return (parts[0].substring(0, 1) + parts[parts.length - 1].substring(0, 1)).toUpperCase();
    }

    public void switchPanel(String key) {
        if (!panels.containsKey(key)) {
            return;
        }
        cardLayout.show(contentArea, key);
        navButtons.forEach((k, btn) -> btn.setActive(k.equals(key)));
        panels.get(key).refreshData();
    }
}
