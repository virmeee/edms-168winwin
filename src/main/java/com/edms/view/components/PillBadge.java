package com.edms.view.components;

import com.edms.view.theme.AppFonts;
import java.awt.*;
import javax.swing.JLabel;
import javax.swing.border.EmptyBorder;

/**
 * Nhãn viên thuốc bo tròn nhiều màu giống thiết kế mẫu (vd: "Hợp đồng", "Đã phê duyệt").
 */
public class PillBadge extends JLabel {

    private Color bgColor;

    public PillBadge(String text, Color bgColor, Color textColor) {
        super(text);
        this.bgColor = bgColor;
        setForeground(textColor);
        setFont(AppFonts.TINY_BOLD);
        setOpaque(false);
        setHorizontalAlignment(CENTER);
        setBorder(new EmptyBorder(3, 10, 3, 10));
    }

    public void setBadgeColor(Color bgColor, Color textColor) {
        this.bgColor = bgColor;
        setForeground(textColor);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(bgColor);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
        g2.dispose();
        super.paintComponent(g);
    }
}
