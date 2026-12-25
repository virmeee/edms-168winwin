package app.model;

public enum TrangThaiTaiLieu {
    NHAP("Bản nháp"),
    CHO_DUYET("Chờ phê duyệt"),
    DA_DUYET("Đã phê duyệt"),
    TU_CHOI("Từ chối"),
    LUU_TRU("Ngừng sử dụng");

    private final String tenHienThi;

    TrangThaiTaiLieu(String tenHienThi) {
        this.tenHienThi = tenHienThi;
    }

    public String getTenHienThi() {
        return tenHienThi;
    }

    @Override
    public String toString() {
        return tenHienThi;
    }

    public static TrangThaiTaiLieu tuMa(String ma) {
        if (ma == null || ma.isBlank()) {
            return NHAP;
        }
        String chuan = ma.trim().toUpperCase();
        for (TrangThaiTaiLieu tt : values()) {
            if (tt.name().equals(chuan)) {
                return tt;
            }
        }
        return NHAP;
    }
}
