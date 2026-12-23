package com.edms.view.panels;

import com.edms.model.Category;
import com.edms.model.Department;
import com.edms.model.Document;
import com.edms.model.DocumentShare;
import com.edms.model.DocumentStatus;
import com.edms.service.ServiceFactory;
import com.edms.utils.DateTimeUtils;
import com.edms.utils.DialogUtils;
import com.edms.view.components.VectorIcons;
import com.edms.view.dialogs.DocumentDetailDialog;
import com.edms.view.dialogs.ShareDocumentDialog;
import com.edms.view.theme.AppColors;
import com.edms.view.theme.UiStyler;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

/**
 * Phụ trách: Thành viên 4 (TV4) - Tìm kiếm nâng cao đa điều kiện & Chia sẻ tài liệu.
 * Đã chuyển sang NetBeans GUI Builder (.java + .form).
 */
public class SearchSharePanel extends javax.swing.JPanel implements RefreshablePanel {

    private List<Document> searchResults = List.of();
    private List<DocumentShare> shareList = List.of();

    public SearchSharePanel() {
        initComponents();
        setupUi();
        refreshData();
    }

    private void setupUi() {
        filterCard.setBorder(BorderFactory.createLineBorder(AppColors.BORDER, 1, true));
        shareToolbar.setBorder(BorderFactory.createLineBorder(AppColors.BORDER, 1, true));
        searchTableCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppColors.BORDER, 1, true),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        shareTableCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppColors.BORDER, 1, true),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        UiStyler.styleTextField(kwField, "Từ khóa...", VectorIcons.Type.SEARCH);
        UiStyler.stylePrimaryButton(btnSearch, VectorIcons.Type.SEARCH);
        UiStyler.styleSecondaryButton(btnReset, VectorIcons.Type.REFRESH);
        UiStyler.styleSecondaryButton(btnView, VectorIcons.Type.EYE);
        UiStyler.stylePrimaryButton(btnAddShare, VectorIcons.Type.SHARE);
        UiStyler.styleDangerButton(btnRevokeShare, VectorIcons.Type.TRASH);

        UiStyler.styleTable(searchTable);
        UiStyler.setCategoryBadgeColumn(searchTable, 2);
        UiStyler.setStatusBadgeColumn(searchTable, 4);
        UiStyler.styleTable(shareTable);
    }

    public void applyQuickSearch(String keyword) {
        kwField.setText(keyword == null ? "" : keyword);
        runSearch();
    }

    @Override
    public void refreshData() {
        ServiceFactory sf = ServiceFactory.getInstance();
        catBox.removeAllItems();
        catBox.addItem("Tất cả danh mục");
        for (Category c : sf.categoryService.findAll()) {
            catBox.addItem(c);
        }

        deptBox.removeAllItems();
        deptBox.addItem("Tất cả phòng ban");
        for (Department d : sf.departmentService.findAll()) {
            deptBox.addItem(d);
        }

        statusBox.removeAllItems();
        statusBox.addItem("Tất cả trạng thái");
        for (DocumentStatus s : DocumentStatus.values()) {
            statusBox.addItem(s);
        }

        runSearch();
        loadShares();
    }

    private void runSearch() {
        Integer catId = (catBox.getSelectedItem() instanceof Category c) ? c.getCategoryId() : null;
        Integer deptId = (deptBox.getSelectedItem() instanceof Department d) ? d.getDepartmentId() : null;
        DocumentStatus st = (statusBox.getSelectedItem() instanceof DocumentStatus s) ? s : null;
        searchResults = ServiceFactory.getInstance().documentService.search(
                kwField.getText().trim(), catId, deptId, st, null, null);
        DefaultTableModel model = (DefaultTableModel) searchTable.getModel();
        model.setRowCount(0);
        for (Document d : searchResults) {
            model.addRow(new Object[]{
                    d.getDocumentCode(), d.getTitle(), d.getCategoryName(), d.getDepartmentName(),
                    d.getStatus().getDisplayName(), d.getCreatedByName(), DateTimeUtils.formatDate(d.getCreatedAt())
            });
        }
    }

    private void loadShares() {
        shareList = ServiceFactory.getInstance().shareService.findAll();
        DefaultTableModel model = (DefaultTableModel) shareTable.getModel();
        model.setRowCount(0);
        for (DocumentShare s : shareList) {
            model.addRow(new Object[]{
                    s.getDocumentCode(), s.getDocumentTitle(), s.getSharedByName(), s.getSharedWithName(),
                    DateTimeUtils.formatDateTime(s.getCreatedAt()),
                    s.getExpiresAt() == null ? "Không giới hạn" : DateTimeUtils.formatDate(s.getExpiresAt()),
                    s.isExpired() ? "Đã hết hạn" : "Đang hiệu lực"
            });
        }
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        headerPanel = new javax.swing.JPanel();
        lblTitle = new javax.swing.JLabel();
        lblSub = new javax.swing.JLabel();
        tabs = new javax.swing.JTabbedPane();
        searchTab = new javax.swing.JPanel();
        filterCard = new javax.swing.JPanel();
        kwField = new javax.swing.JTextField();
        catBox = new javax.swing.JComboBox<>();
        deptBox = new javax.swing.JComboBox<>();
        statusBox = new javax.swing.JComboBox<>();
        btnSearch = new javax.swing.JButton();
        btnReset = new javax.swing.JButton();
        btnView = new javax.swing.JButton();
        searchTableCard = new javax.swing.JPanel();
        searchScroll = new javax.swing.JScrollPane();
        searchTable = new javax.swing.JTable();
        shareTab = new javax.swing.JPanel();
        shareToolbar = new javax.swing.JPanel();
        btnAddShare = new javax.swing.JButton();
        btnRevokeShare = new javax.swing.JButton();
        shareTableCard = new javax.swing.JPanel();
        shareScroll = new javax.swing.JScrollPane();
        shareTable = new javax.swing.JTable();

        setBackground(new java.awt.Color(244, 246, 250));
        setBorder(javax.swing.BorderFactory.createEmptyBorder(20, 24, 20, 24));
        setLayout(new java.awt.BorderLayout(0, 14));

        headerPanel.setOpaque(false);
        headerPanel.setLayout(new java.awt.GridLayout(2, 1, 0, 2));

        lblTitle.setFont(new java.awt.Font("Segoe UI", 1, 22)); // NOI18N
        lblTitle.setForeground(new java.awt.Color(15, 23, 42));
        lblTitle.setText("Tìm kiếm & Chia sẻ tài liệu");
        headerPanel.add(lblTitle);

        lblSub.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblSub.setForeground(new java.awt.Color(71, 85, 105));
        lblSub.setText("Tra cứu nâng cao nhiều điều kiện, sắp xếp cột và quản lý tài liệu chia sẻ");
        headerPanel.add(lblSub);

        add(headerPanel, java.awt.BorderLayout.NORTH);

        tabs.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N

        searchTab.setBackground(new java.awt.Color(244, 246, 250));
        searchTab.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 0, 0, 0));
        searchTab.setLayout(new java.awt.BorderLayout(0, 12));

        filterCard.setBackground(new java.awt.Color(255, 255, 255));
        filterCard.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 10));

        kwField.setPreferredSize(new java.awt.Dimension(200, 34));
        filterCard.add(kwField);

        catBox.setPreferredSize(new java.awt.Dimension(165, 34));
        filterCard.add(catBox);

        deptBox.setPreferredSize(new java.awt.Dimension(155, 34));
        filterCard.add(deptBox);

        statusBox.setPreferredSize(new java.awt.Dimension(150, 34));
        filterCard.add(statusBox);

        btnSearch.setBackground(new java.awt.Color(37, 99, 235));
        btnSearch.setForeground(new java.awt.Color(255, 255, 255));
        btnSearch.setText("Tìm kiếm");
        btnSearch.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSearchActionPerformed(evt);
            }
        });
        filterCard.add(btnSearch);

        btnReset.setText("Đặt lại");
        btnReset.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnResetActionPerformed(evt);
            }
        });
        filterCard.add(btnReset);

        btnView.setText("Xem chi tiết");
        btnView.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnViewActionPerformed(evt);
            }
        });
        filterCard.add(btnView);

        searchTab.add(filterCard, java.awt.BorderLayout.NORTH);

        searchTableCard.setBackground(new java.awt.Color(255, 255, 255));
        searchTableCard.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 10, 10, 10));
        searchTableCard.setLayout(new java.awt.BorderLayout());

        searchTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Mã", "Tiêu đề", "Danh mục", "Phòng ban", "Trạng thái", "Người tạo", "Ngày tạo"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        searchScroll.setViewportView(searchTable);

        searchTableCard.add(searchScroll, java.awt.BorderLayout.CENTER);

        searchTab.add(searchTableCard, java.awt.BorderLayout.CENTER);

        tabs.addTab("Tìm kiếm nâng cao", searchTab);

        shareTab.setBackground(new java.awt.Color(244, 246, 250));
        shareTab.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 0, 0, 0));
        shareTab.setLayout(new java.awt.BorderLayout(0, 12));

        shareToolbar.setBackground(new java.awt.Color(255, 255, 255));
        shareToolbar.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 10, 10));

        btnAddShare.setBackground(new java.awt.Color(37, 99, 235));
        btnAddShare.setForeground(new java.awt.Color(255, 255, 255));
        btnAddShare.setText("Chia sẻ tài liệu");
        btnAddShare.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAddShareActionPerformed(evt);
            }
        });
        shareToolbar.add(btnAddShare);

        btnRevokeShare.setBackground(new java.awt.Color(254, 226, 226));
        btnRevokeShare.setForeground(new java.awt.Color(220, 38, 38));
        btnRevokeShare.setText("Thu hồi chia sẻ");
        btnRevokeShare.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRevokeShareActionPerformed(evt);
            }
        });
        shareToolbar.add(btnRevokeShare);

        shareTab.add(shareToolbar, java.awt.BorderLayout.NORTH);

        shareTableCard.setBackground(new java.awt.Color(255, 255, 255));
        shareTableCard.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 10, 10, 10));
        shareTableCard.setLayout(new java.awt.BorderLayout());

        shareTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Mã tài liệu", "Tên tài liệu", "Người chia sẻ", "Người nhận", "Ngày chia sẻ", "Hết hạn", "Trạng thái"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        shareScroll.setViewportView(shareTable);

        shareTableCard.add(shareScroll, java.awt.BorderLayout.CENTER);

        shareTab.add(shareTableCard, java.awt.BorderLayout.CENTER);

        tabs.addTab("Quản lý chia sẻ", shareTab);

        add(tabs, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    private void btnSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSearchActionPerformed
        runSearch();
    }//GEN-LAST:event_btnSearchActionPerformed

    private void btnResetActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnResetActionPerformed
        kwField.setText("");
        catBox.setSelectedIndex(0);
        deptBox.setSelectedIndex(0);
        statusBox.setSelectedIndex(0);
        runSearch();
    }//GEN-LAST:event_btnResetActionPerformed

    private void btnViewActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnViewActionPerformed
        int row = UiStyler.getSelectedModelRow(searchTable);
        if (row < 0) {
            DialogUtils.warn(this, "Vui lòng chọn một tài liệu.");
            return;
        }
        new DocumentDetailDialog(SwingUtilities.getWindowAncestor(this), searchResults.get(row)).setVisible(true);
    }//GEN-LAST:event_btnViewActionPerformed

    private void btnAddShareActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddShareActionPerformed
        ShareDocumentDialog dlg = new ShareDocumentDialog(SwingUtilities.getWindowAncestor(this), null);
        dlg.setVisible(true);
        if (dlg.isShared()) {
            loadShares();
        }
    }//GEN-LAST:event_btnAddShareActionPerformed

    private void btnRevokeShareActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRevokeShareActionPerformed
        int row = UiStyler.getSelectedModelRow(shareTable);
        if (row < 0) {
            DialogUtils.warn(this, "Vui lòng chọn lượt chia sẻ cần thu hồi.");
            return;
        }
        DocumentShare s = shareList.get(row);
        if (DialogUtils.confirm(this, "Thu hồi chia sẻ tài liệu " + s.getDocumentCode() + " của " + s.getSharedWithName() + "?")) {
            ServiceFactory.getInstance().shareService.revoke(s.getShareId());
            loadShares();
        }
    }//GEN-LAST:event_btnRevokeShareActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAddShare;
    private javax.swing.JButton btnReset;
    private javax.swing.JButton btnRevokeShare;
    private javax.swing.JButton btnSearch;
    private javax.swing.JButton btnView;
    private javax.swing.JComboBox<Object> catBox;
    private javax.swing.JComboBox<Object> deptBox;
    private javax.swing.JPanel filterCard;
    private javax.swing.JPanel headerPanel;
    private javax.swing.JTextField kwField;
    private javax.swing.JLabel lblSub;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JScrollPane searchScroll;
    private javax.swing.JPanel searchTab;
    private javax.swing.JTable searchTable;
    private javax.swing.JPanel searchTableCard;
    private javax.swing.JScrollPane shareScroll;
    private javax.swing.JPanel shareTab;
    private javax.swing.JTable shareTable;
    private javax.swing.JPanel shareTableCard;
    private javax.swing.JPanel shareToolbar;
    private javax.swing.JComboBox<Object> statusBox;
    private javax.swing.JTabbedPane tabs;
    // End of variables declaration//GEN-END:variables
}
