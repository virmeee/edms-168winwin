package app.ui.theme;

import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JViewport;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

/**
 * Trang tri JTable: chieu cao dong thoang, header dam ro rang, zebra row,
 * dem o, can le so va tu to mau ngu nghia cho cot trang thai.
 */
public final class TrangTriBangUtil {

    private static final int CHIEU_CAO_DONG = 32;
    private static final int CHIEU_CAO_HEADER = 34;

    private TrangTriBangUtil() {
    }

    public static void apDung(JTable table) {
        if (table == null) {
            return;
        }
        table.setRowHeight(CHIEU_CAO_DONG);
        table.setFont(BangMauTheme.FONT_NOI_DUNG);
        table.setBackground(BangMauTheme.SURFACE_CARD);
        table.setForeground(BangMauTheme.TEXT_CHINH);
        table.setSelectionBackground(BangMauTheme.SELECTION_NEN);
        table.setSelectionForeground(BangMauTheme.SELECTION_CHU);
        table.setGridColor(BangMauTheme.BORDER_NHAT);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setFillsViewportHeight(true);

        JTableHeader header = table.getTableHeader();
        if (header != null) {
            header.setReorderingAllowed(false);
            header.setBackground(BangMauTheme.TABLE_HEADER_NEN);
            header.setForeground(BangMauTheme.TABLE_HEADER_CHU);
            header.setFont(BangMauTheme.FONT_NOI_DUNG_DAM);
            header.setPreferredSize(new Dimension(header.getPreferredSize().width, CHIEU_CAO_HEADER));
            header.setDefaultRenderer(new BoVeHeaderRenderer());
        }

        BoVeOBangRenderer cellRenderer = new BoVeOBangRenderer();
        table.setDefaultRenderer(Object.class, cellRenderer);
        table.setDefaultRenderer(String.class, cellRenderer);
        table.setDefaultRenderer(Integer.class, cellRenderer);
        table.setDefaultRenderer(Long.class, cellRenderer);
        table.setDefaultRenderer(Number.class, cellRenderer);

        Container parent = table.getParent();
        if (parent instanceof JViewport viewport) {
            viewport.setBackground(BangMauTheme.SURFACE_CARD);
            if (viewport.getParent() instanceof JScrollPane sp) {
                sp.setBorder(BorderFactory.createLineBorder(BangMauTheme.BORDER_NHAT, 1));
                sp.getViewport().setBackground(BangMauTheme.SURFACE_CARD);
            }
        }
    }

    private static final class BoVeHeaderRenderer extends DefaultTableCellRenderer {

        BoVeHeaderRenderer() {
            setOpaque(true);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            JLabel lbl = (JLabel) super.getTableCellRendererComponent(
                    table, value, false, false, row, column);
            lbl.setBackground(BangMauTheme.TABLE_HEADER_NEN);
            lbl.setForeground(BangMauTheme.TABLE_HEADER_CHU);
            lbl.setFont(BangMauTheme.FONT_NOI_DUNG_DAM);
            lbl.setHorizontalAlignment(SwingConstants.LEFT);
            lbl.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, BangMauTheme.BORDER_INPUT),
                    BorderFactory.createEmptyBorder(0, 10, 0, 10)
            ));
            return lbl;
        }
    }

    private static final class BoVeOBangRenderer extends DefaultTableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            JLabel lbl = (JLabel) super.getTableCellRendererComponent(
                    table, value, isSelected, hasFocus, row, column);
            lbl.setOpaque(true);
            lbl.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));

            String text = value == null ? "" : String.valueOf(value).trim();
            Color[] mauTrangThai = timMauTrangThai(text);

            if (mauTrangThai != null) {
                lbl.setHorizontalAlignment(SwingConstants.CENTER);
                lbl.setFont(BangMauTheme.FONT_BADGE);
                lbl.setBackground(isSelected ? BangMauTheme.SELECTION_NEN : mauTrangThai[0]);
                lbl.setForeground(mauTrangThai[1]);
                return lbl;
            }

            lbl.setFont(BangMauTheme.FONT_NOI_DUNG);
            lbl.setHorizontalAlignment(value instanceof Number
                    ? SwingConstants.RIGHT : SwingConstants.LEFT);

            if (isSelected) {
                lbl.setBackground(BangMauTheme.SELECTION_NEN);
                lbl.setForeground(BangMauTheme.SELECTION_CHU);
            } else {
                lbl.setBackground(row % 2 == 0 ? BangMauTheme.SURFACE_CARD : BangMauTheme.ZEBRA_ROW);
                lbl.setForeground(BangMauTheme.TEXT_CHINH);
            }
            return lbl;
        }

        private static Color[] timMauTrangThai(String raw) {
            if (raw.isEmpty()) {
                return null;
            }
            String s = raw.toLowerCase(Locale.ROOT);
            return switch (s) {
                case "bản nháp", "nhap" ->
                    new Color[]{BangMauTheme.STATUS_NHAP_NEN, BangMauTheme.STATUS_NHAP_CHU};
                case "chờ phê duyệt", "chờ duyệt", "cho_duyet" ->
                    new Color[]{BangMauTheme.STATUS_CHO_NEN, BangMauTheme.STATUS_CHO_CHU};
                case "đã phê duyệt", "đã duyệt", "da_duyet", "hoạt động", "hoat_dong" ->
                    new Color[]{BangMauTheme.STATUS_DUYET_NEN, BangMauTheme.STATUS_DUYET_CHU};
                case "từ chối", "tu_choi", "bị khóa", "bi_khoa" ->
                    new Color[]{BangMauTheme.STATUS_TU_CHOI_NEN, BangMauTheme.STATUS_TU_CHOI_CHU};
                case "ngừng sử dụng", "lưu trữ", "luu_tru" ->
                    new Color[]{BangMauTheme.STATUS_LUU_TRU_NEN, BangMauTheme.STATUS_LUU_TRU_CHU};
                default -> null;
            };
        }
    }
}
