package com.edms.model;

public enum RoleType {
    ADMIN("ADMIN", "Quản trị viên"),
    MANAGER("MANAGER", "Quản lý"),
    EMPLOYEE("EMPLOYEE", "Nhân viên"),
    VIEWER("VIEWER", "Người xem");

    private final String code;
    private final String displayName;

    RoleType(String code, String displayName) {
        this.code = code;
        this.displayName = displayName;
    }

    public String getCode() {
        return code;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static RoleType fromCode(String code) {
        if (code == null) {
            return VIEWER;
        }
        for (RoleType type : values()) {
            if (type.code.equalsIgnoreCase(code.trim())) {
                return type;
            }
        }
        return VIEWER;
    }
}
