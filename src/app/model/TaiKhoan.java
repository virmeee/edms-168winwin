package app.model;

import java.time.LocalDateTime;

public class TaiKhoan {
    private int maTk;
    private String tenDN;
    private String salt;
    private String matKhau;
    private String hoTen;
    private String email;
    private String soDT;
    private Integer maPb;
    private String tenPb;
    private int maVaiTro;
    private String tenVaiTro;
    private String trangThai = "HOAT_DONG";
    private LocalDateTime dangNhapCuoi;

    public TaiKhoan() {
    }

    public int getMaTk() { return maTk; }
    public void setMaTk(int maTk) { this.maTk = maTk; }

    public String getTenDN() { return tenDN; }
    public void setTenDN(String tenDN) { this.tenDN = tenDN; }

    public String getSalt() { return salt; }
    public void setSalt(String salt) { this.salt = salt; }

    public String getMatKhau() { return matKhau; }
    public void setMatKhau(String matKhau) { this.matKhau = matKhau; }

    public String getHoTen() { return hoTen; }
    public void setHoTen(String hoTen) { this.hoTen = hoTen; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getSoDT() { return soDT; }
    public void setSoDT(String soDT) { this.soDT = soDT; }

    public Integer getMaPb() { return maPb; }
    public void setMaPb(Integer maPb) { this.maPb = maPb; }

    public String getTenPb() { return tenPb; }
    public void setTenPb(String tenPb) { this.tenPb = tenPb; }

    public int getMaVaiTro() { return maVaiTro; }
    public void setMaVaiTro(int maVaiTro) { this.maVaiTro = maVaiTro; }

    public String getTenVaiTro() { return tenVaiTro; }
    public void setTenVaiTro(String tenVaiTro) { this.tenVaiTro = tenVaiTro; }

    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }

    public LocalDateTime getDangNhapCuoi() { return dangNhapCuoi; }
    public void setDangNhapCuoi(LocalDateTime dangNhapCuoi) { this.dangNhapCuoi = dangNhapCuoi; }

    public boolean dangHoatDong() {
        return "HOAT_DONG".equalsIgnoreCase(trangThai);
    }

    @Override
    public String toString() {
        if (hoTen == null) {
            return tenDN == null ? "" : tenDN;
        }
        return hoTen + " (" + tenDN + ")";
    }
}
