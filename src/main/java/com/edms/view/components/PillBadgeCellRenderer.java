package com.edms.view.components;

import com.edms.view.theme.AppColors;
import java.awt.*;
import java.util.function.Function;
import javax.swing.*;
import javax.swing.table.TableCellRenderer;

/**
 * Renderer hiển thị badge viên thuốc nhiều màu bên trong ô JTable.
 */
public class PillBadgeCellRenderer extends JPanel implements TableCellRenderer {

    private final PillBadge badge = new PillBadge("", AppColors.PRIMARY, Color.WHITE);
    private final Function<String, Color> colorMapper;

    public PillBadgeCellRenderer(Function<String, Color> colorMapper) {
        this.colorMapper = colorMapper;
        setLayout(new GridBagLayout());
        setOpaque(true);
        add(badge);
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value,
                                                   boolean isSelected, boolean hasFocus,
                                                   int row, int column) {
        String text = value == null ? "" : value.toString();
        badge.setText(text);
        Color color = colorMapper.apply(text);
        badge.setBadgeColor(color, Color.WHITE);
        setBackground(isSelected ? AppColors.ROW_SELECTED : AppColors.SURFACE);
        return this;
    }
}
