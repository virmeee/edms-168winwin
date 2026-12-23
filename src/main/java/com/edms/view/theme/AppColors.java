package com.edms.view.theme;

import java.awt.Color;

/**
 * Bảng màu thống nhất bám sát ảnh mẫu (Sidebar xanh navy đậm, thẻ trắng, xanh dương nhấn).
 */
public final class AppColors {

    // Sidebar tối
    public static final Color SIDEBAR_BG = new Color(0x14, 0x23, 0x36);
    public static final Color SIDEBAR_HOVER = new Color(0x1C, 0x30, 0x47);
    public static final Color SIDEBAR_ACTIVE = new Color(0x24, 0x3B, 0x55);
    public static final Color SIDEBAR_TEXT = new Color(0xCB, 0xD5, 0xE1);
    public static final Color SIDEBAR_TEXT_ACTIVE = Color.WHITE;
    public static final Color SIDEBAR_MUTED = new Color(0x7C, 0x91, 0xAB);
    public static final Color SIDEBAR_CARD = new Color(0x1B, 0x2E, 0x46);

    // Nền & Thẻ nội dung
    public static final Color CONTENT_BG = new Color(0xF4, 0xF6, 0xFA);
    public static final Color SURFACE = Color.WHITE;
    public static final Color SURFACE_ALT = new Color(0xF8, 0xFA, 0xFC);
    public static final Color BORDER = new Color(0xE2, 0xE8, 0xF0);
    public static final Color ROW_SELECTED = new Color(0xEF, 0xF6, 0xFF);
    public static final Color HEADER_BG = Color.WHITE;

    // Văn bản
    public static final Color TEXT_PRIMARY = new Color(0x0F, 0x17, 0x2A);
    public static final Color TEXT_SECONDARY = new Color(0x47, 0x55, 0x69);
    public static final Color TEXT_MUTED = new Color(0x94, 0xA3, 0xB8);

    // Màu nhấn chính
    public static final Color PRIMARY = new Color(0x25, 0x63, 0xEB);
    public static final Color PRIMARY_HOVER = new Color(0x1D, 0x4E, 0xD8);
    public static final Color PRIMARY_SOFT = new Color(0xDB, 0xEA, 0xFE);

    // Màu ngữ nghĩa & Badge viên thuốc
    public static final Color SUCCESS = new Color(0x16, 0xA3, 0x4A);
    public static final Color SUCCESS_SOFT = new Color(0xDC, 0xFC, 0xE7);
    public static final Color WARNING = new Color(0xD9, 0x77, 0x06);
    public static final Color WARNING_SOFT = new Color(0xFE, 0xF3, 0xC7);
    public static final Color DANGER = new Color(0xDC, 0x26, 0x26);
    public static final Color DANGER_SOFT = new Color(0xFE, 0xE2, 0xE2);
    public static final Color PINK = new Color(0xDB, 0x27, 0x77);
    public static final Color PINK_SOFT = new Color(0xFC, 0xE7, 0xF3);
    public static final Color PURPLE = new Color(0x7C, 0x3A, 0xED);
    public static final Color PURPLE_SOFT = new Color(0xED, 0xE9, 0xFE);
    public static final Color TEAL = new Color(0x0D, 0x94, 0x88);
    public static final Color TEAL_SOFT = new Color(0xCC, 0xFB, 0xF1);
    public static final Color SLATE = new Color(0x47, 0x55, 0x69);
    public static final Color SLATE_SOFT = new Color(0xF1, 0xF5, 0xF9);

    // Badge vàng trên header (Chế độ Mock)
    public static final Color DEMO_BADGE_BG = new Color(0xFE, 0xF3, 0xC7);
    public static final Color DEMO_BADGE_TEXT = new Color(0x92, 0x40, 0x0E);

    private AppColors() {
    }

    public static Color categoryBadgeColor(String categoryName) {
        if (categoryName == null) {
            return SLATE;
        }
        String lower = categoryName.toLowerCase();
        if (lower.contains("hợp đồng") || lower.contains("pháp chế")) {
            return PRIMARY;
        }
        if (lower.contains("tài chính") || lower.contains("báo cáo")) {
            return SUCCESS;
        }
        if (lower.contains("nhân sự") || lower.contains("tuyển dụng")) {
            return PINK;
        }
        if (lower.contains("quyết định")) {
            return PURPLE;
        }
        if (lower.contains("kỹ thuật")) {
            return TEAL;
        }
        return new Color(0xE1, 0x1D, 0x48);
    }

    public static Color statusBadgeColor(String statusText) {
        if (statusText == null) {
            return SLATE;
        }
        return switch (statusText) {
            case "Đã phê duyệt", "APPROVED", "ACTIVE", "Hoạt động" -> SUCCESS;
            case "Chờ phê duyệt", "PENDING" -> WARNING;
            case "Bị từ chối", "REJECTED", "LOCKED", "Đã khóa" -> DANGER;
            case "Bản nháp", "DRAFT" -> PRIMARY;
            case "Ngừng sử dụng", "ARCHIVED", "INACTIVE" -> SLATE;
            default -> SLATE;
        };
    }
}
