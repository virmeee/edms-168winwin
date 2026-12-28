package app.ui.panel;

import app.service.BaoCaoService;
import app.service.TrungTamService;
import app.util.NgayGioUtil;
import app.util.ThongBaoUtil;
import app.util.XuatCsvUtil;
import java.awt.Font;
import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Map;
import javax.swing.JFileChooser;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

public class BaoCaoPanel extends javax.swing.JPanel implements CoTheLamMoi {

    private static final DateTimeFormatter TEN_TEP_NGAY = DateTimeFormatter.ofPattern("yyyyMMdd");

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Nhóm thống kê", "Số lượng tài liệu", "Tỷ lệ (%)"}, 0) {
        @Override
        public boolean isCellEditable(int r, int c) { return false; }
    };

    private boolean ketQuaConHieuLuc = false;

    public BaoCaoPanel() {
        initComponents();
        tblBaoCao.setModel(model);
        tblBaoCao.setRowHeight(24);
        cboTieuChi.addItem("Theo trạng thái");
        cboTieuChi.addItem("Theo danh mục");
        cboTieuChi.addItem("Theo phòng ban");
        cboTieuChi.addItem("Theo người tạo");

        // 6.2: Ghi rõ đang lọc theo ngày tạo
        lblTuNgay.setText("Ngày tạo từ (dd/MM/yyyy):");
        lblDenNgay.setText("đến ngày:");
        txtTuNgay.setToolTipText("Lọc theo ngày tạo tài liệu (dd/MM/yyyy, có thể bỏ trống)");
        txtDenNgay.setToolTipText("Lọc theo ngày tạo tài liệu (dd/MM/yyyy, có thể bỏ trống)");
        lblTong.setFont(lblTong.getFont().deriveFont(Font.BOLD));

        // 6.5: Chỉ bật Xuất CSV sau khi thống kê thành công và có dữ liệu
        btnXuatCsv.setEnabled(false);

        cboTieuChi.addActionListener(e -> danhDauBoLocDaThayDoi());
        DocumentListener ngheThayDoiNgay = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { danhDauBoLocDaThayDoi(); }

            @Override
            public void removeUpdate(DocumentEvent e) { danhDauBoLocDaThayDoi(); }

            @Override
            public void changedUpdate(DocumentEvent e) { danhDauBoLocDaThayDoi(); }
        };
        txtTuNgay.getDocument().addDocumentListener(ngheThayDoiNgay);
        txtDenNgay.getDocument().addDocumentListener(ngheThayDoiNgay);

        txtTuNgay.addActionListener(e -> lamMoiDuLieu());
        txtDenNgay.addActionListener(e -> lamMoiDuLieu());
    }

    private void danhDauBoLocDaThayDoi() {
        ketQuaConHieuLuc = false;
        btnXuatCsv.setEnabled(false);
    }

    private void xoaKetQuaCu() {
        model.setRowCount(0);
        ketQuaConHieuLuc = false;
        btnXuatCsv.setEnabled(false);
        lblTong.setText("Tổng cộng: 0 tài liệu");
    }

    @Override
    public void lamMoiDuLieu() {
        ketQuaConHieuLuc = false;
        btnXuatCsv.setEnabled(false);
        try {
            // 6.2: Kiểm tra ngày có thật (chặn 31/02/2026) và chặn ngày bắt đầu > ngày kết thúc
            LocalDate tu = BaoCaoService.docNgayHopLe(txtTuNgay.getText());
            LocalDate den = BaoCaoService.docNgayHopLe(txtDenNgay.getText());
            BaoCaoService.kiemTraKhoangNgay(tu, den);

            BaoCaoService bc = TrungTamService.lay().baoCaoService;
            Map<String, Long> data = switch (cboTieuChi.getSelectedIndex()) {
                case 1 -> bc.demTheoDanhMuc(tu, den);
                case 2 -> bc.demTheoPhongBan(tu, den);
                case 3 -> bc.demTheoNguoiTao(tu, den);
                default -> bc.demTheoTrangThai(tu, den);
            };
            BaoCaoService.ThongKeTongQuan tk = bc.layThongKeBaoCao(tu, den);

            long tong = data.values().stream().mapToLong(Long::longValue).sum();
            model.setRowCount(0);
            if (tong == 0 || data.isEmpty()) {
                lblTong.setText("Tổng cộng: 0 tài liệu  |  Ngày tạo: " + xayDungMoTaPhamVi(tu, den));
                ketQuaConHieuLuc = false;
                btnXuatCsv.setEnabled(false);
                return;
            }

            for (Map.Entry<String, Long> e : data.entrySet()) {
                double tyLe = (e.getValue() * 100.0) / tong;
                model.addRow(new Object[]{e.getKey(), e.getValue(), String.format(Locale.US, "%.1f%%", tyLe)});
            }

            lblTong.setText(String.format(Locale.US,
                    "Tổng cộng: %d tài liệu (Đã duyệt: %d | Chờ: %d | Từ chối: %d | Nháp: %d | Lưu trữ: %d)  |  Ngày tạo: %s",
                    tong, tk.daDuyet(), tk.choDuyet(), tk.tuChoi(), tk.banNhap(), tk.luuTru(),
                    xayDungMoTaPhamVi(tu, den)));
            ketQuaConHieuLuc = true;
            btnXuatCsv.setEnabled(true);
        } catch (Exception ex) {
            // 6.4 & 6.5: Xóa kết quả cũ, đưa tổng về 0 và khóa Xuất CSV khi lỗi
            xoaKetQuaCu();
            ThongBaoUtil.loi(this, "Lỗi thống kê: " + ex.getMessage());
        }
    }

    private String xayDungMoTaPhamVi(LocalDate tu, LocalDate den) {
        if (tu == null && den == null) {
            return "Toàn bộ thời gian";
        }
        String tuStr = tu == null ? "Đầu kỳ" : NgayGioUtil.dinhDangNgay(tu);
        String denStr = den == null ? "Hiện tại" : NgayGioUtil.dinhDangNgay(den);
        return tuStr + " → " + denStr;
    }

    private String taoTenTepCsvMacDinh() {
        String loai = switch (cboTieuChi.getSelectedIndex()) {
            case 1 -> "theo_danh_muc";
            case 2 -> "theo_phong_ban";
            case 3 -> "theo_nguoi_tao";
            default -> "theo_trang_thai";
        };
        return "bao_cao_" + loai + "_" + LocalDate.now().format(TEN_TEP_NGAY) + ".csv";
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        panelTren = new javax.swing.JPanel();
        lblTieuDe = new javax.swing.JLabel();
        thanhCongCu = new javax.swing.JPanel();
        lblTieuChi = new javax.swing.JLabel();
        cboTieuChi = new javax.swing.JComboBox<>();
        lblTuNgay = new javax.swing.JLabel();
        txtTuNgay = new javax.swing.JTextField();
        lblDenNgay = new javax.swing.JLabel();
        txtDenNgay = new javax.swing.JTextField();
        btnThongKe = new javax.swing.JButton();
        btnXuatCsv = new javax.swing.JButton();
        scrollBang = new javax.swing.JScrollPane();
        tblBaoCao = new javax.swing.JTable();
        lblTong = new javax.swing.JLabel();

        setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 16, 14, 16));
        setLayout(new java.awt.BorderLayout(0, 10));

        panelTren.setLayout(new java.awt.BorderLayout(0, 6));

        lblTieuDe.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblTieuDe.setText("Báo cáo & Thống kê");
        panelTren.add(lblTieuDe, java.awt.BorderLayout.NORTH);

        thanhCongCu.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 5));

        lblTieuChi.setText("Thống kê theo:");
        thanhCongCu.add(lblTieuChi);

        thanhCongCu.add(cboTieuChi);

        lblTuNgay.setText("Từ ngày (dd/MM/yyyy):");
        thanhCongCu.add(lblTuNgay);

        txtTuNgay.setColumns(9);
        thanhCongCu.add(txtTuNgay);

        lblDenNgay.setText("Đến ngày:");
        thanhCongCu.add(lblDenNgay);

        txtDenNgay.setColumns(9);
        thanhCongCu.add(txtDenNgay);

        btnThongKe.setText("Thống kê");
        btnThongKe.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnThongKeActionPerformed(evt);
            }
        });
        thanhCongCu.add(btnThongKe);

        btnXuatCsv.setText("Xuất CSV");
        btnXuatCsv.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnXuatCsvActionPerformed(evt);
            }
        });
        thanhCongCu.add(btnXuatCsv);

        panelTren.add(thanhCongCu, java.awt.BorderLayout.CENTER);

        add(panelTren, java.awt.BorderLayout.NORTH);

        scrollBang.setViewportView(tblBaoCao);

        add(scrollBang, java.awt.BorderLayout.CENTER);

        lblTong.setText("Tổng cộng: 0 tài liệu");
        add(lblTong, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents

    private void btnThongKeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnThongKeActionPerformed
        lamMoiDuLieu();
    }//GEN-LAST:event_btnThongKeActionPerformed

    private void btnXuatCsvActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnXuatCsvActionPerformed
        if (!ketQuaConHieuLuc || model.getRowCount() == 0) {
            btnXuatCsv.setEnabled(false);
            ThongBaoUtil.loi(this, "Chưa có kết quả thống kê hợp lệ để xuất CSV. Vui lòng bấm Thống kê trước.");
            return;
        }
        try {
            TrungTamService.lay().baoCaoService.kiemTraQuyenXemBaoCao();
        } catch (Exception ex) {
            btnXuatCsv.setEnabled(false);
            ThongBaoUtil.loi(this, ex.getMessage());
            return;
        }

        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File(taoTenTepCsvMacDinh()));
        if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                File dich = fc.getSelectedFile();
                if (!dich.getName().toLowerCase(Locale.ROOT).endsWith(".csv")) {
                    dich = new File(dich.getParentFile(), dich.getName() + ".csv");
                }
                XuatCsvUtil.xuatBang(tblBaoCao, dich.toPath());
                try {
                    TrungTamService.lay().nhatKyService.ghi(
                            "XUAT_BAO_CAO", "BAO_CAO", null,
                            "Xuất báo cáo CSV (" + cboTieuChi.getSelectedItem() + "): " + dich.getName());
                } catch (Exception ignored) {
                    // Không làm ảnh hưởng kết quả tệp CSV đã xuất thành công
                }
                ThongBaoUtil.thongBao(this, "Đã xuất báo cáo CSV thành công:\n" + dich.getAbsolutePath());
            } catch (Exception ex) {
                ThongBaoUtil.loi(this, "Lỗi xuất CSV: " + ex.getMessage());
            }
        }
    }//GEN-LAST:event_btnXuatCsvActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnThongKe;
    private javax.swing.JButton btnXuatCsv;
    private javax.swing.JComboBox<String> cboTieuChi;
    private javax.swing.JLabel lblDenNgay;
    private javax.swing.JLabel lblTieuChi;
    private javax.swing.JLabel lblTieuDe;
    private javax.swing.JLabel lblTong;
    private javax.swing.JLabel lblTuNgay;
    private javax.swing.JPanel panelTren;
    private javax.swing.JScrollPane scrollBang;
    private javax.swing.JTable tblBaoCao;
    private javax.swing.JPanel thanhCongCu;
    private javax.swing.JTextField txtDenNgay;
    private javax.swing.JTextField txtTuNgay;
    // End of variables declaration//GEN-END:variables
}
