package app.ui.theme;

import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Window;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.border.Border;
import javax.swing.border.TitledBorder;

/**
 * Duyet de quy cay Component Swing de ap dung theme Muc 1 luc runtime
 * ma khong can sua cac file .java/.form cua thanh vien khac.
 */
public final class TrangTriCayGiaoDien {

    private TrangTriCayGiaoDien() {
    }

    public static void apDung(Component root) {
        if (root == null) {
            return;
        }
        duyetVaTrangTri(root, false);
        if (root instanceof Window window) {
            window.revalidate();
            window.repaint();
            if (window instanceof JDialog dialog) {
                dieuChinhKichThuocDialogAnToan(dialog);
            }
        }
    }

    private static void duyetVaTrangTri(Component c, boolean chaGiuNen) {
        boolean giuNen = chaGiuNen;
        if (c instanceof JComponent jc) {
            if (Boolean.TRUE.equals(jc.getClientProperty(BangMauTheme.KEY_GIU_NGUYEN_NEN))) {
                giuNen = true;
            }
            if (!Boolean.TRUE.equals(jc.getClientProperty(BangMauTheme.KEY_DA_TRANG_TRI))) {
                trangTriMotComponent(jc, chaGiuNen);
                jc.putClientProperty(BangMauTheme.KEY_DA_TRANG_TRI, Boolean.TRUE);
            }
        }

        if (c instanceof Container container) {
            for (Component con : container.getComponents()) {
                duyetVaTrangTri(con, giuNen);
            }
        }
    }

    private static void trangTriMotComponent(JComponent jc, boolean chaGiuNen) {
        if (jc instanceof JButton btn) {
            TrangTriNutUtil.apDung(btn);
            return;
        }
        if (jc instanceof JTable table) {
            TrangTriBangUtil.apDung(table);
            return;
        }
        if (jc instanceof JPanel panel) {
            if (!Boolean.TRUE.equals(panel.getClientProperty(BangMauTheme.KEY_GIU_NGUYEN_NEN)) && !chaGiuNen) {
                panel.setBackground(BangMauTheme.CANVAS_NEN);
            }
            if (panel.getBorder() instanceof TitledBorder tb) {
                String tieuDe = tb.getTitle() == null ? "" : tb.getTitle();
                Border vienNgoai = BorderFactory.createTitledBorder(
                        BorderFactory.createLineBorder(BangMauTheme.BORDER_INPUT, 1),
                        tieuDe,
                        TitledBorder.LEADING,
                        TitledBorder.TOP,
                        BangMauTheme.FONT_NOI_DUNG_DAM,
                        BangMauTheme.TEXT_PHU
                );
                panel.setBorder(BorderFactory.createCompoundBorder(
                        vienNgoai,
                        BorderFactory.createEmptyBorder(4, 6, 4, 6)
                ));
            }
            return;
        }
        if (jc instanceof JLabel lbl) {
            if (lbl.getBorder() instanceof TitledBorder tb) {
                trangTriTheKpi(lbl, tb);
                return;
            }
            if (Boolean.TRUE.equals(lbl.getClientProperty(BangMauTheme.KEY_GIU_NGUYEN_NEN)) || chaGiuNen) {
                return;
            }
            Color fg = lbl.getForeground();
            if (fg != null && fg.getRed() >= 180 && fg.getGreen() <= 40) {
                lbl.setForeground(BangMauTheme.DANGER);
                lbl.setFont(BangMauTheme.FONT_PHU);
                return;
            }
            Font cu = lbl.getFont();
            if (cu != null && cu.getSize() >= 16) {
                lbl.setFont(new Font(BangMauTheme.TEN_FONT, Font.BOLD, cu.getSize()));
                lbl.setForeground(BangMauTheme.TEXT_CHINH);
            } else {
                lbl.setFont(BangMauTheme.FONT_NOI_DUNG);
                lbl.setForeground(BangMauTheme.TEXT_CHINH);
            }
            return;
        }
        if (jc instanceof JTextField tf) {
            trangTriONhap(tf);
            return;
        }
        if (jc instanceof JTextArea ta) {
            ta.setFont(BangMauTheme.FONT_NOI_DUNG);
            ta.setForeground(BangMauTheme.TEXT_CHINH);
            ta.setBackground(ta.isEditable() ? BangMauTheme.SURFACE_CARD : BangMauTheme.ZEBRA_ROW);
            ta.setCaretColor(BangMauTheme.PRIMARY);
            ta.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
            return;
        }
        if (jc instanceof JComboBox<?> cb) {
            cb.setFont(BangMauTheme.FONT_NOI_DUNG);
            cb.setBackground(BangMauTheme.SURFACE_CARD);
            cb.setForeground(BangMauTheme.TEXT_CHINH);
            return;
        }
        if (jc instanceof JCheckBox ck) {
            ck.setFont(BangMauTheme.FONT_NOI_DUNG);
            ck.setForeground(BangMauTheme.TEXT_CHINH);
            ck.setOpaque(false);
            return;
        }
        if (jc instanceof JRadioButton rb) {
            rb.setFont(BangMauTheme.FONT_NOI_DUNG);
            rb.setForeground(BangMauTheme.TEXT_CHINH);
            rb.setOpaque(false);
            return;
        }
        if (jc instanceof JTabbedPane tp) {
            tp.setFont(BangMauTheme.FONT_NOI_DUNG_DAM);
            tp.setBackground(BangMauTheme.CANVAS_NEN);
            tp.setForeground(BangMauTheme.TEXT_CHINH);
            return;
        }
        if (jc instanceof JSplitPane split) {
            split.setBorder(null);
            split.setBackground(BangMauTheme.CANVAS_NEN);
            split.setDividerSize(6);
            return;
        }
        if (jc instanceof JScrollPane sp && !chaGiuNen) {
            if (sp.getViewport() != null) {
                sp.getViewport().setBackground(BangMauTheme.SURFACE_CARD);
            }
            sp.setBorder(BorderFactory.createLineBorder(BangMauTheme.BORDER_NHAT, 1));
        }
    }

