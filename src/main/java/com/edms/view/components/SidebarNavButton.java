package com.edms.view.components;

import com.edms.view.theme.AppColors;
import com.edms.view.theme.AppFonts;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/**
 * Nút điều hướng trên Sidebar tối màu.
 */
public class SidebarNavButton extends JButton {

    private final VectorIcons.Type iconType;
    private boolean active = false;
    private boolean hovered = false;

    public SidebarNavButton(String text, VectorIcons.Type iconType) {
        super(text);
        this.iconType = iconType;
        setFont(AppFonts.NAV);
        setForeground(AppColors.SIDEBAR_TEXT);
        setHorizontalAlignment(SwingConstants.LEFT);
        setIcon(VectorIcons.of(iconType, 16, AppColors.SIDEBAR_TEXT));
        setIconTextGap(10);
        setBorder(new EmptyBorder(10, 14, 10, 14));
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hovered = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hovered = false;
                repaint();
            }
        });
    }

    public void setActive(boolean active) {
        this.active = active;
        setFont(active ? AppFonts.NAV_ACTIVE : AppFonts.NAV);
        Color c = active ? AppColors.SIDEBAR_TEXT_ACTIVE : AppColors.SIDEBAR_TEXT;
        setForeground(c);
        setIcon(VectorIcons.of(iconType, 16, c));
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        if (active || hovered) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(active ? AppColors.SIDEBAR_ACTIVE : AppColors.SIDEBAR_HOVER);
            g2.fillRoundRect(0, 1, getWidth(), getHeight() - 2, 10, 10);
            g2.dispose();
        }
        super.paintComponent(g);
    }
}
