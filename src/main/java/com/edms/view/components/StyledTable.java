package com.edms.view.components;

import com.edms.view.theme.AppColors;
import com.edms.view.theme.AppFonts;
import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableModel;

/**
 * Bảng JTable hiện đại, sạch sẽ, tự bật sắp xếp khi bấm tiêu đề cột (RowSorter).
 */
public class StyledTable extends JTable {

    public StyledTable(TableModel model) {
        super(model);
        setRowHeight(42);
        setFont(AppFonts.BODY);
        setForeground(AppColors.TEXT_PRIMARY);
        setBackground(AppColors.SURFACE);
        setSelectionBackground(AppColors.ROW_SELECTED);
        setSelectionForeground(AppColors.TEXT_PRIMARY);
        setShowVerticalLines(false);
        setShowHorizontalLines(true);
        setGridColor(AppColors.BORDER);
        setIntercellSpacing(new Dimension(0, 1));
        setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        setAutoCreateRowSorter(true);
        setFillsViewportHeight(true);

        JTableHeader header = getTableHeader();
        header.setFont(AppFonts.SMALL_BOLD);
        header.setForeground(AppColors.TEXT_SECONDARY);
        header.setBackground(AppColors.SURFACE_ALT);
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(header.getWidth(), 38));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, AppColors.BORDER));

        DefaultTableCellRenderer defaultRenderer = new DefaultTableCellRenderer();
        defaultRenderer.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
        setDefaultRenderer(Object.class, defaultRenderer);
    }

    public static JScrollPane wrap(JTable table) {
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(AppColors.BORDER, 1, true));
        scroll.getViewport().setBackground(AppColors.SURFACE);
        return scroll;
    }

    public int getSelectedModelRow() {
        int viewRow = getSelectedRow();
        if (viewRow < 0) {
            return -1;
        }
        return convertRowIndexToModel(viewRow);
    }
}
