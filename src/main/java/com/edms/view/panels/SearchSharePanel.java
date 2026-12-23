package com.edms.view.panels;

import com.edms.model.Category;
import com.edms.model.Department;
import com.edms.model.Document;
import com.edms.model.DocumentShare;
import com.edms.model.DocumentStatus;
import com.edms.service.ServiceFactory;
import com.edms.utils.DateTimeUtils;
import com.edms.utils.DialogUtils;
import com.edms.view.components.ActionButton;
import com.edms.view.components.PillBadgeCellRenderer;
import com.edms.view.components.RoundedPanel;
import com.edms.view.components.StyledTable;
import com.edms.view.components.VectorIcons;
import com.edms.view.dialogs.DocumentDetailDialog;
import com.edms.view.dialogs.ShareDocumentDialog;
import com.edms.view.theme.AppColors;
import com.edms.view.theme.AppFonts;
import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/**
 * Phụ trách: Thành viên 4 (TV4) - Tìm kiếm nâng cao đa điều kiện & Chia sẻ tài liệu.
 */
public class SearchSharePanel extends JPanel implements RefreshablePanel {

    private final JTextField kwField = new JTextField(18);
    private final JComboBox<Object> catBox = new JComboBox<>();
    private final JComboBox<Object> deptBox = new JComboBox<>();
    private final JComboBox<Object> statusBox = new JComboBox<>();
    private final DefaultTableModel searchModel;
    private final StyledTable searchTable;
    private List<Document> searchResults = List.of();

    private final DefaultTableModel shareModel;
    private final StyledTable shareTable;
    private List<DocumentShare> shareList = List.of();

