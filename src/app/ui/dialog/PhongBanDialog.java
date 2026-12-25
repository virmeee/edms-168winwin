package app.ui.dialog;

import app.model.PhongBan;
import app.model.TaiKhoan;
import app.service.TrungTamService;
import app.util.ThongBaoUtil;

public class PhongBanDialog extends javax.swing.JDialog {

    private final PhongBan phongBanDangSua;
    private boolean daLuu = false;

    public PhongBanDialog(java.awt.Frame parent, boolean modal, PhongBan phongBan) {
        super(parent, modal);
        this.phongBanDangSua = phongBan;
        initComponents();
        thietLapGiaoDien(parent);
    }

    private void thietLapGiaoDien(java.awt.Frame parent) {
        setTitle(phongBanDangSua == null ? "Thêm phòng ban" : "Cập nhật phòng ban");
        getRootPane().setDefaultButton(btnLuu);

        cboTruongPhong.removeAllItems();
        cboTruongPhong.addItem(null);
        for (TaiKhoan tk : TrungTamService.getInstance().taiKhoanService.layTatCa()) {
            cboTruongPhong.addItem(tk);
        }

        if (phongBanDangSua != null) {
            txtTenPb.setText(phongBanDangSua.getTenPb());
            txtMoTa.setText(phongBanDangSua.getMoTa());
            for (int i = 0; i < cboTruongPhong.getItemCount(); i++) {
                TaiKhoan tk = cboTruongPhong.getItemAt(i);
                if (tk != null && Integer.valueOf(tk.getMaTk()).equals(phongBanDangSua.getMaTruongPhong())) {
                    cboTruongPhong.setSelectedIndex(i);
                    break;
                }
            }
        }
        pack();
        setLocationRelativeTo(parent);
    }

    public boolean isDaLuu() {
        return daLuu;
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        panelForm = new javax.swing.JPanel();
        panelTren = new javax.swing.JPanel();
        lblTenPb = new javax.swing.JLabel();
        txtTenPb = new javax.swing.JTextField();
        lblTruongPhong = new javax.swing.JLabel();
        cboTruongPhong = new javax.swing.JComboBox<>();
        panelMoTa = new javax.swing.JPanel();
        lblMoTa = new javax.swing.JLabel();
        scrollMoTa = new javax.swing.JScrollPane();
        txtMoTa = new javax.swing.JTextArea();
        panelNut = new javax.swing.JPanel();
        btnLuu = new javax.swing.JButton();
        btnHuy = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Thông tin phòng ban");
        setResizable(false);

        panelForm.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 20, 14, 20));
        panelForm.setLayout(new java.awt.BorderLayout(0, 10));

        panelTren.setLayout(new java.awt.GridLayout(2, 2, 10, 10));

        lblTenPb.setText("Tên phòng ban *:");
        panelTren.add(lblTenPb);

        txtTenPb.setColumns(22);
        panelTren.add(txtTenPb);

        lblTruongPhong.setText("Người phụ trách:");
        panelTren.add(lblTruongPhong);
        panelTren.add(cboTruongPhong);

        panelForm.add(panelTren, java.awt.BorderLayout.NORTH);

        panelMoTa.setLayout(new java.awt.BorderLayout(0, 6));

        lblMoTa.setText("Mô tả:");
        panelMoTa.add(lblMoTa, java.awt.BorderLayout.NORTH);

        txtMoTa.setColumns(20);
        txtMoTa.setLineWrap(true);
        txtMoTa.setRows(4);
        txtMoTa.setWrapStyleWord(true);
        scrollMoTa.setViewportView(txtMoTa);

        panelMoTa.add(scrollMoTa, java.awt.BorderLayout.CENTER);

        panelForm.add(panelMoTa, java.awt.BorderLayout.CENTER);

        getContentPane().add(panelForm, java.awt.BorderLayout.CENTER);

        panelNut.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 12, 12, 12));
        panelNut.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 8, 0));

        btnLuu.setText("Lưu");
        btnLuu.addActionListener(this::btnLuuActionPerformed);
        panelNut.add(btnLuu);

        btnHuy.setText("Hủy");
        btnHuy.addActionListener(this::btnHuyActionPerformed);
        panelNut.add(btnHuy);

        getContentPane().add(panelNut, java.awt.BorderLayout.SOUTH);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnLuuActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLuuActionPerformed
        try {
            TaiKhoan tp = (TaiKhoan) cboTruongPhong.getSelectedItem();
            if (phongBanDangSua == null) {
                PhongBan pb = new PhongBan();
                pb.setTenPb(txtTenPb.getText().trim());
                pb.setMaTruongPhong(tp == null ? null : tp.getMaTk());
                pb.setMoTa(txtMoTa.getText().trim());
                TrungTamService.getInstance().phongBanService.taoMoi(pb);
            } else {
                phongBanDangSua.setTenPb(txtTenPb.getText().trim());
                phongBanDangSua.setMaTruongPhong(tp == null ? null : tp.getMaTk());
                phongBanDangSua.setMoTa(txtMoTa.getText().trim());
                TrungTamService.getInstance().phongBanService.capNhat(phongBanDangSua);
            }
            daLuu = true;
            dispose();
        } catch (RuntimeException ex) {
            ThongBaoUtil.loi(this, ex.getMessage());
        }
    }//GEN-LAST:event_btnLuuActionPerformed

    private void btnHuyActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHuyActionPerformed
        dispose();
    }//GEN-LAST:event_btnHuyActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnHuy;
    private javax.swing.JButton btnLuu;
    private javax.swing.JComboBox<TaiKhoan> cboTruongPhong;
    private javax.swing.JLabel lblMoTa;
    private javax.swing.JLabel lblTenPb;
    private javax.swing.JLabel lblTruongPhong;
    private javax.swing.JPanel panelForm;
    private javax.swing.JPanel panelMoTa;
    private javax.swing.JPanel panelNut;
    private javax.swing.JPanel panelTren;
    private javax.swing.JScrollPane scrollMoTa;
    private javax.swing.JTextArea txtMoTa;
    private javax.swing.JTextField txtTenPb;
    // End of variables declaration//GEN-END:variables
}
