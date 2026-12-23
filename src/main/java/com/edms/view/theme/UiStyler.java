package com.edms.view.theme;

import com.edms.view.components.PillBadgeCellRenderer;
import com.edms.view.components.VectorIcons;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

/**
 * Helper gắn icon vector, style FlatLaf bo góc và renderer badge màu sau initComponents()
 * để toàn bộ file .form chỉ chứa component chuẩn javax.swing.* (mở Design view trên NetBeans 100% mượt).
 */
public final class UiStyler {

    private UiStyler() {
    }

    public static void stylePrimaryButton(JButton btn, VectorIcons.Type icon) {
        btn.setFont(AppFonts.BUTTON);
        btn.setForeground(Color.WHITE);
        btn.setBackground(AppColors.PRIMARY);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.putClientProperty("JButton.buttonType", "roundRect");
        btn.setBorder(new EmptyBorder(8, 14, 8, 14));
        if (icon != null) {
            btn.setIcon(VectorIcons.of(icon, 15, Color.WHITE));
            btn.setIconTextGap(6);
        }
    }

    public static void styleSecondaryButton(JButton btn, VectorIcons.Type icon) {
        btn.setFont(AppFonts.BODY_BOLD);
        btn.setForeground(AppColors.TEXT_PRIMARY);
        btn.setBackground(AppColors.SURFACE);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.putClientProperty("JButton.buttonType", "roundRect");
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppColors.BORDER, 1, true),
                new EmptyBorder(7, 12, 7, 12)
        ));
        if (icon != null) {
            btn.setIcon(VectorIcons.of(icon, 15, AppColors.TEXT_SECONDARY));
            btn.setIconTextGap(6);
        }
    }

    public static void styleDangerButton(JButton btn, VectorIcons.Type icon) {
        btn.setFont(AppFonts.BODY_BOLD);
        btn.setForeground(AppColors.DANGER);
        btn.setBackground(AppColors.DANGER_SOFT);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.putClientProperty("JButton.buttonType", "roundRect");
        btn.setBorder(new EmptyBorder(7, 12, 7, 12));
        if (icon != null) {
            btn.setIcon(VectorIcons.of(icon, 15, AppColors.DANGER));
            btn.setIconTextGap(6);
        }
    }

    public static void styleSuccessButton(JButton btn, VectorIcons.Type icon) {
        btn.setFont(AppFonts.BODY_BOLD);
        btn.setForeground(Color.WHITE);
        btn.setBackground(AppColors.SUCCESS);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.putClientProperty("JButton.buttonType", "roundRect");
        btn.setBorder(new EmptyBorder(7, 12, 7, 12));
        if (icon != null) {
            btn.setIcon(VectorIcons.of(icon, 15, Color.WHITE));
            btn.setIconTextGap(6);
        }
    }

    public static void styleSidebarButton(JButton btn, VectorIcons.Type icon, boolean active) {
        btn.setFont(active ? AppFonts.NAV_ACTIVE : AppFonts.NAV);
        Color fg = active ? AppColors.SIDEBAR_TEXT_ACTIVE : AppColors.SIDEBAR_TEXT;
        btn.setForeground(fg);
        btn.setBackground(active ? AppColors.SIDEBAR_ACTIVE : AppColors.SIDEBAR_BG);
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(9, 14, 9, 14));
        btn.putClientProperty("JButton.buttonType", "roundRect");
        if (icon != null) {
            btn.setIcon(VectorIcons.of(icon, 16, fg));
            btn.setIconTextGap(10);
        }
    }

    public static void styleTable(JTable table) {
        table.setRowHeight(40);
        table.setFont(AppFonts.BODY);
        table.setForeground(AppColors.TEXT_PRIMARY);
        table.setBackground(AppColors.SURFACE);
        table.setSelectionBackground(AppColors.ROW_SELECTED);
        table.setSelectionForeground(AppColors.TEXT_PRIMARY);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(AppColors.BORDER);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        table.setFillsViewportHeight(true);

        JTableHeader header = table.getTableHeader();
        header.setFont(AppFonts.SMALL_BOLD);
        header.setForeground(AppColors.TEXT_SECONDARY);
        header.setBackground(AppColors.SURFACE_ALT);
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(header.getWidth(), 38));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, AppColors.BORDER));

        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer();
        cellRenderer.setBorder(new EmptyBorder(0, 10, 0, 10));
        table.setDefaultRenderer(Object.class, cellRenderer);
    }

    public static void setCategoryBadgeColumn(JTable table, int colIndex) {
        if (colIndex >= 0 && colIndex < table.getColumnModel().getColumnCount()) {
            table.getColumnModel().getColumn(colIndex)
                    .setCellRenderer(new PillBadgeCellRenderer(AppColors::categoryBadgeColor));
        }
    }

    public static void setStatusBadgeColumn(JTable table, int colIndex) {
        if (colIndex >= 0 && colIndex < table.getColumnModel().getColumnCount()) {
            table.getColumnModel().getColumn(colIndex)
                    .setCellRenderer(new PillBadgeCellRenderer(AppColors::statusBadgeColor));
        }
    }

    public static void styleTextField(JTextField field, String placeholder, VectorIcons.Type leadingIcon) {
        field.setFont(AppFonts.BODY);
        if (placeholder != null) {
            field.putClientProperty("JTextField.placeholderText", placeholder);
        }
        if (leadingIcon != null) {
            field.putClientProperty("JTextField.leadingIcon", VectorIcons.of(leadingIcon, 15, AppColors.TEXT_MUTED));
        }
    }

    public static int getSelectedModelRow(JTable table) {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            return -1;
        }
        return table.convertRowIndexToModel(viewRow);
    }
}
