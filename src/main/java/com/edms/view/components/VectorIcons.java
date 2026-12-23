package com.edms.view.components;

import java.awt.*;
import java.awt.geom.Path2D;
import javax.swing.Icon;

/**
 * Bộ icon vector tự vẽ bằng Graphics2D (anti-aliased), không bao giờ lỗi ô vuông font trên Windows.
 */
public final class VectorIcons {

    public enum Type {
        DASHBOARD, DOCUMENT, FOLDER, SEARCH, SHARE, CHECK, USERS, SHIELD,
        LOG, CHART, UPLOAD, DOWNLOAD, EYE, EDIT, TRASH, PLUS, BELL,
        LOCK, LOGOUT, FILTER, EXPORT, KEY, REFRESH, FILE_PDF, SETTINGS
    }

    private VectorIcons() {
    }

    public static Icon of(Type type, int size, Color color) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
                g2.translate(x, y);
                float strokeW = Math.max(1.4f, size / 11f);
                g2.setStroke(new BasicStroke(strokeW, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.setColor(color);
                draw(g2, type, size);
                g2.dispose();
            }

            @Override
            public int getIconWidth() {
                return size;
            }

            @Override
            public int getIconHeight() {
                return size;
            }
        };
    }

    private static void draw(Graphics2D g2, Type type, int s) {
        int m = 2;
        int w = s - 2 * m;
        int h = s - 2 * m;
        int half = s / 2;

        switch (type) {
            case DASHBOARD -> {
                int box = (w - 3) / 2;
                g2.drawRoundRect(m, m, box, box, 2, 2);
                g2.drawRoundRect(m + box + 3, m, box, box, 2, 2);
                g2.drawRoundRect(m, m + box + 3, box, box, 2, 2);
                g2.drawRoundRect(m + box + 3, m + box + 3, box, box, 2, 2);
            }
            case DOCUMENT, FILE_PDF -> {
                int x1 = m + 1;
                int x2 = s - m - 1;
                int fold = Math.max(3, s / 4);
                Path2D p = new Path2D.Float();
                p.moveTo(x1, m);
                p.lineTo(x2 - fold, m);
                p.lineTo(x2, m + fold);
                p.lineTo(x2, s - m);
                p.lineTo(x1, s - m);
                p.closePath();
                g2.draw(p);
                g2.drawLine(x1 + 3, half, x2 - 3, half);
                g2.drawLine(x1 + 3, half + 3, x2 - 4, half + 3);
            }
            case FOLDER -> {
                Path2D p = new Path2D.Float();
                p.moveTo(m, m + 2);
                p.lineTo(m + w * 0.42f, m + 2);
                p.lineTo(m + w * 0.55f, m + 5);
                p.lineTo(s - m, m + 5);
                p.lineTo(s - m, s - m - 1);
                p.lineTo(m, s - m - 1);
                p.closePath();
                g2.draw(p);
            }
            case SEARCH -> {
                int r = (int) (w * 0.65);
                g2.drawOval(m, m, r, r);
                g2.drawLine(m + r - 1, m + r - 1, s - m, s - m);
            }
            case SHARE -> {
                int d = 4;
                g2.drawOval(m, half - 2, d, d);
                g2.drawOval(s - m - d, m, d, d);
                g2.drawOval(s - m - d, s - m - d, d, d);
                g2.drawLine(m + d, half - 1, s - m - d, m + 2);
                g2.drawLine(m + d, half + 1, s - m - d, s - m - 2);
            }
            case CHECK -> {
                g2.drawLine(m + 1, half + 1, half - 1, s - m - 2);
                g2.drawLine(half - 1, s - m - 2, s - m - 1, m + 2);
            }
            case USERS -> {
                g2.drawOval(half - 3, m, 6, 6);
                g2.drawArc(m + 1, half + 1, w - 2, h - 2, 0, 180);
            }
            case SHIELD -> {
                Path2D p = new Path2D.Float();
                p.moveTo(half, m);
                p.lineTo(s - m - 1, m + 3);
                p.lineTo(s - m - 1, half + 1);
                p.quadTo(s - m - 2, s - m - 1, half, s - m);
                p.quadTo(m + 2, s - m - 1, m + 1, half + 1);
                p.lineTo(m + 1, m + 3);
                p.closePath();
                g2.draw(p);
            }
            case LOG -> {
                g2.drawRoundRect(m, m, w, h, 3, 3);
                g2.drawLine(m + 3, m + 4, s - m - 3, m + 4);
                g2.drawLine(m + 3, half, s - m - 3, half);
                g2.drawLine(m + 3, s - m - 4, half + 2, s - m - 4);
            }
            case CHART -> {
                g2.drawLine(m, s - m, s - m, s - m);
                g2.drawLine(m + 2, s - m - 2, m + 2, half);
                g2.drawLine(half, s - m - 2, half, m + 2);
                g2.drawLine(s - m - 2, s - m - 2, s - m - 2, half - 2);
            }
            case UPLOAD -> {
                g2.drawLine(half, s - m - 4, half, m + 1);
                g2.drawLine(half - 4, m + 5, half, m + 1);
                g2.drawLine(half + 4, m + 5, half, m + 1);
                g2.drawLine(m + 1, s - m - 1, s - m - 1, s - m - 1);
            }
            case DOWNLOAD, EXPORT -> {
                g2.drawLine(half, m + 1, half, s - m - 4);
                g2.drawLine(half - 4, s - m - 8, half, s - m - 4);
                g2.drawLine(half + 4, s - m - 8, half, s - m - 4);
                g2.drawLine(m + 1, s - m - 1, s - m - 1, s - m - 1);
            }
            case EYE -> {
                g2.drawOval(m, m + 3, w, h - 6);
                g2.fillOval(half - 2, half - 2, 4, 4);
            }
            case EDIT -> {
                g2.drawLine(m + 2, s - m - 2, s - m - 2, m + 2);
                g2.drawLine(m + 1, s - m - 1, m + 5, s - m - 2);
            }
            case TRASH -> {
                g2.drawLine(m + 1, m + 3, s - m - 1, m + 3);
                g2.drawRect(m + 3, m + 3, w - 6, h - 4);
                g2.drawLine(half - 2, m + 1, half + 2, m + 1);
            }
            case PLUS -> {
                g2.drawLine(half, m + 1, half, s - m - 1);
                g2.drawLine(m + 1, half, s - m - 1, half);
            }
            case BELL -> {
                g2.drawArc(m + 2, m + 1, w - 4, h - 2, 0, 180);
                g2.drawLine(m + 1, s - m - 3, s - m - 1, s - m - 3);
                g2.drawLine(half - 1, s - m, half + 1, s - m);
            }
            case LOCK, KEY -> {
                g2.drawRoundRect(m + 2, half - 1, w - 4, h / 2 + 1, 3, 3);
                g2.drawArc(m + 4, m + 1, w - 8, h / 2 + 2, 0, 180);
            }
            case LOGOUT -> {
                g2.drawLine(m + 1, m + 1, m + 1, s - m - 1);
                g2.drawLine(m + 1, m + 1, half, m + 1);
                g2.drawLine(m + 1, s - m - 1, half, s - m - 1);
                g2.drawLine(half - 1, half, s - m - 1, half);
                g2.drawLine(s - m - 4, half - 3, s - m - 1, half);
                g2.drawLine(s - m - 4, half + 3, s - m - 1, half);
            }
            case FILTER -> {
                g2.drawLine(m, m + 2, s - m, m + 2);
                g2.drawLine(m + 2, half, s - m - 2, half);
                g2.drawLine(m + 4, s - m - 2, s - m - 4, s - m - 2);
            }
            case REFRESH -> {
                g2.drawArc(m + 1, m + 1, w - 2, h - 2, 30, 300);
            }
            case SETTINGS -> {
                g2.drawOval(half - 3, half - 3, 6, 6);
                g2.drawOval(m + 1, m + 1, w - 2, h - 2);
            }
        }
    }
}
