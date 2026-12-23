package com.edms.view.components;

import com.edms.view.theme.AppColors;
import java.awt.*;
import javax.swing.JPanel;

/**
 * Thẻ JPanel bo góc kèm viền mảnh 1px giống phong cách ảnh mẫu.
 */
public class RoundedPanel extends JPanel {

    private final int arc;
    private Color fillColor;
    private Color borderColor;

    public RoundedPanel(int arc, Color fillColor, Color borderColor) {
        this.arc = arc;
        this.fillColor = fillColor;
        this.borderColor = borderColor;
        setOpaque(false);
    }

    public RoundedPanel() {
        this(12, AppColors.SURFACE, AppColors.BORDER);
    }

    public RoundedPanel(LayoutManager layout) {
        this();
        setLayout(layout);
    }

    public void setFillColor(Color fillColor) {
        this.fillColor = fillColor;
        repaint();
    }

    public void setBorderColor(Color borderColor) {
        this.borderColor = borderColor;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(fillColor);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
        if (borderColor != null) {
            g2.setColor(borderColor);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
