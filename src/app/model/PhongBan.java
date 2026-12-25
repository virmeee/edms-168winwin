package app.model;

public class PhongBan {
    private int maPb;
    private String tenPb;
    private Integer maTruongPhong;
    private String tenTruongPhong;
    private String moTa;
    private String trangThai = "HOAT_DONG";

    public PhongBan() {
    }

    public PhongBan(int maPb, String tenPb, Integer maTruongPhong, String moTa, String trangThai) {
        this.maPb = maPb;
        this.tenPb = tenPb;
        this.maTruongPhong = maTruongPhong;
        this.moTa = moTa;
        this.trangThai = trangThai;
    }

    public int getMaPb() { return maPb; }
    public void setMaPb(int maPb) { this.maPb = maPb; }

    public String getTenPb() { return tenPb; }
    public void setTenPb(String tenPb) { this.tenPb = tenPb; }

    public Integer getMaTruongPhong() { return maTruongPhong; }
    public void setMaTruongPhong(Integer maTruongPhong) { this.maTruongPhong = maTruongPhong; }

    public String getTenTruongPhong() { return tenTruongPhong; }
    public void setTenTruongPhong(String tenTruongPhong) { this.tenTruongPhong = tenTruongPhong; }

    public String getMoTa() { return moTa; }
    public void setMoTa(String moTa) { this.moTa = moTa; }

    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }

    @Override
    public String toString() {
        return tenPb == null ? "" : tenPb;
    }
}
