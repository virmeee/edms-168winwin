package app.util;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.swing.JTable;
import javax.swing.table.TableModel;

/**
 * Xuất dữ liệu từ JTable ra tệp CSV chuẩn UTF-8 (có BOM để mở đúng tiếng Việt trong Excel).
 */
public final class XuatCsvUtil {

    private XuatCsvUtil() {
    }

    public static void xuatBang(JTable bang, Path dich) throws IOException {
        TableModel model = bang.getModel();
        try (BufferedWriter writer = Files.newBufferedWriter(dich, StandardCharsets.UTF_8)) {
            writer.write('\uFEFF'); // UTF-8 BOM cho Excel
            int soCot = model.getColumnCount();
            for (int c = 0; c < soCot; c++) {
                if (c > 0) {
                    writer.write(',');
                }
                writer.write(thoatCsv(model.getColumnName(c)));
            }
            writer.newLine();
            for (int r = 0; r < model.getRowCount(); r++) {
                for (int c = 0; c < soCot; c++) {
                    if (c > 0) {
                        writer.write(',');
                    }
                    Object val = model.getValueAt(r, c);
                    writer.write(thoatCsv(val == null ? "" : val.toString()));
                }
                writer.newLine();
            }
        }
    }

    private static String thoatCsv(String s) {
        String escaped = s.replace("\"", "\"\"");
        return "\"" + escaped + "\"";
    }
}
