package app.model;

import java.time.LocalDateTime;

public class TaiLieu {
    private int maTl;
    private String soHieu;
    private String tieuDe;
    private String moTa;
    private Integer maDm;
    private String tenDm;
    private Integer maPb;
    private String tenPb;
    private int nguoiTao;
    private String tenNguoiTao;
    private TrangThaiTaiLieu trangThai = TrangThaiTaiLieu.NHAP;
    private LocalDateTime ngayTao;
    private LocalDateTime ngayCapNhat;

    public TaiLieu() {
    }

    public int getMaTl() { return maTl; }
    public void setMaTl(int maTl) { this.maTl = maTl; }

    public String getSoHieu() { return soHieu; }
    public void setSoHieu(String soHieu) { this.soHieu = soHieu; }

    public String getTieuDe() { return tieuDe; }
    public void setTieuDe(String tieuDe) { this.tieuDe = tieuDe; }

    public String getMoTa() { return moTa; }
    public void setMoTa(String moTa) { this.moTa = moTa; }

    public Integer getMaDm() { return maDm; }
    public void setMaDm(Integer maDm) { this.maDm = maDm; }

    public String getTenDm() { return tenDm; }
    public void setTenDm(String tenDm) { this.tenDm = tenDm; }

    public Integer getMaPb() { return maPb; }
    public void setMaPb(Integer maPb) { this.maPb = maPb; }

    public String getTenPb() { return tenPb; }
    public void setTenPb(String tenPb) { this.tenPb = tenPb; }

    public int getNguoiTao() { return nguoiTao; }
    public void setNguoiTao(int nguoiTao) { this.nguoiTao = nguoiTao; }

    public String getTenNguoiTao() { return tenNguoiTao; }
    public void setTenNguoiTao(String tenNguoiTao) { this.tenNguoiTao = tenNguoiTao; }

    public TrangThaiTaiLieu getTrangThai() { return trangThai; }
    public void setTrangThai(TrangThaiTaiLieu trangThai) { this.trangThai = trangThai; }

    public LocalDateTime getNgayTao() { return ngayTao; }
    public void setNgayTao(LocalDateTime ngayTao) { this.ngayTao = ngayTao; }

    public LocalDateTime getNgayCapNhat() { return ngayCapNhat; }
    public void setNgayCapNhat(LocalDateTime ngayCapNhat) { this.ngayCapNhat = ngayCapNhat; }

    @Override
    public String toString() {
        return (soHieu == null ? "" : soHieu + " - ") + (tieuDe == null ? "" : tieuDe);
    }
}
