package com.edms.view.components;

import com.edms.view.theme.AppColors;
import com.edms.view.theme.AppFonts;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/**
 * Thẻ KPI thống kê dùng cho Dashboard và Báo cáo.
 */
public class KpiCard extends RoundedPanel {

    private final JLabel valueLabel;
    private final JLabel subtitleLabel;

    public KpiCard(String title, String value, String subtitle, Color accentColor, VectorIcons.Type iconType) {
        super(12, AppColors.SURFACE, AppColors.BORDER);
        setLayout(new BorderLayout(12, 6));
        setBorder(new EmptyBorder(16, 18, 16, 18));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(AppFonts.SMALL_BOLD);
        titleLbl.setForeground(AppColors.TEXT_SECONDARY);
        top.add(titleLbl, BorderLayout.WEST);

        JPanel iconWrap = new RoundedPanel(20, new Color(
                accentColor.getRed(), accentColor.getGreen(), accentColor.getBlue(), 30), null);
        iconWrap.setPreferredSize(new Dimension(36, 36));
        iconWrap.setLayout(new GridBagLayout());
        iconWrap.add(new JLabel(VectorIcons.of(iconType, 18, accentColor)));
        top.add(iconWrap, BorderLayout.EAST);

        valueLabel = new JLabel(value);
        valueLabel.setFont(AppFonts.CARD_VALUE);
        valueLabel.setForeground(AppColors.TEXT_PRIMARY);

        subtitleLabel = new JLabel(subtitle);
        subtitleLabel.setFont(AppFonts.SMALL);
        subtitleLabel.setForeground(AppColors.TEXT_MUTED);

        add(top, BorderLayout.NORTH);
        add(valueLabel, BorderLayout.CENTER);
        add(subtitleLabel, BorderLayout.SOUTH);
    }

    public void setValue(String value) {
        valueLabel.setText(value);
    }

    public void setSubtitle(String subtitle) {
        subtitleLabel.setText(subtitle);
    }
}
