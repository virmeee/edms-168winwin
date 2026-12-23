package com.edms.view.panels;

import com.edms.model.ActivityLog;
import com.edms.service.ServiceFactory;
import com.edms.utils.DateTimeUtils;
import com.edms.view.components.ActionButton;
import com.edms.view.components.RoundedPanel;
import com.edms.view.components.StyledTable;
import com.edms.view.components.VectorIcons;
import com.edms.view.theme.AppColors;
import com.edms.view.theme.AppFonts;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/**
 * Phụ trách: Thành viên 5 (TV5) - Nhật ký hoạt động (chỉ đọc).
 */
public class ActivityLogPanel extends JPanel implements RefreshablePanel {

    private final JComboBox<String> actionBox = new JComboBox<>(new String[]{
            "Tất cả", "LOGIN", "LOGOUT", "CREATE_DOCUMENT", "UPDATE_DOCUMENT",
            "UPLOAD_VERSION", "DOWNLOAD", "SHARE", "SUBMIT_APPROVAL", "APPROVE", "REJECT"
    });
    private final JTextField kwField = new JTextField(18);
    private final DefaultTableModel model;

    public ActivityLogPanel() {
        setLayout(new BorderLayout(0, 14));
        setBackground(AppColors.CONTENT_BG);
        setBorder(new EmptyBorder(20, 24, 20, 24));

        JPanel header = new JPanel(new GridLayout(2, 1, 0, 2));
        header.setOpaque(false);
        JLabel title = new JLabel("Nhật ký hoạt động");
        title.setFont(AppFonts.PAGE_TITLE);
        title.setForeground(AppColors.TEXT_PRIMARY);
        JLabel sub = new JLabel("Lịch sử thao tác toàn hệ thống (chỉ đọc, không cho phép chỉnh sửa hoặc xóa)");
        sub.setFont(AppFonts.SUBTITLE);
        sub.setForeground(AppColors.TEXT_SECONDARY);
        header.add(title);
        header.add(sub);

        RoundedPanel bar = new RoundedPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        kwField.putClientProperty("JTextField.placeholderText", "Tìm theo người dùng hoặc chi tiết...");
        kwField.setPreferredSize(new Dimension(240, 34));
        actionBox.setPreferredSize(new Dimension(170, 34));
        actionBox.addActionListener(e -> refreshData());
        JButton btnSearch = ActionButton.primary("Lọc nhật ký", VectorIcons.Type.SEARCH);
        btnSearch.addActionListener(e -> refreshData());
        bar.add(kwField);
        bar.add(actionBox);
        bar.add(btnSearch);

        model = new DefaultTableModel(new String[]{"ID", "Thời gian", "Người thực hiện", "Hành động", "Đối tượng", "Chi tiết"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        StyledTable table = new StyledTable(model);
        table.getColumnModel().getColumn(0).setPreferredWidth(45);
        table.getColumnModel().getColumn(1).setPreferredWidth(130);
        table.getColumnModel().getColumn(5).setPreferredWidth(320);

        RoundedPanel card = new RoundedPanel(new BorderLayout());
        card.setBorder(new EmptyBorder(10, 10, 10, 10));
        card.add(StyledTable.wrap(table), BorderLayout.CENTER);

        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.setOpaque(false);
        body.add(bar, BorderLayout.NORTH);
        body.add(card, BorderLayout.CENTER);

        add(header, BorderLayout.NORTH);
        add(body, BorderLayout.CENTER);
        refreshData();
    }

    @Override
    public void refreshData() {
        model.setRowCount(0);
        String action = (String) actionBox.getSelectedItem();
        for (ActivityLog l : ServiceFactory.getInstance().activityLogService.search(action, kwField.getText().trim())) {
            model.addRow(new Object[]{
                    l.getLogId(),
                    DateTimeUtils.formatDateTime(l.getCreatedAt()),
                    l.getUserName(),
                    l.getAction(),
                    l.getObjectType() + (l.getObjectId() == null ? "" : " #" + l.getObjectId()),
                    l.getDetails()
            });
        }
    }
}
