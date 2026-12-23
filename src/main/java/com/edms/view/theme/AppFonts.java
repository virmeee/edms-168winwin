package com.edms.view.theme;

import java.awt.Font;

/**
 * Hệ thống Font Segoe UI hiển thị sắc nét tiếng Việt có dấu trên Windows.
 */
public final class AppFonts {

    public static final String FAMILY = "Segoe UI";

    public static final Font PAGE_TITLE = new Font(FAMILY, Font.BOLD, 22);
    public static final Font SECTION_TITLE = new Font(FAMILY, Font.BOLD, 14);
    public static final Font CARD_VALUE = new Font(FAMILY, Font.BOLD, 26);
    public static final Font SUBTITLE = new Font(FAMILY, Font.PLAIN, 13);
    public static final Font BODY = new Font(FAMILY, Font.PLAIN, 13);
    public static final Font BODY_BOLD = new Font(FAMILY, Font.BOLD, 13);
    public static final Font SMALL = new Font(FAMILY, Font.PLAIN, 12);
    public static final Font SMALL_BOLD = new Font(FAMILY, Font.BOLD, 12);
    public static final Font TINY_BOLD = new Font(FAMILY, Font.BOLD, 10);
    public static final Font NAV = new Font(FAMILY, Font.PLAIN, 13);
    public static final Font NAV_ACTIVE = new Font(FAMILY, Font.BOLD, 13);
    public static final Font BUTTON = new Font(FAMILY, Font.BOLD, 13);

    private AppFonts() {
    }
}
