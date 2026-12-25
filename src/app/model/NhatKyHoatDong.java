package app.model;

import java.time.LocalDateTime;

public class NhatKyHoatDong {
    private int maNk;
    private Integer maTk;
    private String hoTenTk;
    private String hanhDong;
    private String loaiDoiTuong;
    private Integer maDoiTuong;
    private String chiTiet;
    private LocalDateTime ngayTao;

    public NhatKyHoatDong() {
    }

    public int getMaNk() { return maNk; }
    public void setMaNk(int maNk) { this.maNk = maNk; }

    public Integer getMaTk() { return maTk; }
    public void setMaTk(Integer maTk) { this.maTk = maTk; }

    public String getHoTenTk() { return hoTenTk; }
    public void setHoTenTk(String hoTenTk) { this.hoTenTk = hoTenTk; }

    public String getHanhDong() { return hanhDong; }
    public void setHanhDong(String hanhDong) { this.hanhDong = hanhDong; }

    public String getLoaiDoiTuong() { return loaiDoiTuong; }
    public void setLoaiDoiTuong(String loaiDoiTuong) { this.loaiDoiTuong = loaiDoiTuong; }

    public Integer getMaDoiTuong() { return maDoiTuong; }
    public void setMaDoiTuong(Integer maDoiTuong) { this.maDoiTuong = maDoiTuong; }

    public String getChiTiet() { return chiTiet; }
    public void setChiTiet(String chiTiet) { this.chiTiet = chiTiet; }

    public LocalDateTime getNgayTao() { return ngayTao; }
    public void setNgayTao(LocalDateTime ngayTao) { this.ngayTao = ngayTao; }
}
