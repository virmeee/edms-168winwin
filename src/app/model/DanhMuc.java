package app.model;

import java.time.LocalDateTime;

public class DanhMuc {
    private int maDm;
    private String tenDm;
    private Integer maDmCha;
    private String tenDmCha;
    private String moTa;
    private Integer nguoiTao;
    private String tenNguoiTao;
    private LocalDateTime ngayTao;

    public DanhMuc() {
    }

    public int getMaDm() { return maDm; }
    public void setMaDm(int maDm) { this.maDm = maDm; }

    public String getTenDm() { return tenDm; }
    public void setTenDm(String tenDm) { this.tenDm = tenDm; }

    public Integer getMaDmCha() { return maDmCha; }
    public void setMaDmCha(Integer maDmCha) { this.maDmCha = maDmCha; }

    public String getTenDmCha() { return tenDmCha; }
    public void setTenDmCha(String tenDmCha) { this.tenDmCha = tenDmCha; }

    public String getMoTa() { return moTa; }
    public void setMoTa(String moTa) { this.moTa = moTa; }

    public Integer getNguoiTao() { return nguoiTao; }
    public void setNguoiTao(Integer nguoiTao) { this.nguoiTao = nguoiTao; }

    public String getTenNguoiTao() { return tenNguoiTao; }
    public void setTenNguoiTao(String tenNguoiTao) { this.tenNguoiTao = tenNguoiTao; }

    public LocalDateTime getNgayTao() { return ngayTao; }
    public void setNgayTao(LocalDateTime ngayTao) { this.ngayTao = ngayTao; }

    @Override
    public String toString() {
        return tenDm == null ? "" : tenDm;
    }
}
