package app.ui.theme;

import java.awt.AWTEvent;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.awt.Toolkit;
import java.awt.Window;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Diem khoi tao theme duy nhat cho toan ung dung (Muc 1 - Thuan Swing Zero-Conflict).
 * Phuong an mau: Slate Enterprise & Scan Blue.
 */
public final class BoApDungGiaoDien {

    private static boolean daKhoiTao = false;

    private BoApDungGiaoDien() {
    }

    /**
     * Khoi tao Look & Feel, UIManager defaults va bo lang nghe cua so toan cuc.
     * An toan khi goi nhieu lan (idempotent).
     */
    public static synchronized void khoiTao() {
        if (daKhoiTao) {
            return;
        }
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        cauHinhUIManager();
        dangKyLangNgheCuaSo();
        daKhoiTao = true;
    }

    private static void cauHinhUIManager() {
        UIManager.put("Panel.background", BangMauTheme.CANVAS_NEN);
        UIManager.put("OptionPane.background", BangMauTheme.SURFACE_CARD);
        UIManager.put("OptionPane.messageFont", BangMauTheme.FONT_NOI_DUNG);
        UIManager.put("OptionPane.buttonFont", BangMauTheme.FONT_NOI_DUNG_DAM);
        UIManager.put("OptionPane.messageForeground", BangMauTheme.TEXT_CHINH);

        UIManager.put("ToolTip.font", BangMauTheme.FONT_PHU);
        UIManager.put("ToolTip.background", BangMauTheme.SIDEBAR_NEN);
        UIManager.put("ToolTip.foreground", BangMauTheme.SIDEBAR_CHU_ACTIVE);
        UIManager.put("ToolTip.border", BorderFactory.createEmptyBorder(5, 8, 5, 8));

        UIManager.put("Table.font", BangMauTheme.FONT_NOI_DUNG);
        UIManager.put("Table.background", BangMauTheme.SURFACE_CARD);
        UIManager.put("Table.foreground", BangMauTheme.TEXT_CHINH);
        UIManager.put("Table.selectionBackground", BangMauTheme.SELECTION_NEN);
        UIManager.put("Table.selectionForeground", BangMauTheme.SELECTION_CHU);
        UIManager.put("Table.gridColor", BangMauTheme.BORDER_NHAT);
        UIManager.put("Table.showVerticalLines", Boolean.FALSE);
        UIManager.put("Table.rowHeight", 32);

        UIManager.put("TableHeader.font", BangMauTheme.FONT_NOI_DUNG_DAM);
        UIManager.put("TableHeader.background", BangMauTheme.TABLE_HEADER_NEN);
        UIManager.put("TableHeader.foreground", BangMauTheme.TABLE_HEADER_CHU);

        UIManager.put("TextField.font", BangMauTheme.FONT_NOI_DUNG);
        UIManager.put("TextField.background", BangMauTheme.SURFACE_CARD);
        UIManager.put("TextField.foreground", BangMauTheme.TEXT_CHINH);
        UIManager.put("TextField.caretForeground", BangMauTheme.PRIMARY);
        UIManager.put("PasswordField.font", BangMauTheme.FONT_NOI_DUNG);

        UIManager.put("ComboBox.font", BangMauTheme.FONT_NOI_DUNG);
        UIManager.put("ComboBox.background", BangMauTheme.SURFACE_CARD);
        UIManager.put("Button.font", BangMauTheme.FONT_NOI_DUNG);
        UIManager.put("Label.font", BangMauTheme.FONT_NOI_DUNG);
        UIManager.put("TabbedPane.font", BangMauTheme.FONT_NOI_DUNG_DAM);
    }

    private static void dangKyLangNgheCuaSo() {
        Toolkit.getDefaultToolkit().addAWTEventListener(event -> {
            if (event instanceof WindowEvent we && we.getID() == WindowEvent.WINDOW_OPENED) {
                Window window = we.getWindow();
                if (window != null) {
                    SwingUtilities.invokeLater(() -> TrangTriCayGiaoDien.apDung(window));
                }
            }
        }, AWTEvent.WINDOW_EVENT_MASK);
    }

