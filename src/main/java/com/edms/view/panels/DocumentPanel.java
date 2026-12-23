package com.edms.view.panels;

import com.edms.model.Category;
import com.edms.model.Document;
import com.edms.model.DocumentStatus;
import com.edms.model.DocumentVersion;
import com.edms.model.User;
import com.edms.service.ServiceFactory;
import com.edms.utils.CsvExporter;
import com.edms.utils.DateTimeUtils;
import com.edms.utils.DialogUtils;
import com.edms.utils.FileUtils;
import com.edms.utils.SessionManager;
import com.edms.view.components.RoundedPanel;
import com.edms.view.components.VectorIcons;
import com.edms.view.dialogs.CategoryFormDialog;
import com.edms.view.dialogs.DocumentDetailDialog;
import com.edms.view.dialogs.DocumentFormDialog;
import com.edms.view.dialogs.ShareDocumentDialog;
import com.edms.view.dialogs.UploadDocumentDialog;
import com.edms.view.theme.AppColors;
import com.edms.view.theme.AppFonts;
import com.edms.view.theme.UiStyler;
import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/**
 * Phụ trách: Thành viên 2 (TV2 - Quản lý tài liệu) & Thành viên 3 (TV3 - Tải lên/tải xuống/phiên bản).
 * Đã chuyển sang NetBeans GUI Builder (.java + .form): mở tab Design để chỉnh sửa trực quan.
 */
public class DocumentPanel extends javax.swing.JPanel implements RefreshablePanel {

    private Integer selectedCategoryId = null;
    private List<Document> currentDocs = new ArrayList<>();

    public DocumentPanel() {
        initComponents();
        setupUi();
        refreshData();
    }

