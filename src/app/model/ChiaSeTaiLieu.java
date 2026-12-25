package app.model;

import java.time.LocalDateTime;

public class ChiaSeTaiLieu {
    private int maCs;
    private int maTl;
    private String soHieuTl;
    private String tieuDeTl;
    private int nguoiChiaSe;
    private String tenNguoiChiaSe;
    private int nguoiNhan;
    private String tenNguoiNhan;
    private LocalDateTime ngayTao;
    private LocalDateTime ngayHetHan;

    public ChiaSeTaiLieu() {
    }

    public int getMaCs() { return maCs; }
    public void setMaCs(int maCs) { this.maCs = maCs; }

    public int getMaTl() { return maTl; }
    public void setMaTl(int maTl) { this.maTl = maTl; }

    public String getSoHieuTl() { return soHieuTl; }
    public void setSoHieuTl(String soHieuTl) { this.soHieuTl = soHieuTl; }

    public String getTieuDeTl() { return tieuDeTl; }
    public void setTieuDeTl(String tieuDeTl) { this.tieuDeTl = tieuDeTl; }

    public int getNguoiChiaSe() { return nguoiChiaSe; }
    public void setNguoiChiaSe(int nguoiChiaSe) { this.nguoiChiaSe = nguoiChiaSe; }

    public String getTenNguoiChiaSe() { return tenNguoiChiaSe; }
    public void setTenNguoiChiaSe(String tenNguoiChiaSe) { this.tenNguoiChiaSe = tenNguoiChiaSe; }

    public int getNguoiNhan() { return nguoiNhan; }
    public void setNguoiNhan(int nguoiNhan) { this.nguoiNhan = nguoiNhan; }

    public String getTenNguoiNhan() { return tenNguoiNhan; }
    public void setTenNguoiNhan(String tenNguoiNhan) { this.tenNguoiNhan = tenNguoiNhan; }

    public LocalDateTime getNgayTao() { return ngayTao; }
    public void setNgayTao(LocalDateTime ngayTao) { this.ngayTao = ngayTao; }

    public LocalDateTime getNgayHetHan() { return ngayHetHan; }
    public void setNgayHetHan(LocalDateTime ngayHetHan) { this.ngayHetHan = ngayHetHan; }
}
