package app.ui.dialog;

import app.model.PhongBan;
import app.model.TaiKhoan;
import app.model.VaiTro;
import app.service.TrungTamService;
import app.util.ThongBaoUtil;
import java.util.Arrays;
import java.util.List;

public class TaiKhoanDialog extends javax.swing.JDialog {

    private final TaiKhoan taiKhoanDangSua;
    private boolean daLuu = false;

    public TaiKhoanDialog(java.awt.Frame parent, boolean modal, TaiKhoan taiKhoan) {
        super(parent, modal);
        this.taiKhoanDangSua = taiKhoan;
        initComponents();
        thietLapGiaoDien(parent);
    }

    private void thietLapGiaoDien(java.awt.Frame parent) {
        setTitle(taiKhoanDangSua == null ? "Thêm tài khoản mới" : "Cập nhật tài khoản");
        getRootPane().setDefaultButton(btnLuu);

        TrungTamService tt = TrungTamService.getInstance();
        List<PhongBan> dsPb = tt.phongBanService.layTatCa();
        cboPhongBan.removeAllItems();
        cboPhongBan.addItem(null);
        for (PhongBan pb : dsPb) {
            cboPhongBan.addItem(pb);
        }

        List<VaiTro> dsVt = tt.taiKhoanService.layTatCaVaiTro();
        cboVaiTro.removeAllItems();
        for (VaiTro vt : dsVt) {
            cboVaiTro.addItem(vt);
        }

        if (taiKhoanDangSua != null) {
            txtTenDN.setText(taiKhoanDangSua.getTenDN());
            txtTenDN.setEditable(false);
            txtHoTen.setText(taiKhoanDangSua.getHoTen());
            txtEmail.setText(taiKhoanDangSua.getEmail());
            txtSoDT.setText(taiKhoanDangSua.getSoDT());
            lblMatKhau.setVisible(false);
            pwdMatKhau.setVisible(false);

            for (int i = 0; i < cboPhongBan.getItemCount(); i++) {
                PhongBan pb = cboPhongBan.getItemAt(i);
                if (pb != null && Integer.valueOf(pb.getMaPb()).equals(taiKhoanDangSua.getMaPb())) {
                    cboPhongBan.setSelectedIndex(i);
                    break;
                }
            }
            for (int i = 0; i < cboVaiTro.getItemCount(); i++) {
                VaiTro vt = cboVaiTro.getItemAt(i);
                if (vt != null && vt.getMaVaiTro() == taiKhoanDangSua.getMaVaiTro()) {
                    cboVaiTro.setSelectedIndex(i);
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
        lblTenDN = new javax.swing.JLabel();
        txtTenDN = new javax.swing.JTextField();
        lblHoTen = new javax.swing.JLabel();
        txtHoTen = new javax.swing.JTextField();
        lblEmail = new javax.swing.JLabel();
        txtEmail = new javax.swing.JTextField();
        lblSoDT = new javax.swing.JLabel();
        txtSoDT = new javax.swing.JTextField();
        lblPhongBan = new javax.swing.JLabel();
        cboPhongBan = new javax.swing.JComboBox<>();
        lblVaiTro = new javax.swing.JLabel();
        cboVaiTro = new javax.swing.JComboBox<>();
        lblMatKhau = new javax.swing.JLabel();
        pwdMatKhau = new javax.swing.JPasswordField();
        panelNut = new javax.swing.JPanel();
        btnLuu = new javax.swing.JButton();
        btnHuy = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Thông tin tài khoản");
        setResizable(false);

        panelForm.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 20, 16, 20));
        panelForm.setLayout(new java.awt.GridLayout(7, 2, 10, 8));

        lblTenDN.setText("Tên đăng nhập *:");
        panelForm.add(lblTenDN);

        txtTenDN.setColumns(20);
        panelForm.add(txtTenDN);

        lblHoTen.setText("Họ tên *:");
        panelForm.add(lblHoTen);
        panelForm.add(txtHoTen);

        lblEmail.setText("Email *:");
        panelForm.add(lblEmail);
        panelForm.add(txtEmail);

        lblSoDT.setText("Số điện thoại:");
        panelForm.add(lblSoDT);
        panelForm.add(txtSoDT);

        lblPhongBan.setText("Phòng ban:");
        panelForm.add(lblPhongBan);
        panelForm.add(cboPhongBan);

        lblVaiTro.setText("Vai trò *:");
        panelForm.add(lblVaiTro);
        panelForm.add(cboVaiTro);

        lblMatKhau.setText("Mật khẩu *:");
        panelForm.add(lblMatKhau);
        panelForm.add(pwdMatKhau);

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
        char[] matKhau = pwdMatKhau.getPassword();
        try {
            PhongBan pb = (PhongBan) cboPhongBan.getSelectedItem();
            VaiTro vt = (VaiTro) cboVaiTro.getSelectedItem();
            if (vt == null) {
                throw new IllegalArgumentException("Vui lòng chọn vai trò.");
            }
            if (taiKhoanDangSua == null) {
                TaiKhoan tk = new TaiKhoan();
                tk.setTenDN(txtTenDN.getText().trim());
                tk.setHoTen(txtHoTen.getText().trim());
                tk.setEmail(txtEmail.getText().trim());
                tk.setSoDT(txtSoDT.getText().trim());
                tk.setMaPb(pb == null ? null : pb.getMaPb());
                tk.setMaVaiTro(vt.getMaVaiTro());
                TrungTamService.getInstance().taiKhoanService.taoMoi(tk, matKhau);
            } else {
                taiKhoanDangSua.setHoTen(txtHoTen.getText().trim());
                taiKhoanDangSua.setEmail(txtEmail.getText().trim());
                taiKhoanDangSua.setSoDT(txtSoDT.getText().trim());
                taiKhoanDangSua.setMaPb(pb == null ? null : pb.getMaPb());
                taiKhoanDangSua.setMaVaiTro(vt.getMaVaiTro());
                TrungTamService.getInstance().taiKhoanService.capNhat(taiKhoanDangSua);
            }
            daLuu = true;
            dispose();
        } catch (RuntimeException ex) {
            ThongBaoUtil.loi(this, ex.getMessage());
        } finally {
            Arrays.fill(matKhau, '0');
        }
    }//GEN-LAST:event_btnLuuActionPerformed

    private void btnHuyActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHuyActionPerformed
        dispose();
    }//GEN-LAST:event_btnHuyActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnHuy;
    private javax.swing.JButton btnLuu;
    private javax.swing.JComboBox<PhongBan> cboPhongBan;
    private javax.swing.JComboBox<VaiTro> cboVaiTro;
    private javax.swing.JLabel lblEmail;
    private javax.swing.JLabel lblHoTen;
    private javax.swing.JLabel lblMatKhau;
    private javax.swing.JLabel lblPhongBan;
    private javax.swing.JLabel lblSoDT;
    private javax.swing.JLabel lblTenDN;
    private javax.swing.JLabel lblVaiTro;
    private javax.swing.JPanel panelForm;
    private javax.swing.JPanel panelNut;
    private javax.swing.JPasswordField pwdMatKhau;
    private javax.swing.JTextField txtEmail;
    private javax.swing.JTextField txtHoTen;
    private javax.swing.JTextField txtSoDT;
    private javax.swing.JTextField txtTenDN;
    // End of variables declaration//GEN-END:variables
}
