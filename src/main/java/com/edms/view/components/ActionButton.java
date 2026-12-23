package com.edms.view.components;

import com.edms.view.theme.AppColors;
import com.edms.view.theme.AppFonts;
import java.awt.*;
import javax.swing.*;

/**
 * Helper tạo các nút chuẩn: Chính (Xanh dương), Phụ (Trắng viền), Nguy hiểm (Đỏ).
 */
public final class ActionButton {

    private ActionButton() {
    }

    public static JButton primary(String text, VectorIcons.Type iconType) {
        JButton btn = new JButton(text);
        btn.setFont(AppFonts.BUTTON);
        btn.setForeground(Color.WHITE);
        btn.setBackground(AppColors.PRIMARY);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.putClientProperty("JButton.buttonType", "roundRect");
        btn.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        if (iconType != null) {
            btn.setIcon(VectorIcons.of(iconType, 15, Color.WHITE));
            btn.setIconTextGap(6);
        }
        return btn;
    }

    public static JButton secondary(String text, VectorIcons.Type iconType) {
        JButton btn = new JButton(text);
        btn.setFont(AppFonts.BODY_BOLD);
        btn.setForeground(AppColors.TEXT_PRIMARY);
        btn.setBackground(AppColors.SURFACE);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppColors.BORDER, 1, true),
                BorderFactory.createEmptyBorder(7, 12, 7, 12)
        ));
        if (iconType != null) {
            btn.setIcon(VectorIcons.of(iconType, 15, AppColors.TEXT_SECONDARY));
            btn.setIconTextGap(6);
        }
        return btn;
    }

    public static JButton danger(String text, VectorIcons.Type iconType) {
        JButton btn = new JButton(text);
        btn.setFont(AppFonts.BODY_BOLD);
        btn.setForeground(AppColors.DANGER);
        btn.setBackground(AppColors.DANGER_SOFT);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(7, 12, 7, 12));
        if (iconType != null) {
            btn.setIcon(VectorIcons.of(iconType, 15, AppColors.DANGER));
            btn.setIconTextGap(6);
        }
        return btn;
    }

    public static JButton success(String text, VectorIcons.Type iconType) {
        JButton btn = new JButton(text);
        btn.setFont(AppFonts.BODY_BOLD);
        btn.setForeground(Color.WHITE);
        btn.setBackground(AppColors.SUCCESS);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(7, 12, 7, 12));
        if (iconType != null) {
            btn.setIcon(VectorIcons.of(iconType, 15, Color.WHITE));
            btn.setIconTextGap(6);
        }
        return btn;
    }
}
