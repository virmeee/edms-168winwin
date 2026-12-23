package com.edms;

import com.edms.view.LoginFrame;
import com.edms.view.theme.AppFonts;
import com.formdev.flatlaf.FlatLightLaf;
import java.awt.Font;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Điểm khởi chạy chính của Hệ thống Quản lý Tài liệu Điện tử (EDMS) - Nhóm 168winwin.
 */
public class Main {

    public static void main(String[] args) {
        FlatLightLaf.setup();
        UIManager.put("Component.arc", 10);
        UIManager.put("Button.arc", 10);
        UIManager.put("TextComponent.arc", 8);
        UIManager.put("defaultFont", new Font(AppFonts.FAMILY, Font.PLAIN, 13));

        SwingUtilities.invokeLater(() -> {
            LoginFrame loginFrame = new LoginFrame();
            loginFrame.setVisible(true);
        });
    }
}