    private void setupUi() {
        catPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppColors.BORDER, 1, true),
                new EmptyBorder(14, 12, 12, 12)
        ));
        searchBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppColors.BORDER, 1, true),
                new EmptyBorder(10, 12, 10, 12)
        ));
        tableCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppColors.BORDER, 1, true),
                new EmptyBorder(10, 10, 10, 10)
        ));
        rowActions.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, AppColors.BORDER));

        UiStyler.styleSecondaryButton(btnExport, VectorIcons.Type.EXPORT);
        UiStyler.styleSecondaryButton(btnAddDoc, VectorIcons.Type.PLUS);
        UiStyler.stylePrimaryButton(btnUpload, VectorIcons.Type.UPLOAD);
        UiStyler.styleSecondaryButton(btnNewCat, VectorIcons.Type.PLUS);
        UiStyler.styleSecondaryButton(btnFilter, VectorIcons.Type.FILTER);

        UiStyler.styleSecondaryButton(btnDetail, VectorIcons.Type.EYE);
        UiStyler.styleSecondaryButton(btnDownload, VectorIcons.Type.DOWNLOAD);
        UiStyler.styleSecondaryButton(btnEdit, VectorIcons.Type.EDIT);
        UiStyler.styleSecondaryButton(btnSubmit, VectorIcons.Type.CHECK);
        UiStyler.styleSecondaryButton(btnShare, VectorIcons.Type.SHARE);
        UiStyler.styleDangerButton(btnArchive, VectorIcons.Type.TRASH);

        UiStyler.styleTextField(searchField, "Tìm kiếm theo mã, tên tài liệu, mô tả hoặc người tạo...", VectorIcons.Type.SEARCH);

        statusFilter.addItem("Tất cả trạng thái");
        for (DocumentStatus st : DocumentStatus.values()) {
            statusFilter.addItem(st);
        }

        UiStyler.styleTable(table);
        table.getColumnModel().getColumn(0).setPreferredWidth(270);
        table.getColumnModel().getColumn(1).setPreferredWidth(145);
        UiStyler.setCategoryBadgeColumn(table, 1);
        table.getColumnModel().getColumn(2).setPreferredWidth(125);
        UiStyler.setStatusBadgeColumn(table, 2);
        table.getColumnModel().getColumn(3).setPreferredWidth(85);
        table.getColumnModel().getColumn(4).setPreferredWidth(130);
        table.getColumnModel().getColumn(5).setPreferredWidth(95);
        table.getColumnModel().getColumn(6).setPreferredWidth(70);
    }

    @Override
    public void refreshData() {
        applyRoleRestrictions();
        buildCategoryTreeAndQuickFolders();
        loadDocuments();
    }

    private void applyRoleRestrictions() {
        User u = SessionManager.getCurrentUser();
        boolean isViewer = SessionManager.isViewer();
        btnAddDoc.setVisible(!isViewer);
        btnUpload.setVisible(!isViewer);
        btnEdit.setVisible(!isViewer);
        btnSubmit.setVisible(!isViewer);
        btnArchive.setVisible(SessionManager.isAdmin() || SessionManager.isManager());
        btnNewCat.setVisible(ServiceFactory.getInstance().permissionService.canManageCategories(u));
    }

    private void buildCategoryTreeAndQuickFolders() {
        categoryTreeList.removeAll();
        quickFoldersPanel.removeAll();
        ServiceFactory sf = ServiceFactory.getInstance();
        List<Document> allVisible = sf.documentService.findVisibleDocuments();
        List<Category> cats = sf.categoryService.findAll();

        addCategoryTreeItem(null, "Tất cả tài liệu", allVisible.size(), false);

        for (Category c : cats) {
            long count = allVisible.stream().filter(d -> {
                if (d.getCategoryId() != null && d.getCategoryId() == c.getCategoryId()) {
                    return true;
                }
                return c.getParentId() == null && cats.stream()
                        .anyMatch(ch -> ch.getParentId() != null && ch.getParentId() == c.getCategoryId()
                                && d.getCategoryId() != null && d.getCategoryId() == ch.getCategoryId());
            }).count();

            boolean isChild = c.getParentId() != null;
            addCategoryTreeItem(c.getCategoryId(), c.getCategoryName(), count, isChild);

            if (!isChild) {
                quickFoldersPanel.add(createQuickFolderCard(c, count));
            }
        }
        categoryTreeList.revalidate();
        categoryTreeList.repaint();
        quickFoldersPanel.revalidate();
        quickFoldersPanel.repaint();
    }

    private void addCategoryTreeItem(Integer catId, String name, long count, boolean isChild) {
        boolean selected = (catId == null && selectedCategoryId == null)
                || (catId != null && catId.equals(selectedCategoryId));

        JButton btn = new JButton(name + "  (" + count + ")");
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setFont(selected ? AppFonts.SMALL_BOLD : AppFonts.SMALL);
        btn.setForeground(selected ? AppColors.PRIMARY : AppColors.TEXT_SECONDARY);
        btn.setBackground(selected ? AppColors.ROW_SELECTED : AppColors.SURFACE);
        btn.setIcon(VectorIcons.of(VectorIcons.Type.FOLDER, 14, selected ? AppColors.PRIMARY : AppColors.WARNING));
        btn.setIconTextGap(6);
        btn.setBorder(new EmptyBorder(7, isChild ? 24 : 8, 7, 8));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        btn.addActionListener(e -> {
            selectedCategoryId = catId;
            buildCategoryTreeAndQuickFolders();
            loadDocuments();
        });
        categoryTreeList.add(btn);
        categoryTreeList.add(Box.createVerticalStrut(2));
    }

    private JPanel createQuickFolderCard(Category cat, long count) {
        boolean active = selectedCategoryId != null && selectedCategoryId == cat.getCategoryId();
        RoundedPanel card = new RoundedPanel(10, active ? AppColors.ROW_SELECTED : AppColors.SURFACE,
                active ? AppColors.PRIMARY : AppColors.BORDER);
        card.setLayout(new BorderLayout(8, 2));
        card.setBorder(new EmptyBorder(8, 12, 8, 14));
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        JLabel icon = new JLabel(VectorIcons.of(VectorIcons.Type.FOLDER, 18, AppColors.WARNING));
        JPanel txt = new JPanel(new GridLayout(2, 1));
        txt.setOpaque(false);
        JLabel nameLbl = new JLabel(cat.getCategoryName());
        nameLbl.setFont(AppFonts.SMALL_BOLD);
        nameLbl.setForeground(AppColors.TEXT_PRIMARY);
        JLabel cntLbl = new JLabel(count + " tài liệu");
        cntLbl.setFont(AppFonts.TINY_BOLD);
        cntLbl.setForeground(AppColors.TEXT_MUTED);
        txt.add(nameLbl);
        txt.add(cntLbl);
        card.add(icon, BorderLayout.WEST);
        card.add(txt, BorderLayout.CENTER);
        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                selectedCategoryId = cat.getCategoryId();
                buildCategoryTreeAndQuickFolders();
                loadDocuments();
            }
        });
        return card;
    }

    private void loadDocuments() {
        Object stObj = statusFilter.getSelectedItem();
        DocumentStatus st = (stObj instanceof DocumentStatus ds) ? ds : null;
        currentDocs = ServiceFactory.getInstance().documentService.search(
                searchField.getText().trim(), selectedCategoryId, null, st, null, null);
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        model.setRowCount(0);
        for (Document d : currentDocs) {
            model.addRow(new Object[]{
                    d.getDocumentCode() + " — " + d.getTitle(),
                    d.getCategoryName(),
                    d.getStatus().getDisplayName(),
                    d.getLatestFileSize() > 0 ? FileUtils.formatSize(d.getLatestFileSize()) : "—",
                    d.getCreatedByName(),
                    DateTimeUtils.formatDate(d.getUpdatedAt()),
                    d.getLatestVersionNumber() > 0 ? "v" + d.getLatestVersionNumber() : "—"
            });
        }
        countLabel.setText(currentDocs.size() + " tài liệu được tìm thấy");
    }

    private Document getSelectedDocumentQuietly() {
        int row = UiStyler.getSelectedModelRow(table);
        if (row < 0 || row >= currentDocs.size()) {
            return null;
        }
        return currentDocs.get(row);
    }

    private Document requireSelectedDocument() {
        Document d = getSelectedDocumentQuietly();
        if (d == null) {
            DialogUtils.warn(this, "Vui lòng chọn một tài liệu trong bảng.");
        }
        return d;
    }

    private void openDetail() {
        Document d = requireSelectedDocument();
        if (d == null) {
            return;
        }
        DocumentDetailDialog dlg = new DocumentDetailDialog(SwingUtilities.getWindowAncestor(this), d);
        dlg.setVisible(true);
        if (dlg.isChanged()) {
            refreshData();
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
        titleBox = new javax.swing.JPanel();
        lblTitle = new javax.swing.JLabel();
        countLabel = new javax.swing.JLabel();
        rightActions = new javax.swing.JPanel();
        btnExport = new javax.swing.JButton();
        btnAddDoc = new javax.swing.JButton();
        btnUpload = new javax.swing.JButton();
        bodyPanel = new javax.swing.JPanel();
        catPanel = new javax.swing.JPanel();
        catHeading = new javax.swing.JLabel();
        catScroll = new javax.swing.JScrollPane();
        categoryTreeList = new javax.swing.JPanel();
        btnNewCat = new javax.swing.JButton();
        mainRight = new javax.swing.JPanel();
        topRight = new javax.swing.JPanel();
        searchBar = new javax.swing.JPanel();
        searchField = new javax.swing.JTextField();
        filterRight = new javax.swing.JPanel();
        statusFilter = new javax.swing.JComboBox<>();
        btnFilter = new javax.swing.JButton();
        folderWrap = new javax.swing.JPanel();
        folderLbl = new javax.swing.JLabel();
        quickFoldersPanel = new javax.swing.JPanel();
        tableCard = new javax.swing.JPanel();
        tableScroll = new javax.swing.JScrollPane();
        table = new javax.swing.JTable();
        rowActions = new javax.swing.JPanel();
        btnDetail = new javax.swing.JButton();
        btnDownload = new javax.swing.JButton();
        btnEdit = new javax.swing.JButton();
        btnSubmit = new javax.swing.JButton();
        btnShare = new javax.swing.JButton();
        btnArchive = new javax.swing.JButton();

        setBackground(new java.awt.Color(244, 246, 250));
        setBorder(javax.swing.BorderFactory.createEmptyBorder(20, 24, 20, 24));
        setLayout(new java.awt.BorderLayout(0, 14));

        headerPanel.setOpaque(false);
        headerPanel.setLayout(new java.awt.BorderLayout(12, 0));

        titleBox.setOpaque(false);
        titleBox.setLayout(new java.awt.GridLayout(2, 1, 0, 2));

        lblTitle.setFont(new java.awt.Font("Segoe UI", 1, 22)); // NOI18N
        lblTitle.setForeground(new java.awt.Color(15, 23, 42));
        lblTitle.setText("Tài liệu");
        titleBox.add(lblTitle);

        countLabel.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        countLabel.setForeground(new java.awt.Color(71, 85, 105));
        countLabel.setText("0 tài liệu được tìm thấy");
        titleBox.add(countLabel);

        headerPanel.add(titleBox, java.awt.BorderLayout.WEST);

        rightActions.setOpaque(false);
        rightActions.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 8, 4));

        btnExport.setText("Xuất CSV");
        btnExport.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnExportActionPerformed(evt);
            }
        });
        rightActions.add(btnExport);

        btnAddDoc.setText("Thêm tài liệu");
        btnAddDoc.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAddDocActionPerformed(evt);
            }
        });
        rightActions.add(btnAddDoc);

        btnUpload.setBackground(new java.awt.Color(37, 99, 235));
        btnUpload.setForeground(new java.awt.Color(255, 255, 255));
        btnUpload.setText("Tải lên tài liệu");
        btnUpload.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnUploadActionPerformed(evt);
            }
        });
        rightActions.add(btnUpload);

        headerPanel.add(rightActions, java.awt.BorderLayout.EAST);

        add(headerPanel, java.awt.BorderLayout.NORTH);

        bodyPanel.setOpaque(false);
        bodyPanel.setLayout(new java.awt.BorderLayout(16, 0));

        catPanel.setBackground(new java.awt.Color(255, 255, 255));
        catPanel.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 12, 12, 12));
        catPanel.setPreferredSize(new java.awt.Dimension(225, 0));
        catPanel.setLayout(new java.awt.BorderLayout(0, 8));

        catHeading.setFont(new java.awt.Font("Segoe UI", 1, 10)); // NOI18N
        catHeading.setForeground(new java.awt.Color(148, 163, 184));
        catHeading.setText("DANH MỤC");
        catPanel.add(catHeading, java.awt.BorderLayout.NORTH);

        catScroll.setBorder(null);
        catScroll.setOpaque(false);

        categoryTreeList.setBackground(new java.awt.Color(255, 255, 255));
        categoryTreeList.setLayout(new javax.swing.BoxLayout(categoryTreeList, javax.swing.BoxLayout.Y_AXIS));
        catScroll.setViewportView(categoryTreeList);

        catPanel.add(catScroll, java.awt.BorderLayout.CENTER);

        btnNewCat.setText("Danh mục mới");
        btnNewCat.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNewCatActionPerformed(evt);
            }
        });
        catPanel.add(btnNewCat, java.awt.BorderLayout.SOUTH);

        bodyPanel.add(catPanel, java.awt.BorderLayout.WEST);

        mainRight.setOpaque(false);
        mainRight.setLayout(new java.awt.BorderLayout(0, 12));

        topRight.setOpaque(false);
        topRight.setLayout(new java.awt.BorderLayout(0, 10));

        searchBar.setBackground(new java.awt.Color(255, 255, 255));
        searchBar.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 12, 10, 12));
        searchBar.setLayout(new java.awt.BorderLayout(10, 0));

        searchField.setPreferredSize(new java.awt.Dimension(300, 34));
        searchField.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                searchFieldActionPerformed(evt);
            }
        });
        searchBar.add(searchField, java.awt.BorderLayout.CENTER);

        filterRight.setOpaque(false);
        filterRight.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 6, 0));

        statusFilter.setPreferredSize(new java.awt.Dimension(165, 34));
        statusFilter.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                statusFilterActionPerformed(evt);
            }
        });
        filterRight.add(statusFilter);

        btnFilter.setText("Lọc");
        btnFilter.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnFilterActionPerformed(evt);
            }
        });
        filterRight.add(btnFilter);

        searchBar.add(filterRight, java.awt.BorderLayout.EAST);

        topRight.add(searchBar, java.awt.BorderLayout.NORTH);

        folderWrap.setOpaque(false);
        folderWrap.setLayout(new java.awt.BorderLayout(0, 6));

        folderLbl.setFont(new java.awt.Font("Segoe UI", 1, 10)); // NOI18N
        folderLbl.setForeground(new java.awt.Color(148, 163, 184));
        folderLbl.setText("THƯ MỤC NHANH");
        folderWrap.add(folderLbl, java.awt.BorderLayout.NORTH);

        quickFoldersPanel.setOpaque(false);
        quickFoldersPanel.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 10, 0));
        folderWrap.add(quickFoldersPanel, java.awt.BorderLayout.CENTER);

        topRight.add(folderWrap, java.awt.BorderLayout.CENTER);

        mainRight.add(topRight, java.awt.BorderLayout.NORTH);

        tableCard.setBackground(new java.awt.Color(255, 255, 255));
        tableCard.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 10, 10, 10));
        tableCard.setLayout(new java.awt.BorderLayout(0, 8));

        table.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Mã & Tên tài liệu", "Danh mục", "Trạng thái", "Dung lượng", "Người tạo", "Cập nhật", "Phiên bản"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tableMouseClicked(evt);
            }
        });
        tableScroll.setViewportView(table);

        tableCard.add(tableScroll, java.awt.BorderLayout.CENTER);

        rowActions.setBackground(new java.awt.Color(248, 250, 252));
        rowActions.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 8));

        btnDetail.setText("Xem chi tiết & Phiên bản");
        btnDetail.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDetailActionPerformed(evt);
            }
        });
        rowActions.add(btnDetail);

        btnDownload.setText("Tải xuống");
        btnDownload.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDownloadActionPerformed(evt);
            }
        });
        rowActions.add(btnDownload);

        btnEdit.setText("Sửa");
        btnEdit.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEditActionPerformed(evt);
            }
        });
        rowActions.add(btnEdit);

        btnSubmit.setText("Gửi duyệt");
        btnSubmit.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSubmitActionPerformed(evt);
            }
        });
        rowActions.add(btnSubmit);

        btnShare.setText("Chia sẻ");
        btnShare.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnShareActionPerformed(evt);
            }
        });
        rowActions.add(btnShare);

        btnArchive.setBackground(new java.awt.Color(254, 226, 226));
        btnArchive.setForeground(new java.awt.Color(220, 38, 38));
        btnArchive.setText("Ngừng sử dụng");
        btnArchive.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnArchiveActionPerformed(evt);
            }
        });
        rowActions.add(btnArchive);

        tableCard.add(rowActions, java.awt.BorderLayout.SOUTH);

        mainRight.add(tableCard, java.awt.BorderLayout.CENTER);

        bodyPanel.add(mainRight, java.awt.BorderLayout.CENTER);

        add(bodyPanel, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    private void btnExportActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExportActionPerformed
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new java.io.File("danh_sach_tai_lieu.csv"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                List<String> headers = List.of("Mã tài liệu", "Tiêu đề", "Danh mục", "Phòng ban", "Trạng thái", "Người tạo", "Cập nhật");
                List<List<String>> rows = currentDocs.stream().map(d -> List.of(
                        d.getDocumentCode(), d.getTitle(), d.getCategoryName(), d.getDepartmentName(),
                        d.getStatus().getDisplayName(), d.getCreatedByName(), DateTimeUtils.formatDate(d.getUpdatedAt())
                )).toList();
                CsvExporter.export(chooser.getSelectedFile().toPath(), headers, rows);
                DialogUtils.info(this, "Xuất CSV thành công (UTF-8 mở chuẩn Excel)!");
            } catch (Exception ex) {
                DialogUtils.error(this, ex.getMessage());
            }
        }
    }//GEN-LAST:event_btnExportActionPerformed

    private void btnAddDocActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddDocActionPerformed
        DocumentFormDialog dlg = new DocumentFormDialog(SwingUtilities.getWindowAncestor(this), null);
        dlg.setVisible(true);
        if (dlg.isSaved()) {
            refreshData();
        }
    }//GEN-LAST:event_btnAddDocActionPerformed

    private void btnUploadActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUploadActionPerformed
        Document preselected = getSelectedDocumentQuietly();
        UploadDocumentDialog dlg = new UploadDocumentDialog(SwingUtilities.getWindowAncestor(this), preselected);
        dlg.setVisible(true);
        if (dlg.isUploaded()) {
            refreshData();
        }
    }//GEN-LAST:event_btnUploadActionPerformed

    private void btnNewCatActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNewCatActionPerformed
        CategoryFormDialog dlg = new CategoryFormDialog(SwingUtilities.getWindowAncestor(this), null);
        dlg.setVisible(true);
        if (dlg.isSaved()) {
            refreshData();
        }
    }//GEN-LAST:event_btnNewCatActionPerformed

    private void searchFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_searchFieldActionPerformed
        loadDocuments();
    }//GEN-LAST:event_searchFieldActionPerformed

    private void statusFilterActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_statusFilterActionPerformed
        loadDocuments();
    }//GEN-LAST:event_statusFilterActionPerformed

    private void btnFilterActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnFilterActionPerformed
        loadDocuments();
    }//GEN-LAST:event_btnFilterActionPerformed

    private void tableMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tableMouseClicked
        if (evt.getClickCount() == 2 && UiStyler.getSelectedModelRow(table) >= 0) {
            openDetail();
        }
    }//GEN-LAST:event_tableMouseClicked

    private void btnDetailActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDetailActionPerformed
        openDetail();
    }//GEN-LAST:event_btnDetailActionPerformed

    private void btnDownloadActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDownloadActionPerformed
        Document d = requireSelectedDocument();
        if (d == null) {
            return;
        }
        ServiceFactory sf = ServiceFactory.getInstance();
        Optional<DocumentVersion> latest = sf.fileVersionService.findLatestVersion(d.getDocumentId());
        if (latest.isEmpty()) {
            DialogUtils.warn(this, "Tài liệu này chưa có tệp đính kèm.");
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new java.io.File(latest.get().getFileName()));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                sf.fileVersionService.downloadVersion(d.getDocumentId(), latest.get(),
                        chooser.getSelectedFile().toPath());
                DialogUtils.info(this, "Tải xuống thành công!");
            } catch (Exception ex) {
                DialogUtils.error(this, ex.getMessage());
            }
        }
    }//GEN-LAST:event_btnDownloadActionPerformed

    private void btnEditActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditActionPerformed
        Document d = requireSelectedDocument();
        if (d == null) {
            return;
        }
        DocumentFormDialog dlg = new DocumentFormDialog(SwingUtilities.getWindowAncestor(this), d);
        dlg.setVisible(true);
        if (dlg.isSaved()) {
            refreshData();
        }
    }//GEN-LAST:event_btnEditActionPerformed

    private void btnSubmitActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSubmitActionPerformed
        Document d = requireSelectedDocument();
        if (d == null) {
            return;
        }
        String note = JOptionPane.showInputDialog(this, "Ghi chú gửi phê duyệt:", "Gửi duyệt tài liệu", JOptionPane.PLAIN_MESSAGE);
        if (note == null) {
            return;
        }
        try {
            ServiceFactory.getInstance().approvalService.submitForApproval(d.getDocumentId(), note);
            DialogUtils.info(this, "Đã gửi yêu cầu phê duyệt!");
            refreshData();
        } catch (Exception ex) {
            DialogUtils.error(this, ex.getMessage());
        }
    }//GEN-LAST:event_btnSubmitActionPerformed

    private void btnShareActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnShareActionPerformed
        Document d = requireSelectedDocument();
        if (d == null) {
            return;
        }
        ShareDocumentDialog dlg = new ShareDocumentDialog(SwingUtilities.getWindowAncestor(this), d);
        dlg.setVisible(true);
    }//GEN-LAST:event_btnShareActionPerformed

    private void btnArchiveActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnArchiveActionPerformed
        Document d = requireSelectedDocument();
        if (d == null) {
            return;
        }
        if (DialogUtils.confirm(this, "Chuyển tài liệu " + d.getDocumentCode() + " sang trạng thái Ngừng sử dụng?")) {
            try {
                ServiceFactory.getInstance().documentService.archive(d.getDocumentId());
                refreshData();
            } catch (Exception ex) {
                DialogUtils.error(this, ex.getMessage());
            }
        }
    }//GEN-LAST:event_btnArchiveActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel bodyPanel;
    private javax.swing.JButton btnAddDoc;
    private javax.swing.JButton btnArchive;
    private javax.swing.JButton btnDetail;
    private javax.swing.JButton btnDownload;
    private javax.swing.JButton btnEdit;
    private javax.swing.JButton btnExport;
    private javax.swing.JButton btnFilter;
    private javax.swing.JButton btnNewCat;
    private javax.swing.JButton btnShare;
    private javax.swing.JButton btnSubmit;
    private javax.swing.JButton btnUpload;
    private javax.swing.JLabel catHeading;
    private javax.swing.JPanel catPanel;
    private javax.swing.JScrollPane catScroll;
    private javax.swing.JPanel categoryTreeList;
    private javax.swing.JLabel countLabel;
    private javax.swing.JPanel filterRight;
    private javax.swing.JLabel folderLbl;
    private javax.swing.JPanel folderWrap;
    private javax.swing.JPanel headerPanel;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JPanel mainRight;
    private javax.swing.JPanel quickFoldersPanel;
    private javax.swing.JPanel rightActions;
    private javax.swing.JPanel rowActions;
    private javax.swing.JPanel searchBar;
    private javax.swing.JTextField searchField;
    private javax.swing.JComboBox<Object> statusFilter;
    private javax.swing.JTable table;
    private javax.swing.JPanel tableCard;
    private javax.swing.JScrollPane tableScroll;
    private javax.swing.JPanel titleBox;
    private javax.swing.JPanel topRight;
    // End of variables declaration//GEN-END:variables
}
