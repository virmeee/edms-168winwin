package app.ui.theme;

import java.awt.Color;
import java.awt.Font;

/**
 * Bang token mau sac, font chu va khoa clientProperty cho giao dien Muc 1
 * (Phuong an 1: Slate Enterprise & Scan Blue - dat tuong phan WCAG AA).
 */
public final class BangMauTheme {

    // ===== Sidebar toi =====
    public static final Color SIDEBAR_NEN = new Color(0x1E293B);
    public static final Color SIDEBAR_HOVER = new Color(0x334155);
    public static final Color SIDEBAR_ACTIVE = new Color(0x2563EB);
    public static final Color SIDEBAR_ACTIVE_VIEN = new Color(0x93C5FD);
    public static final Color SIDEBAR_CHU = new Color(0xE2E8F0);
    public static final Color SIDEBAR_CHU_ACTIVE = Color.WHITE;
    public static final Color SIDEBAR_VIEN = new Color(0x0F172A);
    public static final Color SIDEBAR_FOOTER_NEN = new Color(0x334155);
    public static final Color SIDEBAR_FOOTER_HOVER = new Color(0x475569);
    public static final Color SIDEBAR_FOOTER_CHU = new Color(0xF8FAFC);
    public static final Color SIDEBAR_DANGER_NEN = new Color(0x991B1B);
    public static final Color SIDEBAR_DANGER_HOVER = new Color(0xDC2626);

    // ===== Hanh dong chinh / phu / nguy hiem =====
    public static final Color PRIMARY = new Color(0x2563EB);
    public static final Color PRIMARY_HOVER = new Color(0x1D4ED8);
    public static final Color PRIMARY_PRESSED = new Color(0x1E40AF);
    public static final Color ON_PRIMARY = Color.WHITE;

    public static final Color DANGER = new Color(0xDC2626);
    public static final Color DANGER_HOVER = new Color(0xB91C1C);
    public static final Color DANGER_PRESSED = new Color(0x991B1B);
    public static final Color ON_DANGER = Color.WHITE;

    public static final Color SECONDARY_NEN = Color.WHITE;
    public static final Color SECONDARY_HOVER = new Color(0xF1F5F9);
    public static final Color SECONDARY_PRESSED = new Color(0xE2E8F0);
    public static final Color SECONDARY_VIEN = new Color(0xCBD5E1);

    // ===== Be mat, bang du lieu, chu, vien =====
    public static final Color CANVAS_NEN = new Color(0xF8FAFC);
    public static final Color SURFACE_CARD = Color.WHITE;
    public static final Color ZEBRA_ROW = new Color(0xF1F5F9);
    public static final Color SELECTION_NEN = new Color(0xDBEAFE);
    public static final Color SELECTION_CHU = new Color(0x1E3A8A);
    public static final Color TABLE_HEADER_NEN = new Color(0xF1F5F9);
    public static final Color TABLE_HEADER_CHU = new Color(0x334155);
    public static final Color TEXT_CHINH = new Color(0x0F172A);
    public static final Color TEXT_PHU = new Color(0x475569);
    public static final Color TEXT_MO = new Color(0x94A3B8);
    public static final Color BORDER_NHAT = new Color(0xE2E8F0);
    public static final Color BORDER_INPUT = new Color(0xCBD5E1);
    public static final Color BORDER_FOCUS = new Color(0x2563EB);
    public static final Color FOCUS_RING = new Color(0x93C5FD);

    // ===== Mau ngu nghia trang thai (WCAG AA) =====
    public static final Color STATUS_NHAP_NEN = new Color(0xF1F5F9);
    public static final Color STATUS_NHAP_CHU = new Color(0x475569);

    public static final Color STATUS_CHO_NEN = new Color(0xFEF3C7);
    public static final Color STATUS_CHO_CHU = new Color(0xB45309);

    public static final Color STATUS_DUYET_NEN = new Color(0xDCFCE7);
    public static final Color STATUS_DUYET_CHU = new Color(0x15803D);

    public static final Color STATUS_TU_CHOI_NEN = new Color(0xFEE2E2);
    public static final Color STATUS_TU_CHOI_CHU = new Color(0xB91C1C);

    public static final Color STATUS_LUU_TRU_NEN = new Color(0xE0E7FF);
    public static final Color STATUS_LUU_TRU_CHU = new Color(0x3730A3);

    // ===== Typography Desktop (Segoe UI ho tro tieng Viet day du) =====
    public static final String TEN_FONT = "Segoe UI";
    public static final Font FONT_TIEU_DE_LON = new Font(TEN_FONT, Font.BOLD, 19);
    public static final Font FONT_TIEU_DE = new Font(TEN_FONT, Font.BOLD, 16);
    public static final Font FONT_MUC = new Font(TEN_FONT, Font.BOLD, 14);
    public static final Font FONT_NOI_DUNG = new Font(TEN_FONT, Font.PLAIN, 13);
    public static final Font FONT_NOI_DUNG_DAM = new Font(TEN_FONT, Font.BOLD, 13);
    public static final Font FONT_PHU = new Font(TEN_FONT, Font.PLAIN, 12);
    public static final Font FONT_BADGE = new Font(TEN_FONT, Font.BOLD, 12);
    public static final Font FONT_KPI_SO = new Font(TEN_FONT, Font.BOLD, 26);

    // ===== ClientProperty keys =====
    public static final String KEY_DA_TRANG_TRI = "app.theme.applied";
    public static final String KEY_LOAI_NUT = "app.theme.buttonType";
    public static final String KEY_SIDEBAR_ACTIVE = "app.theme.sidebarActive";
    public static final String KEY_GIU_NGUYEN_NEN = "app.theme.keepBackground";
    public static final String KEY_FOCUS_LISTENER = "app.theme.focusListener";

    // ===== Gia tri loai nut =====
    public static final String LOAI_PRIMARY = "PRIMARY";
    public static final String LOAI_SECONDARY = "SECONDARY";
    public static final String LOAI_DANGER = "DANGER";
    public static final String LOAI_SIDEBAR = "SIDEBAR";
    public static final String LOAI_SIDEBAR_FOOTER = "SIDEBAR_FOOTER";
    public static final String LOAI_SIDEBAR_DANGER = "SIDEBAR_DANGER";

    private BangMauTheme() {
    }
}