    private static void trangTriTheKpi(JLabel lbl, TitledBorder tb) {
        String tieuDe = tb.getTitle() == null ? "" : tb.getTitle().trim();
        String lower = tieuDe.toLowerCase(Locale.ROOT);

        Color mauSo = BangMauTheme.TEXT_CHINH;
        if (lower.contains("chờ") || lower.contains("duyệt") && lower.contains("chờ")) {
            mauSo = BangMauTheme.STATUS_CHO_CHU;
        } else if (lower.contains("đã phê duyệt") || lower.contains("đã duyệt")) {
            mauSo = BangMauTheme.STATUS_DUYET_CHU;
        } else if (lower.contains("từ chối")) {
            mauSo = BangMauTheme.STATUS_TU_CHOI_CHU;
        } else if (lower.contains("tổng tài liệu")) {
            mauSo = BangMauTheme.PRIMARY;
        }

        lbl.setOpaque(true);
        lbl.setBackground(BangMauTheme.SURFACE_CARD);
        lbl.setForeground(mauSo);
        lbl.setFont(BangMauTheme.FONT_KPI_SO);

        Border vienCard = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(BangMauTheme.BORDER_NHAT, 1),
                tieuDe,
                TitledBorder.LEADING,
                TitledBorder.TOP,
                BangMauTheme.FONT_PHU,
                BangMauTheme.TEXT_PHU
        );
        lbl.setBorder(BorderFactory.createCompoundBorder(
                vienCard,
                BorderFactory.createEmptyBorder(8, 12, 10, 12)
        ));
    }

    private static void trangTriONhap(JTextField tf) {
        tf.setFont(BangMauTheme.FONT_NOI_DUNG);
        tf.setForeground(BangMauTheme.TEXT_CHINH);
        boolean coSua = tf.isEditable() && tf.isEnabled();
        tf.setBackground(coSua ? BangMauTheme.SURFACE_CARD : BangMauTheme.ZEBRA_ROW);
        tf.setCaretColor(BangMauTheme.PRIMARY);

        Border vienThuong = BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BangMauTheme.BORDER_INPUT, 1),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)
        );
        Border vienFocus = BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BangMauTheme.BORDER_FOCUS, 1),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)
        );
        tf.setBorder(vienThuong);

        if (!Boolean.TRUE.equals(tf.getClientProperty(BangMauTheme.KEY_FOCUS_LISTENER))) {
            tf.addFocusListener(new FocusAdapter() {
                @Override
                public void focusGained(FocusEvent e) {
                    if (tf.isEditable() && tf.isEnabled()) {
                        tf.setBorder(vienFocus);
                    }
                }

                @Override
                public void focusLost(FocusEvent e) {
                    tf.setBorder(vienThuong);
                }
            });
            tf.putClientProperty(BangMauTheme.KEY_FOCUS_LISTENER, Boolean.TRUE);
        }

        if (tf instanceof JPasswordField pf) {
            pf.setFont(BangMauTheme.FONT_NOI_DUNG);
        }
    }

    private static void dieuChinhKichThuocDialogAnToan(JDialog dialog) {
        Dimension pref = dialog.getPreferredSize();
        Dimension cur = dialog.getSize();
        if (pref == null || cur == null) {
            return;
        }
        int newW = Math.max(cur.width, pref.width + 12);
        int newH = Math.max(cur.height, pref.height + 12);
        if (newW > cur.width || newH > cur.height) {
            dialog.setSize(newW, newH);
            dialog.setLocationRelativeTo(dialog.getOwner());
        }
    }
}