    public SearchSharePanel() {
        setLayout(new BorderLayout(0, 14));
        setBackground(AppColors.CONTENT_BG);
        setBorder(new EmptyBorder(20, 24, 20, 24));

        JPanel header = new JPanel(new GridLayout(2, 1, 0, 2));
        header.setOpaque(false);
        JLabel title = new JLabel("Tìm kiếm & Chia sẻ tài liệu");
        title.setFont(AppFonts.PAGE_TITLE);
        title.setForeground(AppColors.TEXT_PRIMARY);
        JLabel sub = new JLabel("Tra cứu nâng cao nhiều điều kiện, sắp xếp cột và quản lý tài liệu chia sẻ");
        sub.setFont(AppFonts.SUBTITLE);
        sub.setForeground(AppColors.TEXT_SECONDARY);
        header.add(title);
        header.add(sub);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(AppFonts.BODY_BOLD);

        // Tab 1: Tìm kiếm nâng cao
        searchModel = new DefaultTableModel(new String[]{"Mã", "Tiêu đề", "Danh mục", "Phòng ban", "Trạng thái", "Người tạo", "Ngày tạo"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        searchTable = new StyledTable(searchModel);
        searchTable.getColumnModel().getColumn(2).setCellRenderer(new PillBadgeCellRenderer(AppColors::categoryBadgeColor));
        searchTable.getColumnModel().getColumn(4).setCellRenderer(new PillBadgeCellRenderer(AppColors::statusBadgeColor));
        tabs.addTab("Tìm kiếm nâng cao", buildSearchTab());

        // Tab 2: Chia sẻ tài liệu
        shareModel = new DefaultTableModel(new String[]{"Mã tài liệu", "Tên tài liệu", "Người chia sẻ", "Người nhận", "Ngày chia sẻ", "Hết hạn", "Trạng thái"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        shareTable = new StyledTable(shareModel);
        tabs.addTab("Quản lý chia sẻ", buildShareTab());

        add(header, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
        refreshData();
    }

    public void applyQuickSearch(String keyword) {
        kwField.setText(keyword == null ? "" : keyword);
        runSearch();
    }

    private JPanel buildSearchTab() {
        JPanel p = new JPanel(new BorderLayout(0, 12));
        p.setBackground(AppColors.CONTENT_BG);
        p.setBorder(new EmptyBorder(12, 0, 0, 0));

        RoundedPanel filterCard = new RoundedPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        kwField.putClientProperty("JTextField.placeholderText", "Từ khóa...");
        kwField.setPreferredSize(new Dimension(210, 34));
        catBox.setPreferredSize(new Dimension(170, 34));
        deptBox.setPreferredSize(new Dimension(160, 34));
        statusBox.setPreferredSize(new Dimension(155, 34));

        JButton btnSearch = ActionButton.primary("Tìm kiếm", VectorIcons.Type.SEARCH);
        btnSearch.addActionListener(e -> runSearch());
        JButton btnReset = ActionButton.secondary("Đặt lại", VectorIcons.Type.REFRESH);
        btnReset.addActionListener(e -> {
            kwField.setText("");
            catBox.setSelectedIndex(0);
            deptBox.setSelectedIndex(0);
            statusBox.setSelectedIndex(0);
            runSearch();
        });
        JButton btnView = ActionButton.secondary("Xem chi tiết", VectorIcons.Type.EYE);
        btnView.addActionListener(e -> {
            int row = searchTable.getSelectedModelRow();
            if (row < 0) {
                DialogUtils.warn(this, "Vui lòng chọn một tài liệu.");
                return;
            }
            new DocumentDetailDialog(SwingUtilities.getWindowAncestor(this), searchResults.get(row)).setVisible(true);
        });

        filterCard.add(kwField);
        filterCard.add(catBox);
        filterCard.add(deptBox);
        filterCard.add(statusBox);
        filterCard.add(btnSearch);
        filterCard.add(btnReset);
        filterCard.add(btnView);

        RoundedPanel tableCard = new RoundedPanel(new BorderLayout());
        tableCard.setBorder(new EmptyBorder(10, 10, 10, 10));
        tableCard.add(StyledTable.wrap(searchTable), BorderLayout.CENTER);

        p.add(filterCard, BorderLayout.NORTH);
        p.add(tableCard, BorderLayout.CENTER);
        return p;
    }

    private JPanel buildShareTab() {
        JPanel p = new JPanel(new BorderLayout(0, 12));
        p.setBackground(AppColors.CONTENT_BG);
        p.setBorder(new EmptyBorder(12, 0, 0, 0));

        RoundedPanel bar = new RoundedPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        JButton btnAdd = ActionButton.primary("Chia sẻ tài liệu", VectorIcons.Type.SHARE);
        btnAdd.addActionListener(e -> {
            ShareDocumentDialog dlg = new ShareDocumentDialog(SwingUtilities.getWindowAncestor(this), null);
            dlg.setVisible(true);
            if (dlg.isShared()) {
                loadShares();
            }
        });
        JButton btnRevoke = ActionButton.danger("Thu hồi chia sẻ", VectorIcons.Type.TRASH);
        btnRevoke.addActionListener(e -> revokeShare());
        bar.add(btnAdd);
        bar.add(btnRevoke);

        RoundedPanel tableCard = new RoundedPanel(new BorderLayout());
        tableCard.setBorder(new EmptyBorder(10, 10, 10, 10));
        tableCard.add(StyledTable.wrap(shareTable), BorderLayout.CENTER);

        p.add(bar, BorderLayout.NORTH);
        p.add(tableCard, BorderLayout.CENTER);
        return p;
    }

    @Override
    public void refreshData() {
        ServiceFactory sf = ServiceFactory.getInstance();
        catBox.removeAllItems();
        catBox.addItem("Tất cả danh mục");
        for (Category c : sf.categoryService.findAll()) catBox.addItem(c);

        deptBox.removeAllItems();
        deptBox.addItem("Tất cả phòng ban");
        for (Department d : sf.departmentService.findAll()) deptBox.addItem(d);

        statusBox.removeAllItems();
        statusBox.addItem("Tất cả trạng thái");
        for (DocumentStatus s : DocumentStatus.values()) statusBox.addItem(s);

        runSearch();
        loadShares();
    }

    private void runSearch() {
        Integer catId = (catBox.getSelectedItem() instanceof Category c) ? c.getCategoryId() : null;
        Integer deptId = (deptBox.getSelectedItem() instanceof Department d) ? d.getDepartmentId() : null;
        DocumentStatus st = (statusBox.getSelectedItem() instanceof DocumentStatus s) ? s : null;
        searchResults = ServiceFactory.getInstance().documentService.search(
                kwField.getText().trim(), catId, deptId, st, null, null);
        searchModel.setRowCount(0);
        for (Document d : searchResults) {
            searchModel.addRow(new Object[]{
                    d.getDocumentCode(), d.getTitle(), d.getCategoryName(), d.getDepartmentName(),
                    d.getStatus().getDisplayName(), d.getCreatedByName(), DateTimeUtils.formatDate(d.getCreatedAt())
            });
        }
    }

    private void loadShares() {
        shareList = ServiceFactory.getInstance().shareService.findAll();
        shareModel.setRowCount(0);
        for (DocumentShare s : shareList) {
            shareModel.addRow(new Object[]{
                    s.getDocumentCode(), s.getDocumentTitle(), s.getSharedByName(), s.getSharedWithName(),
                    DateTimeUtils.formatDateTime(s.getCreatedAt()),
                    s.getExpiresAt() == null ? "Không giới hạn" : DateTimeUtils.formatDate(s.getExpiresAt()),
                    s.isExpired() ? "Đã hết hạn" : "Đang hiệu lực"
            });
        }
    }

    private void revokeShare() {
        int row = shareTable.getSelectedModelRow();
        if (row < 0) {
            DialogUtils.warn(this, "Vui lòng chọn lượt chia sẻ cần thu hồi.");
            return;
        }
        DocumentShare s = shareList.get(row);
        if (DialogUtils.confirm(this, "Thu hồi chia sẻ tài liệu " + s.getDocumentCode() + " của " + s.getSharedWithName() + "?")) {
            ServiceFactory.getInstance().shareService.revoke(s.getShareId());
            loadShares();
        }
    }
}
