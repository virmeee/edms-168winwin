package app.model;

import java.time.LocalDateTime;

public class PheDuyet {
    private int maPd;
    private int maTl;
    private String soHieuTl;
    private String tieuDeTl;
    private int nguoiGui;
    private String tenNguoiGui;
    private Integer nguoiDuyet;
    private String tenNguoiDuyet;
    private String trangThai = "CHO_DUYET";
    private String nhanXet;
    private LocalDateTime ngayTao;
    private LocalDateTime ngayDuyet;

    public PheDuyet() {
    }

    public int getMaPd() { return maPd; }
    public void setMaPd(int maPd) { this.maPd = maPd; }

    public int getMaTl() { return maTl; }
    public void setMaTl(int maTl) { this.maTl = maTl; }

    public String getSoHieuTl() { return soHieuTl; }
    public void setSoHieuTl(String soHieuTl) { this.soHieuTl = soHieuTl; }

    public String getTieuDeTl() { return tieuDeTl; }
    public void setTieuDeTl(String tieuDeTl) { this.tieuDeTl = tieuDeTl; }

    public int getNguoiGui() { return nguoiGui; }
    public void setNguoiGui(int nguoiGui) { this.nguoiGui = nguoiGui; }

    public String getTenNguoiGui() { return tenNguoiGui; }
    public void setTenNguoiGui(String tenNguoiGui) { this.tenNguoiGui = tenNguoiGui; }

    public Integer getNguoiDuyet() { return nguoiDuyet; }
    public void setNguoiDuyet(Integer nguoiDuyet) { this.nguoiDuyet = nguoiDuyet; }

    public String getTenNguoiDuyet() { return tenNguoiDuyet; }
    public void setTenNguoiDuyet(String tenNguoiDuyet) { this.tenNguoiDuyet = tenNguoiDuyet; }

    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }

    public String getNhanXet() { return nhanXet; }
    public void setNhanXet(String nhanXet) { this.nhanXet = nhanXet; }

    public LocalDateTime getNgayTao() { return ngayTao; }
    public void setNgayTao(LocalDateTime ngayTao) { this.ngayTao = ngayTao; }

    public LocalDateTime getNgayDuyet() { return ngayDuyet; }
    public void setNgayDuyet(LocalDateTime ngayDuyet) { this.ngayDuyet = ngayDuyet; }
}
