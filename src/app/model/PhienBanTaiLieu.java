package app.model;

import java.time.LocalDateTime;

public class PhienBanTaiLieu {
    private int maPbTl;
    private int maTl;
    private int soPhienBan;
    private int maTep;
    private String tenTep;
    private String duongDan;
    private String loaiTep;
    private long kichThuoc;
    private String maBam;
    private int nguoiCapNhat;
    private String tenNguoiCapNhat;
    private String ghiChuThayDoi;
    private LocalDateTime ngayTao;

    public PhienBanTaiLieu() {
    }

    public int getMaPbTl() { return maPbTl; }
    public void setMaPbTl(int maPbTl) { this.maPbTl = maPbTl; }

    public int getMaTl() { return maTl; }
    public void setMaTl(int maTl) { this.maTl = maTl; }

    public int getSoPhienBan() { return soPhienBan; }
    public void setSoPhienBan(int soPhienBan) { this.soPhienBan = soPhienBan; }

    public int getMaTep() { return maTep; }
    public void setMaTep(int maTep) { this.maTep = maTep; }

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

    public int getNguoiCapNhat() { return nguoiCapNhat; }
    public void setNguoiCapNhat(int nguoiCapNhat) { this.nguoiCapNhat = nguoiCapNhat; }

    public String getTenNguoiCapNhat() { return tenNguoiCapNhat; }
    public void setTenNguoiCapNhat(String tenNguoiCapNhat) { this.tenNguoiCapNhat = tenNguoiCapNhat; }

    public String getGhiChuThayDoi() { return ghiChuThayDoi; }
    public void setGhiChuThayDoi(String ghiChuThayDoi) { this.ghiChuThayDoi = ghiChuThayDoi; }

    public LocalDateTime getNgayTao() { return ngayTao; }
    public void setNgayTao(LocalDateTime ngayTao) { this.ngayTao = ngayTao; }
}
