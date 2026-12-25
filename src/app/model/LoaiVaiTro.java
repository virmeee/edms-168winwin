package app.model;

public enum LoaiVaiTro {
    QUAN_TRI("Quản trị viên"),
    QUAN_LY("Quản lý"),
    NHAN_VIEN("Nhân viên"),
    NGUOI_XEM("Người xem");

    private final String tenHienThi;

    LoaiVaiTro(String tenHienThi) {
        this.tenHienThi = tenHienThi;
    }

    public String getTenHienThi() {
        return tenHienThi;
    }

    public static LoaiVaiTro tuMa(String ma) {
        if (ma == null || ma.isBlank()) {
            return NGUOI_XEM;
        }
        String chuan = ma.trim().toUpperCase();
        for (LoaiVaiTro v : values()) {
            if (v.name().equals(chuan)) {
                return v;
            }
        }
        return NGUOI_XEM;
    }
}
