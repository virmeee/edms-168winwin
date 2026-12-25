package app.model;

public class PhanQuyen {
    private int maPq;
    private int maTl;
    private String soHieuTl;
    private String tieuDeTl;
    private int maTk;
    private String hoTenTk;
    private boolean xem;
    private boolean taiXuong;
    private boolean chinhSua;
    private boolean quanLy;

    public PhanQuyen() {
    }

    public int getMaPq() { return maPq; }
    public void setMaPq(int maPq) { this.maPq = maPq; }

    public int getMaTl() { return maTl; }
    public void setMaTl(int maTl) { this.maTl = maTl; }

    public String getSoHieuTl() { return soHieuTl; }
    public void setSoHieuTl(String soHieuTl) { this.soHieuTl = soHieuTl; }

    public String getTieuDeTl() { return tieuDeTl; }
    public void setTieuDeTl(String tieuDeTl) { this.tieuDeTl = tieuDeTl; }

    public int getMaTk() { return maTk; }
    public void setMaTk(int maTk) { this.maTk = maTk; }

    public String getHoTenTk() { return hoTenTk; }
    public void setHoTenTk(String hoTenTk) { this.hoTenTk = hoTenTk; }

    public boolean isXem() { return xem; }
    public void setXem(boolean xem) { this.xem = xem; }

    public boolean isTaiXuong() { return taiXuong; }
    public void setTaiXuong(boolean taiXuong) { this.taiXuong = taiXuong; }

    public boolean isChinhSua() { return chinhSua; }
    public void setChinhSua(boolean chinhSua) { this.chinhSua = chinhSua; }

    public boolean isQuanLy() { return quanLy; }
    public void setQuanLy(boolean quanLy) { this.quanLy = quanLy; }
}
