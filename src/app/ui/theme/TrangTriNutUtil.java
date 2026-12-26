package app.ui.theme;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Locale;
import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.ButtonModel;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.SwingConstants;
import javax.swing.plaf.basic.BasicButtonUI;

/**
 * Trang tri nut JButton bang UI phang tu ve (khong bi Windows LAF de mau nen).
 * Ho tro 6 phan cap: PRIMARY, SECONDARY, DANGER, SIDEBAR, SIDEBAR_FOOTER, SIDEBAR_DANGER.
 */
public final class TrangTriNutUtil {

    private static final int BO_GOC = 8;

    private TrangTriNutUtil() {
    }

    public static void apDung(JButton btn) {
        if (btn == null) {
            return;
        }
        Object daGan = btn.getClientProperty(BangMauTheme.KEY_LOAI_NUT);
        String loai = daGan instanceof String s && !s.isBlank() ? s : tuDongPhanLoai(btn);
        apDung(btn, loai);
    }

    public static void apDung(JButton btn, String loaiNut) {
        if (btn == null) {
            return;
        }
        String loai = (loaiNut == null || loaiNut.isBlank()) ? BangMauTheme.LOAI_SECONDARY : loaiNut;
        btn.putClientProperty(BangMauTheme.KEY_LOAI_NUT, loai);
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setRolloverEnabled(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        boolean laSidebar = BangMauTheme.LOAI_SIDEBAR.equals(loai);
        if (laSidebar) {
            btn.setFont(BangMauTheme.FONT_NOI_DUNG_DAM);
            btn.setHorizontalAlignment(SwingConstants.LEFT);
            btn.setBorder(BorderFactory.createEmptyBorder(9, 14, 9, 14));
        } else if (BangMauTheme.LOAI_SIDEBAR_FOOTER.equals(loai)
                || BangMauTheme.LOAI_SIDEBAR_DANGER.equals(loai)) {
            btn.setFont(BangMauTheme.FONT_NOI_DUNG_DAM);
            btn.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        } else if (BangMauTheme.LOAI_PRIMARY.equals(loai) || BangMauTheme.LOAI_DANGER.equals(loai)) {
            btn.setFont(BangMauTheme.FONT_NOI_DUNG_DAM);
            if (!(btn.getBorder() instanceof javax.swing.border.EmptyBorder)) {
                btn.setBorder(BorderFactory.createEmptyBorder(7, 15, 7, 15));
            }
        } else {
            btn.setFont(BangMauTheme.FONT_NOI_DUNG);
            btn.setBorder(BorderFactory.createEmptyBorder(7, 14, 7, 14));
        }

        if (!(btn.getUI() instanceof BoVeNutPhangUI)) {
            btn.setUI(new BoVeNutPhangUI());
            btn.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    btn.repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    btn.repaint();
                }
            });
        }
        btn.repaint();
    }

    private static String tuDongPhanLoai(JButton btn) {
        String raw = btn.getText();
        if (raw == null || raw.isBlank()) {
            return BangMauTheme.LOAI_SECONDARY;
        }
        String text = raw.trim().toLowerCase(Locale.ROOT);

        // Danger (loai tru "mo khoa" va "huy")
        if (!text.contains("mở khóa") && (text.contains("xóa")
                || text.contains("khóa")
                || text.contains("ngừng")
                || text.contains("từ chối")
                || text.contains("thu hồi")
                || text.contains("đăng xuất"))) {
            return BangMauTheme.LOAI_DANGER;
        }

        // Primary
        if (text.equals("tìm")
                || text.contains("đăng nhập")
                || text.contains("lưu")
                || text.contains("thêm")
                || text.contains("tải lên")
                || text.contains("phê duyệt")
                || text.equals("duyệt")
                || text.startsWith("duyệt ")
                || text.contains("xác nhận")
                || text.contains("xuất csv")
                || text.contains("tạo mới")
                || text.contains("cấp quyền")
                || text.contains("tìm kiếm")) {
            return BangMauTheme.LOAI_PRIMARY;
        }

        return BangMauTheme.LOAI_SECONDARY;
    }

    /**
     * ButtonUI phang bo goc tuy chinh, tu ve nen, vien, focus ring va chu.
     */
    public static final class BoVeNutPhangUI extends BasicButtonUI {

        @Override
        public void paint(Graphics g, JComponent c) {
            if (!(c instanceof AbstractButton btn)) {
                super.paint(g, c);
                return;
            }
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_HRGB);

                int w = c.getWidth();
                int h = c.getHeight();
                if (w <= 0 || h <= 0) {
                    return;
                }

                String loai = String.valueOf(btn.getClientProperty(BangMauTheme.KEY_LOAI_NUT));
                boolean laSidebarActive = Boolean.TRUE.equals(btn.getClientProperty(BangMauTheme.KEY_SIDEBAR_ACTIVE));
                ButtonModel model = btn.getModel();
                boolean hover = model.isRollover() && btn.isEnabled();
                boolean pressed = model.isPressed() && btn.isEnabled();

                Color nen;
                Color chu;
                Color vien = null;

                if (BangMauTheme.LOAI_SIDEBAR.equals(loai)) {
                    if (laSidebarActive) {
                        nen = BangMauTheme.SIDEBAR_ACTIVE;
                        chu = BangMauTheme.SIDEBAR_CHU_ACTIVE;
                    } else if (pressed) {
                        nen = BangMauTheme.SIDEBAR_ACTIVE.darker();
                        chu = BangMauTheme.SIDEBAR_CHU_ACTIVE;
                    } else if (hover) {
                        nen = BangMauTheme.SIDEBAR_HOVER;
                        chu = BangMauTheme.SIDEBAR_CHU_ACTIVE;
                    } else {
                        nen = BangMauTheme.SIDEBAR_NEN;
                        chu = btn.isEnabled() ? BangMauTheme.SIDEBAR_CHU : BangMauTheme.TEXT_MO;
                    }
                } else if (BangMauTheme.LOAI_SIDEBAR_FOOTER.equals(loai)) {
                    nen = pressed ? BangMauTheme.SIDEBAR_HOVER.darker()
                            : hover ? BangMauTheme.SIDEBAR_FOOTER_HOVER : BangMauTheme.SIDEBAR_FOOTER_NEN;
                    chu = BangMauTheme.SIDEBAR_FOOTER_CHU;
                } else if (BangMauTheme.LOAI_SIDEBAR_DANGER.equals(loai)) {
                    nen = pressed ? BangMauTheme.DANGER_PRESSED
                            : hover ? BangMauTheme.SIDEBAR_DANGER_HOVER : BangMauTheme.SIDEBAR_DANGER_NEN;
                    chu = BangMauTheme.ON_DANGER;
                } else if (BangMauTheme.LOAI_PRIMARY.equals(loai)) {
                    if (!btn.isEnabled()) {
                        nen = BangMauTheme.BORDER_INPUT;
                        chu = BangMauTheme.TEXT_PHU;
                    } else {
                        nen = pressed ? BangMauTheme.PRIMARY_PRESSED
                                : hover ? BangMauTheme.PRIMARY_HOVER : BangMauTheme.PRIMARY;
                        chu = BangMauTheme.ON_PRIMARY;
                    }
                } else if (BangMauTheme.LOAI_DANGER.equals(loai)) {
                    if (!btn.isEnabled()) {
                        nen = BangMauTheme.BORDER_INPUT;
                        chu = BangMauTheme.TEXT_PHU;
                    } else {
                        nen = pressed ? BangMauTheme.DANGER_PRESSED
                                : hover ? BangMauTheme.DANGER_HOVER : BangMauTheme.DANGER;
                        chu = BangMauTheme.ON_DANGER;
                    }
                } else {
                    if (!btn.isEnabled()) {
                        nen = BangMauTheme.ZEBRA_ROW;
                        chu = BangMauTheme.TEXT_MO;
                        vien = BangMauTheme.BORDER_NHAT;
                    } else {
                        nen = pressed ? BangMauTheme.SECONDARY_PRESSED
                                : hover ? BangMauTheme.SECONDARY_HOVER : BangMauTheme.SECONDARY_NEN;
                        chu = BangMauTheme.TEXT_CHINH;
                        vien = BangMauTheme.SECONDARY_VIEN;
                    }
                }

                // Ve nen bo goc
                g2.setColor(nen);
                g2.fillRoundRect(1, 1, w - 2, h - 2, BO_GOC, BO_GOC);

                // Vach nhan ben trai cho nut Sidebar dang chon
                if (BangMauTheme.LOAI_SIDEBAR.equals(loai) && laSidebarActive) {
                    g2.setColor(BangMauTheme.SIDEBAR_ACTIVE_VIEN);
                    g2.fillRoundRect(2, 6, 3, Math.max(4, h - 12), 3, 3);
                }

                // Ve vien mong cho nut Secondary
                if (vien != null) {
                    g2.setColor(vien);
                    g2.setStroke(new BasicStroke(1f));
                    g2.drawRoundRect(1, 1, w - 3, h - 3, BO_GOC, BO_GOC);
                }

                // Ve focus ring ro rang khi dieu huong bang ban phim
                if (btn.isFocusOwner() && btn.isEnabled()) {
                    g2.setColor(BangMauTheme.FOCUS_RING);
                    g2.setStroke(new BasicStroke(2f));
                    g2.drawRoundRect(1, 1, w - 3, h - 3, BO_GOC, BO_GOC);
                }

                // Ve chu (tu ve de tranh BasicButtonUI lam mo chu khi active sidebar button bi disable)
                String text = btn.getText();
                if (text != null && !text.isEmpty()) {
                    g2.setFont(btn.getFont());
                    g2.setColor(chu);
                    FontMetrics fm = g2.getFontMetrics();
                    Insets insets = btn.getInsets();
                    Rectangle viewRect = new Rectangle(
                            insets.left, insets.top,
                            Math.max(0, w - insets.left - insets.right),
                            Math.max(0, h - insets.top - insets.bottom)
                    );
                    int textWidth = fm.stringWidth(text);
                    int textX;
                    int hAlign = btn.getHorizontalAlignment();
                    if (hAlign == SwingConstants.LEFT || hAlign == SwingConstants.LEADING) {
                        textX = viewRect.x + (BangMauTheme.LOAI_SIDEBAR.equals(loai) && laSidebarActive ? 4 : 0);
                    } else if (hAlign == SwingConstants.RIGHT || hAlign == SwingConstants.TRAILING) {
                        textX = viewRect.x + viewRect.width - textWidth;
                    } else {
                        textX = viewRect.x + (viewRect.width - textWidth) / 2;
                    }
                    int textY = viewRect.y + (viewRect.height - fm.getHeight()) / 2 + fm.getAscent();
                    if (pressed) {
                        textY += 1;
                    }
                    g2.drawString(text, textX, textY);
                }
            } finally {
                g2.dispose();
            }
        }
    }
}
