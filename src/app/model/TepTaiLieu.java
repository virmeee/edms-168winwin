package app.model;

import java.time.LocalDateTime;

public class TepTaiLieu {
    private int maTep;
    private int maTl;
    private String tenTep;
    private String duongDan;
    private String loaiTep;
    private long kichThuoc;
    private String maBam;
    private LocalDateTime ngayTaiLen;

    public TepTaiLieu() {
    }

    public int getMaTep() { return maTep; }
    public void setMaTep(int maTep) { this.maTep = maTep; }

    public int getMaTl() { return maTl; }
    public void setMaTl(int maTl) { this.maTl = maTl; }

    public String getTenTep() { return tenTep; }
    public void setTenTep(String tenTep) { this.tenTep = tenTep; }

    public String getDuongDan() { return duongDan; }
    public void setDuongDan(String duongDan) { this.duongDan = duongDan; }

    public String getLoaiTep() { return loaiTep; }
    public void setLoaiTep(String loaiTep) { this.loaiTep = loaiTep; }

    public long getKichThuoc() { return kichThuoc; }
    public void setKichThuoc(long kichThuoc) { this.kichThuoc = kichThuoc; }

    public String getMaBam() { return maBam; }
    public void setMaBam(String maBam) { this.maBam = maBam; }

    public LocalDateTime getNgayTaiLen() { return ngayTaiLen; }
    public void setNgayTaiLen(LocalDateTime ngayTaiLen) { this.ngayTaiLen = ngayTaiLen; }
}