    /**
     * Tinh chinh man hinh DangNhapForm (thuoc TV1, ngoai khoi initComponents).
     */
    public static void trangTriDangNhap(JFrame form, JPanel panelGoc, JPanel panelTieuDe,
            JPanel panelNhap, JPanel panelDuoi, JLabel lblTieuDe, JLabel lblPhuDe,
            JButton btnDangNhap) {
        form.getContentPane().setBackground(BangMauTheme.CANVAS_NEN);

        panelGoc.putClientProperty(BangMauTheme.KEY_GIU_NGUYEN_NEN, Boolean.TRUE);
        panelGoc.setBackground(BangMauTheme.SURFACE_CARD);
        panelGoc.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BangMauTheme.BORDER_NHAT, 1),
                BorderFactory.createEmptyBorder(0, 0, 20, 0)
        ));

        panelTieuDe.putClientProperty(BangMauTheme.KEY_GIU_NGUYEN_NEN, Boolean.TRUE);
        panelTieuDe.setBackground(BangMauTheme.SIDEBAR_NEN);
        panelTieuDe.setBorder(BorderFactory.createEmptyBorder(18, 28, 18, 28));

        lblTieuDe.putClientProperty(BangMauTheme.KEY_GIU_NGUYEN_NEN, Boolean.TRUE);
        lblTieuDe.setFont(BangMauTheme.FONT_TIEU_DE_LON);
        lblTieuDe.setForeground(BangMauTheme.SIDEBAR_CHU_ACTIVE);

        lblPhuDe.putClientProperty(BangMauTheme.KEY_GIU_NGUYEN_NEN, Boolean.TRUE);
        lblPhuDe.setFont(BangMauTheme.FONT_PHU);
        lblPhuDe.setForeground(BangMauTheme.SIDEBAR_CHU);

        panelNhap.putClientProperty(BangMauTheme.KEY_GIU_NGUYEN_NEN, Boolean.TRUE);
        panelNhap.setBackground(BangMauTheme.SURFACE_CARD);
        panelNhap.setBorder(BorderFactory.createEmptyBorder(16, 26, 6, 26));

        panelDuoi.putClientProperty(BangMauTheme.KEY_GIU_NGUYEN_NEN, Boolean.TRUE);
        panelDuoi.setBackground(BangMauTheme.SURFACE_CARD);
        panelDuoi.setBorder(BorderFactory.createEmptyBorder(2, 26, 0, 26));

        btnDangNhap.putClientProperty(BangMauTheme.KEY_LOAI_NUT, BangMauTheme.LOAI_PRIMARY);
        btnDangNhap.setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));

        TrangTriCayGiaoDien.apDung(form);
    }

    /**
     * Tinh chinh man hinh TrangChuForm (thuoc TV1, ngoai khoi initComponents).
     */
    public static void trangTriTrangChu(JFrame form, JPanel panelSidebar, JLabel lblThuongHieu,
            JPanel panelMenu, JPanel panelChanSidebar, JPanel panelHeader, JPanel panelTimNhanh,
            JLabel lblNguoiDung, JButton btnTimNhanh, JButton btnDoiMatKhau, JButton btnDangXuat,
            Map<String, JButton> cacNutMenu) {
        form.getContentPane().setBackground(BangMauTheme.CANVAS_NEN);

        panelSidebar.putClientProperty(BangMauTheme.KEY_GIU_NGUYEN_NEN, Boolean.TRUE);
        panelSidebar.setBackground(BangMauTheme.SIDEBAR_NEN);
        panelSidebar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, BangMauTheme.SIDEBAR_VIEN),
                BorderFactory.createEmptyBorder(16, 12, 16, 12)
        ));

        lblThuongHieu.putClientProperty(BangMauTheme.KEY_GIU_NGUYEN_NEN, Boolean.TRUE);
        lblThuongHieu.setFont(BangMauTheme.FONT_TIEU_DE);
        lblThuongHieu.setForeground(BangMauTheme.SIDEBAR_CHU_ACTIVE);
        lblThuongHieu.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BangMauTheme.SIDEBAR_HOVER),
                BorderFactory.createEmptyBorder(0, 4, 12, 4)
        ));

        panelMenu.putClientProperty(BangMauTheme.KEY_GIU_NGUYEN_NEN, Boolean.TRUE);
        panelMenu.setBackground(BangMauTheme.SIDEBAR_NEN);
        panelMenu.setBorder(BorderFactory.createEmptyBorder(6, 0, 6, 0));
        panelMenu.setLayout(new BoCucMenuDocLayout(40, 6));
        panelMenu.revalidate();
        panelMenu.repaint();

        form.getRootPane().setFocusable(true);
        form.addWindowListener(new WindowAdapter() {
            @Override
            public void windowOpened(WindowEvent e) {
                SwingUtilities.invokeLater(() -> form.getRootPane().requestFocusInWindow());
            }
        });

        panelChanSidebar.putClientProperty(BangMauTheme.KEY_GIU_NGUYEN_NEN, Boolean.TRUE);
        panelChanSidebar.setBackground(BangMauTheme.SIDEBAR_NEN);
        panelChanSidebar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, BangMauTheme.SIDEBAR_HOVER),
                BorderFactory.createEmptyBorder(12, 0, 0, 0)
        ));

        for (JButton nut : cacNutMenu.values()) {
            nut.putClientProperty(BangMauTheme.KEY_LOAI_NUT, BangMauTheme.LOAI_SIDEBAR);
        }
        btnDoiMatKhau.putClientProperty(BangMauTheme.KEY_LOAI_NUT, BangMauTheme.LOAI_SIDEBAR_FOOTER);
        btnDangXuat.putClientProperty(BangMauTheme.KEY_LOAI_NUT, BangMauTheme.LOAI_SIDEBAR_DANGER);

        panelHeader.putClientProperty(BangMauTheme.KEY_GIU_NGUYEN_NEN, Boolean.TRUE);
        panelHeader.setBackground(BangMauTheme.SURFACE_CARD);
        panelHeader.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BangMauTheme.BORDER_NHAT),
                BorderFactory.createEmptyBorder(10, 16, 10, 16)
        ));

        panelTimNhanh.putClientProperty(BangMauTheme.KEY_GIU_NGUYEN_NEN, Boolean.TRUE);
        panelTimNhanh.setBackground(BangMauTheme.SURFACE_CARD);

        btnTimNhanh.putClientProperty(BangMauTheme.KEY_LOAI_NUT, BangMauTheme.LOAI_PRIMARY);

        lblNguoiDung.putClientProperty(BangMauTheme.KEY_GIU_NGUYEN_NEN, Boolean.TRUE);
        lblNguoiDung.setOpaque(true);
        lblNguoiDung.setBackground(BangMauTheme.ZEBRA_ROW);
        lblNguoiDung.setForeground(BangMauTheme.SIDEBAR_NEN);
        lblNguoiDung.setFont(BangMauTheme.FONT_BADGE);
        lblNguoiDung.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BangMauTheme.BORDER_NHAT, 1),
                BorderFactory.createEmptyBorder(5, 12, 5, 12)
        ));

        TrangTriCayGiaoDien.apDung(form);
    }

    /**
     * Cap nhat trang thai nut menu Sidebar dang duoc chon.
     */
    public static void capNhatMenuDangChon(Map<String, JButton> cacNutMenu, String maDangChon) {
        if (cacNutMenu == null) {
            return;
        }
        cacNutMenu.forEach((ma, nut) -> {
            nut.putClientProperty(BangMauTheme.KEY_SIDEBAR_ACTIVE, ma.equals(maDangChon));
            nut.repaint();
        });
    }

    /**
     * Xep lai bo cuc doc cua panelMenu sau khi thay doi phan quyen (an/hien nut dong).
     */
    public static void capNhatBoCucMenu(JPanel panelMenu) {
        if (panelMenu == null) {
            return;
        }
        panelMenu.revalidate();
        panelMenu.repaint();
    }

    /**
     * Layout doc bo qua cac nut dang bi an (setVisible(false)) va giu chieu cao
     * nut co dinh, giup Sidebar khong bao gio bi khoang trong hoac keo gian nut.
     */
    private static final class BoCucMenuDocLayout implements LayoutManager {

        private final int chieuCaoNut;
        private final int khoangCach;

        BoCucMenuDocLayout(int chieuCaoNut, int khoangCach) {
            this.chieuCaoNut = chieuCaoNut;
            this.khoangCach = khoangCach;
        }

        @Override
        public void addLayoutComponent(String name, Component comp) {
        }

        @Override
        public void removeLayoutComponent(Component comp) {
        }

        @Override
        public Dimension preferredLayoutSize(Container parent) {
            return tinhKichThuoc(parent, false);
        }

        @Override
        public Dimension minimumLayoutSize(Container parent) {
            return tinhKichThuoc(parent, true);
        }

        private Dimension tinhKichThuoc(Container parent, boolean toiThieu) {
            Insets insets = parent.getInsets();
            int demHien = 0;
            int maxW = 0;
            for (Component c : parent.getComponents()) {
                if (!c.isVisible()) {
                    continue;
                }
                demHien++;
                Dimension d = toiThieu ? c.getMinimumSize() : c.getPreferredSize();
                if (d != null) {
                    maxW = Math.max(maxW, d.width);
                }
            }
            int tongH = demHien == 0 ? 0 : demHien * chieuCaoNut + (demHien - 1) * khoangCach;
            return new Dimension(maxW + insets.left + insets.right, tongH + insets.top + insets.bottom);
        }

        @Override
        public void layoutContainer(Container parent) {
            Insets insets = parent.getInsets();
            int w = Math.max(0, parent.getWidth() - insets.left - insets.right);
            int y = insets.top;
            for (Component c : parent.getComponents()) {
                if (!c.isVisible()) {
                    continue;
                }
                c.setBounds(insets.left, y, w, chieuCaoNut);
                y += chieuCaoNut + khoangCach;
            }
        }
    }
}
