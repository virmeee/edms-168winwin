package com.edms.view.panels;

import com.edms.model.Document;
import com.edms.service.ReportService;
import com.edms.service.ServiceFactory;
import com.edms.utils.DateTimeUtils;
import com.edms.view.components.KpiCard;
import com.edms.view.components.PillBadgeCellRenderer;
import com.edms.view.components.RoundedPanel;
import com.edms.view.components.StyledTable;
import com.edms.view.components.VectorIcons;
import com.edms.view.theme.AppColors;
import com.edms.view.theme.AppFonts;
import java.awt.*;
import java.util.List;
import java.util.Map;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/**
 * Phụ trách: Thành viên 6 (TV6) - Màn hình Tổng quan (Dashboard).
 */
public class DashboardPanel extends JPanel implements RefreshablePanel {

    private final KpiCard kpiTotalDocs = new KpiCard("Tổng tài liệu", "0", "Toàn hệ thống", AppColors.PRIMARY, VectorIcons.Type.DOCUMENT);
    private final KpiCard kpiApproved = new KpiCard("Đã phê duyệt", "0", "Sẵn sàng tra cứu", AppColors.SUCCESS, VectorIcons.Type.CHECK);
    private final KpiCard kpiPending = new KpiCard("Chờ phê duyệt", "0", "Cần xử lý sớm", AppColors.WARNING, VectorIcons.Type.BELL);
    private final KpiCard kpiUsers = new KpiCard("Người dùng", "0", "Tài khoản trên hệ thống", AppColors.PURPLE, VectorIcons.Type.USERS);

    private final DefaultTableModel recentModel;
    private final DefaultTableModel categoryStatsModel;

    public DashboardPanel() {
        setLayout(new BorderLayout(0, 18));
        setBackground(AppColors.CONTENT_BG);
        setBorder(new EmptyBorder(22, 24, 22, 24));

        // Title
        JPanel header = new JPanel(new GridLayout(2, 1, 0, 2));
        header.setOpaque(false);
        JLabel title = new JLabel("Tổng quan hệ thống");
        title.setFont(AppFonts.PAGE_TITLE);
        title.setForeground(AppColors.TEXT_PRIMARY);
        JLabel sub = new JLabel("Theo dõi nhanh tình hình lưu trữ, phê duyệt và hoạt động tài liệu");
        sub.setFont(AppFonts.SUBTITLE);
        sub.setForeground(AppColors.TEXT_SECONDARY);
        header.add(title);
        header.add(sub);

        // KPI row
        JPanel kpiGrid = new JPanel(new GridLayout(1, 4, 14, 0));
        kpiGrid.setOpaque(false);
        kpiGrid.add(kpiTotalDocs);
        kpiGrid.add(kpiApproved);
        kpiGrid.add(kpiPending);
        kpiGrid.add(kpiUsers);

        JPanel topWrap = new JPanel(new BorderLayout(0, 16));
        topWrap.setOpaque(false);
        topWrap.add(header, BorderLayout.NORTH);
        topWrap.add(kpiGrid, BorderLayout.CENTER);

        // Tables area
        RoundedPanel recentCard = new RoundedPanel(new BorderLayout(0, 10));
        recentCard.setBorder(new EmptyBorder(16, 18, 16, 18));
        JLabel recentTitle = new JLabel("Tài liệu cập nhật gần đây");
        recentTitle.setFont(AppFonts.SECTION_TITLE);
        recentTitle.setForeground(AppColors.TEXT_PRIMARY);
        recentModel = new DefaultTableModel(new String[]{"Mã", "Tiêu đề", "Danh mục", "Trạng thái", "Ngày cập nhật"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        StyledTable recentTable = new StyledTable(recentModel);
        recentTable.getColumnModel().getColumn(2).setCellRenderer(new PillBadgeCellRenderer(AppColors::categoryBadgeColor));
        recentTable.getColumnModel().getColumn(3).setCellRenderer(new PillBadgeCellRenderer(AppColors::statusBadgeColor));
        recentTable.getColumnModel().getColumn(0).setPreferredWidth(95);
        recentTable.getColumnModel().getColumn(1).setPreferredWidth(240);
        recentCard.add(recentTitle, BorderLayout.NORTH);
        recentCard.add(StyledTable.wrap(recentTable), BorderLayout.CENTER);

        RoundedPanel catCard = new RoundedPanel(new BorderLayout(0, 10));
        catCard.setPreferredSize(new Dimension(300, 0));
        catCard.setBorder(new EmptyBorder(16, 18, 16, 18));
        JLabel catTitle = new JLabel("Phân bổ theo danh mục");
        catTitle.setFont(AppFonts.SECTION_TITLE);
        catTitle.setForeground(AppColors.TEXT_PRIMARY);
        categoryStatsModel = new DefaultTableModel(new String[]{"Danh mục", "Số lượng"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        StyledTable catTable = new StyledTable(categoryStatsModel);
        catTable.getColumnModel().getColumn(1).setPreferredWidth(70);
        catCard.add(catTitle, BorderLayout.NORTH);
        catCard.add(StyledTable.wrap(catTable), BorderLayout.CENTER);

        JPanel center = new JPanel(new BorderLayout(16, 0));
        center.setOpaque(false);
        center.add(recentCard, BorderLayout.CENTER);
        center.add(catCard, BorderLayout.EAST);

        add(topWrap, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);
        refreshData();
    }

    @Override
    public void refreshData() {
        ServiceFactory sf = ServiceFactory.getInstance();
        ReportService.SummaryStats s = sf.reportService.getSummary();
        kpiTotalDocs.setValue(String.valueOf(s.totalDocuments()));
        kpiApproved.setValue(String.valueOf(s.approvedDocuments()));
        kpiPending.setValue(String.valueOf(s.pendingDocuments()));
        kpiUsers.setValue(String.valueOf(s.totalUsers()));

        recentModel.setRowCount(0);
        List<Document> docs = sf.documentService.findVisibleDocuments();
        for (int i = 0; i < Math.min(8, docs.size()); i++) {
            Document d = docs.get(i);
            recentModel.addRow(new Object[]{
                    d.getDocumentCode(),
                    d.getTitle(),
                    d.getCategoryName(),
                    d.getStatus().getDisplayName(),
                    DateTimeUtils.formatDate(d.getUpdatedAt())
            });
        }

        categoryStatsModel.setRowCount(0);
        for (Map.Entry<String, Long> e : sf.reportService.countByCategory(null, null).entrySet()) {
            categoryStatsModel.addRow(new Object[]{e.getKey(), e.getValue()});
        }
    }
}
