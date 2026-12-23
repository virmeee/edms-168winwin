package com.edms.view.panels;

import com.edms.model.Document;
import com.edms.model.DocumentPermission;
import com.edms.model.User;
import com.edms.service.ServiceFactory;
import com.edms.utils.DialogUtils;
import com.edms.view.components.ActionButton;
import com.edms.view.components.RoundedPanel;
import com.edms.view.components.StyledTable;
import com.edms.view.components.VectorIcons;
import com.edms.view.theme.AppColors;
import com.edms.view.theme.AppFonts;
import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/**
 * Phụ trách: Thành viên 1 (TV1) - Phân quyền truy cập ACL theo cặp Tài liệu – Người dùng.
 */
public class PermissionPanel extends JPanel implements RefreshablePanel {

    private final JComboBox<Document> docBox = new JComboBox<>();
    private final JComboBox<User> userBox = new JComboBox<>();
    private final JCheckBox chkView = new JCheckBox("Xem", true);
    private final JCheckBox chkDownload = new JCheckBox("Tải xuống", false);
    private final JCheckBox chkEdit = new JCheckBox("Chỉnh sửa", false);
    private final JCheckBox chkManage = new JCheckBox("Quản lý", false);
    private final DefaultTableModel model;
    private final StyledTable table;
    private List<DocumentPermission> perms = List.of();

    public PermissionPanel() {
        setLayout(new BorderLayout(0, 14));
        setBackground(AppColors.CONTENT_BG);
        setBorder(new EmptyBorder(20, 24, 20, 24));

        JPanel header = new JPanel(new GridLayout(2, 1, 0, 2));
        header.setOpaque(false);
        JLabel title = new JLabel("Phân quyền truy cập (ACL)");
        title.setFont(AppFonts.PAGE_TITLE);
        title.setForeground(AppColors.TEXT_PRIMARY);
        JLabel sub = new JLabel("Cấp hoặc thu hồi quyền Xem / Tải / Sửa / Quản lý trên từng cặp Tài liệu – Người dùng");
        sub.setFont(AppFonts.SUBTITLE);
        sub.setForeground(AppColors.TEXT_SECONDARY);
        header.add(title);
        header.add(sub);

        RoundedPanel formCard = new RoundedPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        docBox.setPreferredSize(new Dimension(240, 34));
        userBox.setPreferredSize(new Dimension(190, 34));
        JButton btnGrant = ActionButton.primary("Cấp / Cập nhật quyền", VectorIcons.Type.SHIELD);
        btnGrant.addActionListener(e -> savePermission());
        JButton btnRevoke = ActionButton.danger("Thu hồi", VectorIcons.Type.TRASH);
        btnRevoke.addActionListener(e -> revokePermission());

        formCard.add(docBox);
        formCard.add(userBox);
        formCard.add(chkView);
        formCard.add(chkDownload);
        formCard.add(chkEdit);
        formCard.add(chkManage);
        formCard.add(btnGrant);
        formCard.add(btnRevoke);

        model = new DefaultTableModel(new String[]{"ID", "Mã TL", "Tiêu đề tài liệu", "Người dùng", "Xem", "Tải", "Sửa", "Quản lý"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new StyledTable(model);
        table.getColumnModel().getColumn(0).setPreferredWidth(40);

        RoundedPanel card = new RoundedPanel(new BorderLayout());
        card.setBorder(new EmptyBorder(10, 10, 10, 10));
        card.add(StyledTable.wrap(table), BorderLayout.CENTER);

        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.setOpaque(false);
        body.add(formCard, BorderLayout.NORTH);
        body.add(card, BorderLayout.CENTER);

        add(header, BorderLayout.NORTH);
        add(body, BorderLayout.CENTER);
        refreshData();
    }

    @Override
    public void refreshData() {
        ServiceFactory sf = ServiceFactory.getInstance();
        docBox.removeAllItems();
        for (Document d : sf.documentService.findAll()) docBox.addItem(d);

        userBox.removeAllItems();
        for (User u : sf.userService.findAll()) userBox.addItem(u);

        loadPermissions();
    }

    private void loadPermissions() {
        perms = ServiceFactory.getInstance().permissionService.findAll();
        model.setRowCount(0);
        for (DocumentPermission p : perms) {
            model.addRow(new Object[]{
                    p.getPermissionId(), p.getDocumentCode(), p.getDocumentTitle(),
                    p.getUserFullName(),
                    p.isCanView() ? "✓" : "—",
                    p.isCanDownload() ? "✓" : "—",
                    p.isCanEdit() ? "✓" : "—",
                    p.isCanManage() ? "✓" : "—"
            });
        }
    }

    private void savePermission() {
        Document d = (Document) docBox.getSelectedItem();
        User u = (User) userBox.getSelectedItem();
        if (d == null || u == null) return;
        DocumentPermission p = new DocumentPermission();
        p.setDocumentId(d.getDocumentId());
        p.setUserId(u.getUserId());
        p.setCanView(chkView.isSelected());
        p.setCanDownload(chkDownload.isSelected());
        p.setCanEdit(chkEdit.isSelected());
        p.setCanManage(chkManage.isSelected());
        ServiceFactory.getInstance().permissionService.saveOrUpdate(p);
        loadPermissions();
        DialogUtils.info(this, "Đã lưu quyền cho " + u.getFullName() + " trên " + d.getDocumentCode() + "!");
    }

    private void revokePermission() {
        int row = table.getSelectedModelRow();
        if (row < 0) {
            DialogUtils.warn(this, "Vui lòng chọn dòng quyền cần thu hồi.");
            return;
        }
        DocumentPermission p = perms.get(row);
        if (DialogUtils.confirm(this, "Thu hồi quyền của " + p.getUserFullName() + " trên " + p.getDocumentCode() + "?")) {
            ServiceFactory.getInstance().permissionService.delete(p.getPermissionId());
            loadPermissions();
        }
    }
}
