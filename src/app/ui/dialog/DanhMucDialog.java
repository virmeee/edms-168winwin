package app.ui.dialog;

import app.model.DanhMuc;
import app.service.TrungTamService;
import app.util.ThongBaoUtil;

public class DanhMucDialog extends javax.swing.JDialog {

    private final DanhMuc danhMucDangSua;
    private boolean daLuu = false;

    public DanhMucDialog(java.awt.Frame parent, boolean modal, DanhMuc danhMuc) {
        super(parent, modal);
        this.danhMucDangSua = danhMuc;
        initComponents();
        thietLapGiaoDien(parent);
    }

    private void thietLapGiaoDien(java.awt.Frame parent) {
        setTitle(danhMucDangSua == null ? "Thêm danh mục" : "Cập nhật danh mục");
        getRootPane().setDefaultButton(btnLuu);

        cboDanhMucCha.removeAllItems();
        cboDanhMucCha.addItem(null);
        for (DanhMuc dm : TrungTamService.getInstance().danhMucService.layDanhMucGoc()) {
            if (danhMucDangSua == null || dm.getMaDm() != danhMucDangSua.getMaDm()) {
                cboDanhMucCha.addItem(dm);
            }
        }

        if (danhMucDangSua != null) {
            txtTenDm.setText(danhMucDangSua.getTenDm());
            txtMoTa.setText(danhMucDangSua.getMoTa());
            for (int i = 0; i < cboDanhMucCha.getItemCount(); i++) {
                DanhMuc dm = cboDanhMucCha.getItemAt(i);
                if (dm != null && Integer.valueOf(dm.getMaDm()).equals(danhMucDangSua.getMaDmCha())) {
                    cboDanhMucCha.setSelectedIndex(i);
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
        lblTenDm = new javax.swing.JLabel();
        txtTenDm = new javax.swing.JTextField();
        lblDanhMucCha = new javax.swing.JLabel();
        cboDanhMucCha = new javax.swing.JComboBox<>();
        panelMoTa = new javax.swing.JPanel();
        lblMoTa = new javax.swing.JLabel();
        scrollMoTa = new javax.swing.JScrollPane();
        txtMoTa = new javax.swing.JTextArea();
        panelNut = new javax.swing.JPanel();
        btnLuu = new javax.swing.JButton();
        btnHuy = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Thông tin danh mục");
        setResizable(false);

        panelForm.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 20, 14, 20));
        panelForm.setLayout(new java.awt.BorderLayout(0, 10));

        panelTren.setLayout(new java.awt.GridLayout(2, 2, 10, 10));

        lblTenDm.setText("Tên danh mục *:");
        panelTren.add(lblTenDm);

        txtTenDm.setColumns(22);
        panelTren.add(txtTenDm);

        lblDanhMucCha.setText("Danh mục cha:");
        panelTren.add(lblDanhMucCha);
        panelTren.add(cboDanhMucCha);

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
            DanhMuc cha = (DanhMuc) cboDanhMucCha.getSelectedItem();
            if (danhMucDangSua == null) {
                DanhMuc dm = new DanhMuc();
                dm.setTenDm(txtTenDm.getText().trim());
                dm.setMaDmCha(cha == null ? null : cha.getMaDm());
                dm.setMoTa(txtMoTa.getText().trim());
                TrungTamService.getInstance().danhMucService.taoMoi(dm);
            } else {
                danhMucDangSua.setTenDm(txtTenDm.getText().trim());
                danhMucDangSua.setMaDmCha(cha == null ? null : cha.getMaDm());
                danhMucDangSua.setMoTa(txtMoTa.getText().trim());
                TrungTamService.getInstance().danhMucService.capNhat(danhMucDangSua);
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
    private javax.swing.JComboBox<DanhMuc> cboDanhMucCha;
    private javax.swing.JLabel lblDanhMucCha;
    private javax.swing.JLabel lblMoTa;
    private javax.swing.JLabel lblTenDm;
    private javax.swing.JPanel panelForm;
    private javax.swing.JPanel panelMoTa;
    private javax.swing.JPanel panelNut;
    private javax.swing.JPanel panelTren;
    private javax.swing.JScrollPane scrollMoTa;
    private javax.swing.JTextArea txtMoTa;
    private javax.swing.JTextField txtTenDm;
    // End of variables declaration//GEN-END:variables
}
