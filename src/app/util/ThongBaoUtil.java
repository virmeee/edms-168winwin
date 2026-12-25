package app.util;

import java.awt.Component;
import javax.swing.JOptionPane;

public final class ThongBaoUtil {

    private ThongBaoUtil() {
    }

    public static void thongBao(Component cha, String noiDung) {
        JOptionPane.showMessageDialog(cha, noiDung, "Thông báo", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void canhBao(Component cha, String noiDung) {
        JOptionPane.showMessageDialog(cha, noiDung, "Cảnh báo", JOptionPane.WARNING_MESSAGE);
    }

    public static void loi(Component cha, String noiDung) {
        JOptionPane.showMessageDialog(cha, noiDung, "Lỗi", JOptionPane.ERROR_MESSAGE);
    }

    public static boolean xacNhan(Component cha, String cauHoi) {
        int chon = JOptionPane.showConfirmDialog(cha, cauHoi, "Xác nhận",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        return chon == JOptionPane.YES_OPTION;
    }
}
