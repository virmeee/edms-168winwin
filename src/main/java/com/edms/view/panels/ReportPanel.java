package com.edms.view.panels;

import com.edms.service.ReportService;
import com.edms.service.ServiceFactory;
import com.edms.utils.CsvExporter;
import com.edms.utils.DialogUtils;
import com.edms.view.components.ActionButton;
import com.edms.view.components.KpiCard;
import com.edms.view.components.RoundedPanel;
import com.edms.view.components.StyledTable;
import com.edms.view.components.VectorIcons;
import com.edms.view.theme.AppColors;
import com.edms.view.theme.AppFonts;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/**
 * Phụ trách: Thành viên 6 (TV6) - Thống kê, báo cáo và xuất CSV UTF-8 mở thẳng Excel.
 */
public class ReportPanel extends JPanel implements RefreshablePanel {

    private final JComboBox<String> reportTypeBox = new JComboBox<>(new String[]{
            "Theo danh mục", "Theo phòng ban", "Theo trạng thái", "Theo người tạo"
    });
    private final KpiCard kpiDocs = new KpiCard("Tổng tài liệu", "0", "Tất cả trạng thái", AppColors.PRIMARY, VectorIcons.Type.DOCUMENT);
    private final KpiCard kpiApproved = new KpiCard("Đã phê duyệt", "0", "Tài liệu hợp lệ", AppColors.SUCCESS, VectorIcons.Type.CHECK);
    private final KpiCard kpiPending = new KpiCard("Chờ phê duyệt", "0", "Đang trong hàng đợi", AppColors.WARNING, VectorIcons.Type.BELL);
    private final KpiCard kpiRejected = new KpiCard("Bị từ chối", "0", "Cần chỉnh sửa lại", AppColors.DANGER, VectorIcons.Type.TRASH);

    private final DefaultTableModel model;
    private Map<String, Long> currentData = Map.of();

    public ReportPanel() {
        setLayout(new BorderLayout(0, 16));
        setBackground(AppColors.CONTENT_BG);
        setBorder(new EmptyBorder(20, 24, 20, 24));

        JPanel header = new JPanel(new GridLayout(2, 1, 0, 2));
        header.setOpaque(false);
        JLabel title = new JLabel("Báo cáo & Thống kê");
        title.setFont(AppFonts.PAGE_TITLE);
        title.setForeground(AppColors.TEXT_PRIMARY);
        JLabel sub = new JLabel("Tổng hợp số liệu trực tiếp từ dữ liệu và xuất file CSV chuẩn UTF-8 cho Excel");
        sub.setFont(AppFonts.SUBTITLE);
        sub.setForeground(AppColors.TEXT_SECONDARY);
        header.add(title);
        header.add(sub);

        JPanel kpis = new JPanel(new GridLayout(1, 4, 14, 0));
        kpis.setOpaque(false);
        kpis.add(kpiDocs);
        kpis.add(kpiApproved);
        kpis.add(kpiPending);
        kpis.add(kpiRejected);

        JPanel top = new JPanel(new BorderLayout(0, 14));
        top.setOpaque(false);
        top.add(header, BorderLayout.NORTH);
        top.add(kpis, BorderLayout.CENTER);

        RoundedPanel bar = new RoundedPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        JLabel lbl = new JLabel("Loại báo cáo:");
        lbl.setFont(AppFonts.BODY_BOLD);
        reportTypeBox.setPreferredSize(new Dimension(200, 34));
        reportTypeBox.addActionListener(e -> loadTable());
        JButton btnExport = ActionButton.primary("Xuất báo cáo CSV (Excel)", VectorIcons.Type.EXPORT);
        btnExport.addActionListener(e -> exportCsv());
        bar.add(lbl);
        bar.add(reportTypeBox);
        bar.add(btnExport);

        model = new DefaultTableModel(new String[]{"Nhóm thống kê", "Số lượng tài liệu", "Tỷ lệ (%)"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        StyledTable table = new StyledTable(model);

        RoundedPanel card = new RoundedPanel(new BorderLayout());
        card.setBorder(new EmptyBorder(10, 10, 10, 10));
        card.add(StyledTable.wrap(table), BorderLayout.CENTER);

        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.setOpaque(false);
        body.add(bar, BorderLayout.NORTH);
        body.add(card, BorderLayout.CENTER);

        add(top, BorderLayout.NORTH);
        add(body, BorderLayout.CENTER);
        refreshData();
    }

    @Override
    public void refreshData() {
        ReportService.SummaryStats s = ServiceFactory.getInstance().reportService.getSummary();
        kpiDocs.setValue(String.valueOf(s.totalDocuments()));
        kpiApproved.setValue(String.valueOf(s.approvedDocuments()));
        kpiPending.setValue(String.valueOf(s.pendingDocuments()));
        kpiRejected.setValue(String.valueOf(s.rejectedDocuments()));
        loadTable();
    }

    private void loadTable() {
        ReportService rs = ServiceFactory.getInstance().reportService;
        currentData = switch (reportTypeBox.getSelectedIndex()) {
            case 1 -> rs.countByDepartment(null, null);
            case 2 -> rs.countByStatus(null, null);
            case 3 -> rs.countByCreator(null, null);
            default -> rs.countByCategory(null, null);
        };
        long total = currentData.values().stream().mapToLong(Long::longValue).sum();
        model.setRowCount(0);
        for (Map.Entry<String, Long> e : currentData.entrySet()) {
            String pct = total == 0 ? "0.0%" : String.format("%.1f%%", (e.getValue() * 100.0) / total);
            model.addRow(new Object[]{e.getKey(), e.getValue(), pct});
        }
    }

    private void exportCsv() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new java.io.File("bao_cao_edms_168winwin.csv"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                long total = currentData.values().stream().mapToLong(Long::longValue).sum();
                List<String> headers = List.of("Nhóm thống kê", "Số lượng tài liệu", "Tỷ lệ (%)");
                List<List<String>> rows = new ArrayList<>();
                for (Map.Entry<String, Long> e : currentData.entrySet()) {
                    String pct = total == 0 ? "0.0%" : String.format("%.1f%%", (e.getValue() * 100.0) / total);
                    rows.add(List.of(e.getKey(), String.valueOf(e.getValue()), pct));
                }
                CsvExporter.export(chooser.getSelectedFile().toPath(), headers, rows);
                DialogUtils.info(this, "Xuất báo cáo CSV thành công! Mở thẳng bằng Excel không lỗi tiếng Việt.");
            } catch (Exception ex) {
                DialogUtils.error(this, ex.getMessage());
            }
        }
    }
}
