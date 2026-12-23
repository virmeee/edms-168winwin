package com.edms.view.panels;

import com.edms.model.Approval;
import com.edms.service.ServiceFactory;
import com.edms.utils.DateTimeUtils;
import com.edms.utils.DialogUtils;
import com.edms.utils.SessionManager;
import com.edms.view.components.ActionButton;
import com.edms.view.components.PillBadgeCellRenderer;
import com.edms.view.components.RoundedPanel;
import com.edms.view.components.StyledTable;
import com.edms.view.components.VectorIcons;
import com.edms.view.dialogs.ApprovalActionDialog;
import com.edms.view.theme.AppColors;
import com.edms.view.theme.AppFonts;
import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/**
 * Phụ trách: Thành viên 5 (TV5) - Quy trình phê duyệt tài liệu.
 */
public class ApprovalPanel extends JPanel implements RefreshablePanel {

    private final JComboBox<String> statusBox = new JComboBox<>(new String[]{"Tất cả", "PENDING", "APPROVED", "REJECTED"});
    private final DefaultTableModel model;
    private final StyledTable table;
    private final JButton btnProcess;
    private List<Approval> items = List.of();

    public ApprovalPanel() {
        setLayout(new BorderLayout(0, 14));
        setBackground(AppColors.CONTENT_BG);
        setBorder(new EmptyBorder(20, 24, 20, 24));

        JPanel header = new JPanel(new GridLayout(2, 1, 0, 2));
        header.setOpaque(false);
        JLabel title = new JLabel("Quy trình phê duyệt");
        title.setFont(AppFonts.PAGE_TITLE);
        title.setForeground(AppColors.TEXT_PRIMARY);
        JLabel sub = new JLabel("Theo dõi hàng đợi chờ duyệt, lịch sử phê duyệt và lý do từ chối");
        sub.setFont(AppFonts.SUBTITLE);
        sub.setForeground(AppColors.TEXT_SECONDARY);
        header.add(title);
        header.add(sub);

        RoundedPanel bar = new RoundedPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        JLabel lbl = new JLabel("Lọc trạng thái:");
        lbl.setFont(AppFonts.BODY_BOLD);
        statusBox.setPreferredSize(new Dimension(150, 34));
        statusBox.addActionListener(e -> loadData());
        btnProcess = ActionButton.primary("Xử lý phê duyệt", VectorIcons.Type.CHECK);
        btnProcess.addActionListener(e -> processSelected());
        JButton btnRefresh = ActionButton.secondary("Làm mới", VectorIcons.Type.REFRESH);
        btnRefresh.addActionListener(e -> loadData());
        bar.add(lbl);
        bar.add(statusBox);
        bar.add(btnProcess);
        bar.add(btnRefresh);

        model = new DefaultTableModel(new String[]{"ID", "Mã tài liệu", "Tiêu đề", "Người gửi", "Người duyệt", "Trạng thái", "Ngày gửi", "Nhận xét"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new StyledTable(model);
        table.getColumnModel().getColumn(0).setPreferredWidth(45);
        table.getColumnModel().getColumn(5).setCellRenderer(new PillBadgeCellRenderer(AppColors::statusBadgeColor));

        RoundedPanel tableCard = new RoundedPanel(new BorderLayout());
        tableCard.setBorder(new EmptyBorder(10, 10, 10, 10));
        tableCard.add(StyledTable.wrap(table), BorderLayout.CENTER);

        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.setOpaque(false);
        body.add(bar, BorderLayout.NORTH);
        body.add(tableCard, BorderLayout.CENTER);

        add(header, BorderLayout.NORTH);
        add(body, BorderLayout.CENTER);
        refreshData();
    }

    @Override
    public void refreshData() {
        btnProcess.setEnabled(ServiceFactory.getInstance().permissionService.canApprove(SessionManager.getCurrentUser()));
        loadData();
    }

    private void loadData() {
        String st = (String) statusBox.getSelectedItem();
        items = ServiceFactory.getInstance().approvalService.findByStatus(st);
        model.setRowCount(0);
        for (Approval a : items) {
            String viStatus = switch (a.getStatus()) {
                case "APPROVED" -> "Đã phê duyệt";
                case "REJECTED" -> "Bị từ chối";
                default -> "Chờ phê duyệt";
            };
            model.addRow(new Object[]{
                    a.getApprovalId(), a.getDocumentCode(), a.getDocumentTitle(),
                    a.getSubmittedByName(), a.getApprovedByName(), viStatus,
                    DateTimeUtils.formatDateTime(a.getCreatedAt()), a.getComments()
            });
        }
    }

    private void processSelected() {
        int row = table.getSelectedModelRow();
        if (row < 0) {
            DialogUtils.warn(this, "Vui lòng chọn yêu cầu cần xử lý.");
            return;
        }
        Approval a = items.get(row);
        if (!"PENDING".equalsIgnoreCase(a.getStatus())) {
            DialogUtils.warn(this, "Yêu cầu này đã được xử lý rồi.");
            return;
        }
        ApprovalActionDialog dlg = new ApprovalActionDialog(SwingUtilities.getWindowAncestor(this), a);
        dlg.setVisible(true);
        if (dlg.isProcessed()) {
            loadData();
        }
    }
}
