package com.edms.model;

public enum DocumentStatus {
    DRAFT("DRAFT", "Bản nháp"),
    PENDING("PENDING", "Chờ phê duyệt"),
    APPROVED("APPROVED", "Đã phê duyệt"),
    REJECTED("REJECTED", "Bị từ chối"),
    ARCHIVED("ARCHIVED", "Ngừng sử dụng");

    private final String code;
    private final String displayName;

    DocumentStatus(String code, String displayName) {
        this.code = code;
        this.displayName = displayName;
    }

    public String getCode() {
        return code;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static DocumentStatus fromCode(String code) {
        if (code == null) {
            return DRAFT;
        }
        for (DocumentStatus status : values()) {
            if (status.code.equalsIgnoreCase(code.trim())) {
                return status;
            }
        }
        return DRAFT;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
