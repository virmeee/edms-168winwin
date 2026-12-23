package com.edms.view;

import com.edms.config.AppConfig;
import com.edms.model.RoleType;
import com.edms.service.ServiceFactory;
import com.edms.utils.DialogUtils;
import com.edms.view.components.ActionButton;
import com.edms.view.components.PillBadge;
import com.edms.view.components.RoundedPanel;
import com.edms.view.components.VectorIcons;
import com.edms.view.theme.AppColors;
import com.edms.view.theme.AppFonts;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/**
 * Màn hình Đăng nhập hiện đại kèm 4 nút "Vào nhanh Demo" (Admin / Quản lý / Nhân viên / Người xem).
 */
public class LoginFrame extends JFrame {

    private final JTextField usernameField = new JTextField(20);
    private final JPasswordField passwordField = new JPasswordField(20);

    public LoginFrame() {
        setTitle("Đăng nhập — EDMS 168winwin");
        setSize(920, 560);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(AppColors.CONTENT_BG);

        // Cột trái: Thương hiệu 168winwin (xanh navy đậm)
        JPanel brandPanel = new JPanel(new BorderLayout());
        brandPanel.setPreferredSize(new Dimension(380, 0));
        brandPanel.setBackground(AppColors.SIDEBAR_BG);
        brandPanel.setBorder(new EmptyBorder(44, 38, 36, 38));

        JPanel brandTop = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        brandTop.setOpaque(false);
        JLabel logo = new JLabel("168winwin");
        logo.setFont(new Font(AppFonts.FAMILY, Font.BOLD, 24));
        logo.setForeground(Color.WHITE);
        PillBadge edmsBadge = new PillBadge("EDMS", AppColors.PRIMARY, Color.WHITE);
        brandTop.add(logo);
        brandTop.add(edmsBadge);

        JPanel brandCenter = new JPanel();
        brandCenter.setLayout(new BoxLayout(brandCenter, BoxLayout.Y_AXIS));
        brandCenter.setOpaque(false);
        brandCenter.setBorder(new EmptyBorder(40, 0, 0, 0));

        JLabel headline = new JLabel("<html>Hệ thống Quản lý<br/>Tài liệu Điện tử</html>");
        headline.setFont(new Font(AppFonts.FAMILY, Font.BOLD, 26));
        headline.setForeground(Color.WHITE);

        JLabel desc = new JLabel("<html>Lưu trữ tập trung, phân loại danh mục,<br/>kiểm soát phiên bản và quy trình phê duyệt<br/>dành cho nhóm 168winwin.</html>");
        desc.setFont(AppFonts.SUBTITLE);
        desc.setForeground(AppColors.SIDEBAR_TEXT);

        brandCenter.add(headline);
        brandCenter.add(Box.createVerticalStrut(14));
        brandCenter.add(desc);
        brandCenter.add(Box.createVerticalStrut(26));
        brandCenter.add(makeBullet("Phân quyền 4 vai trò rõ ràng ở tầng nghiệp vụ"));
        brandCenter.add(Box.createVerticalStrut(8));
        brandCenter.add(makeBullet("Chạy ngay với dữ liệu Mock — không cần bật DB"));
        brandCenter.add(Box.createVerticalStrut(8));
        brandCenter.add(makeBullet("Sẵn sàng chuyển từng module sang MySQL (XAMPP)"));

        JLabel modeLbl = new JLabel("●  " + AppConfig.getModeBadgeText());
        modeLbl.setFont(AppFonts.SMALL_BOLD);
        modeLbl.setForeground(new Color(0xFB, 0xBF, 0x24));

        brandPanel.add(brandTop, BorderLayout.NORTH);
        brandPanel.add(brandCenter, BorderLayout.CENTER);
        brandPanel.add(modeLbl, BorderLayout.SOUTH);

        // Cột phải: Form đăng nhập + 4 nút Demo
        JPanel rightWrap = new JPanel(new GridBagLayout());
        rightWrap.setBackground(AppColors.SURFACE);

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setOpaque(false);
        form.setPreferredSize(new Dimension(380, 440));

        JLabel title = new JLabel("Đăng nhập hệ thống");
        title.setFont(AppFonts.PAGE_TITLE);
        title.setForeground(AppColors.TEXT_PRIMARY);
        title.setAlignmentX(LEFT_ALIGNMENT);

        JLabel sub = new JLabel("Nhập tài khoản của bạn hoặc chọn nhanh tài khoản demo bên dưới");
        sub.setFont(AppFonts.SMALL);
        sub.setForeground(AppColors.TEXT_SECONDARY);
        sub.setAlignmentX(LEFT_ALIGNMENT);

        JLabel userLbl = new JLabel("Tên đăng nhập");
        userLbl.setFont(AppFonts.BODY_BOLD);
        userLbl.setForeground(AppColors.TEXT_SECONDARY);
        userLbl.setAlignmentX(LEFT_ALIGNMENT);

        usernameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        usernameField.setAlignmentX(LEFT_ALIGNMENT);
        usernameField.putClientProperty("JTextField.placeholderText", "admin / manager / employee / viewer");

        JLabel passLbl = new JLabel("Mật khẩu");
        passLbl.setFont(AppFonts.BODY_BOLD);
        passLbl.setForeground(AppColors.TEXT_SECONDARY);
        passLbl.setAlignmentX(LEFT_ALIGNMENT);

        passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        passwordField.setAlignmentX(LEFT_ALIGNMENT);
        passwordField.putClientProperty("JTextField.placeholderText", "Mật khẩu mẫu: 123456");
        passwordField.addActionListener(e -> doLogin());

        JButton btnLogin = ActionButton.primary("Đăng nhập", VectorIcons.Type.LOCK);
        btnLogin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btnLogin.setAlignmentX(LEFT_ALIGNMENT);
        btnLogin.addActionListener(e -> doLogin());

        // 4 nút vào nhanh Demo
        RoundedPanel demoBox = new RoundedPanel(10, AppColors.SURFACE_ALT, AppColors.BORDER);
        demoBox.setLayout(new BorderLayout(0, 8));
        demoBox.setBorder(new EmptyBorder(12, 12, 12, 12));
        demoBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 130));
        demoBox.setAlignmentX(LEFT_ALIGNMENT);

        JLabel demoTitle = new JLabel("VÀO NHANH DEMO (mật khẩu: 123456)");
        demoTitle.setFont(AppFonts.TINY_BOLD);
        demoTitle.setForeground(AppColors.TEXT_MUTED);

        JPanel demoGrid = new JPanel(new GridLayout(2, 2, 8, 8));
        demoGrid.setOpaque(false);
        demoGrid.add(makeQuickDemoBtn("Quản trị viên", RoleType.ADMIN));
        demoGrid.add(makeQuickDemoBtn("Quản lý", RoleType.MANAGER));
        demoGrid.add(makeQuickDemoBtn("Nhân viên", RoleType.EMPLOYEE));
        demoGrid.add(makeQuickDemoBtn("Người xem", RoleType.VIEWER));

        demoBox.add(demoTitle, BorderLayout.NORTH);
        demoBox.add(demoGrid, BorderLayout.CENTER);

        form.add(title);
        form.add(Box.createVerticalStrut(4));
        form.add(sub);
        form.add(Box.createVerticalStrut(24));
        form.add(userLbl);
        form.add(Box.createVerticalStrut(6));
        form.add(usernameField);
        form.add(Box.createVerticalStrut(14));
        form.add(passLbl);
        form.add(Box.createVerticalStrut(6));
        form.add(passwordField);
        form.add(Box.createVerticalStrut(18));
        form.add(btnLogin);
        form.add(Box.createVerticalStrut(22));
        form.add(demoBox);

        rightWrap.add(form);

        root.add(brandPanel, BorderLayout.WEST);
        root.add(rightWrap, BorderLayout.CENTER);
        setContentPane(root);
    }

    private JLabel makeBullet(String text) {
        JLabel l = new JLabel("✓  " + text);
        l.setFont(AppFonts.SMALL);
        l.setForeground(new Color(0xE2, 0xE8, 0xF0));
        return l;
    }

    private JButton makeQuickDemoBtn(String label, RoleType roleType) {
        JButton btn = ActionButton.secondary(label, VectorIcons.Type.USERS);
        btn.setFont(AppFonts.SMALL_BOLD);
        btn.addActionListener(e -> {
            try {
                ServiceFactory.getInstance().authService.quickLogin(roleType);
                openMainFrame();
            } catch (Exception ex) {
                DialogUtils.error(this, ex.getMessage());
            }
        });
        return btn;
    }

    private void doLogin() {
        try {
            ServiceFactory.getInstance().authService.login(
                    usernameField.getText().trim(),
                    new String(passwordField.getPassword())
            );
            openMainFrame();
        } catch (Exception ex) {
            DialogUtils.error(this, ex.getMessage());
        }
    }

    private void openMainFrame() {
        MainFrame main = new MainFrame();
        main.setVisible(true);
        dispose();
    }
}
