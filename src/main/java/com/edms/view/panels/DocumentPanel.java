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
import com.edms.view.components.ActionButton;
import com.edms.view.components.PillBadgeCellRenderer;
import com.edms.view.components.RoundedPanel;
import com.edms.view.components.StyledTable;
import com.edms.view.components.VectorIcons;
import com.edms.view.dialogs.CategoryFormDialog;
import com.edms.view.dialogs.DocumentDetailDialog;
import com.edms.view.dialogs.DocumentFormDialog;
import com.edms.view.dialogs.ShareDocumentDialog;
import com.edms.view.dialogs.UploadDocumentDialog;
import com.edms.view.theme.AppColors;
import com.edms.view.theme.AppFonts;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/**
 * Phụ trách: Thành viên 2 (TV2 - Quản lý tài liệu) & Thành viên 3 (TV3 - Tải lên/tải xuống/phiên bản).
 * Thiết kế bám sát bố cục ảnh mẫu: Cây danh mục bên trái, thẻ thư mục nhanh, bảng pill badge màu.
 */
public class DocumentPanel extends JPanel implements RefreshablePanel {

    private final JLabel countLabel = new JLabel("0 tài liệu được tìm thấy");
    private final JPanel categoryTreeList = new JPanel();
    private final JPanel quickFoldersPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
    private final JTextField searchField = new JTextField();
    private final JComboBox<Object> statusFilter = new JComboBox<>();
    private final DefaultTableModel tableModel;
    private final StyledTable table;

    private final JButton btnAddDoc;
    private final JButton btnUpload;
    private final JButton btnEdit;
    private final JButton btnSubmit;
    private final JButton btnArchive;
    private final JButton btnNewCat;

    private Integer selectedCategoryId = null;
    private List<Document> currentDocs = new ArrayList<>();

    public DocumentPanel() {
        setLayout(new BorderLayout(0, 14));
        setBackground(AppColors.CONTENT_BG);
        setBorder(new EmptyBorder(20, 24, 20, 24));

        // Header giống ảnh mẫu
        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setOpaque(false);
        JPanel titleBox = new JPanel(new GridLayout(2, 1, 0, 2));
        titleBox.setOpaque(false);
        JLabel title = new JLabel("Tài liệu");
        title.setFont(AppFonts.PAGE_TITLE);
        title.setForeground(AppColors.TEXT_PRIMARY);
        countLabel.setFont(AppFonts.SUBTITLE);
        countLabel.setForeground(AppColors.TEXT_SECONDARY);
        titleBox.add(title);
        titleBox.add(countLabel);

        JPanel rightActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        rightActions.setOpaque(false);
        JButton btnExport = ActionButton.secondary("Xuất CSV", VectorIcons.Type.EXPORT);
        btnExport.addActionListener(e -> exportCsv());

        btnAddDoc = ActionButton.secondary("Thêm tài liệu", VectorIcons.Type.PLUS);
        btnAddDoc.addActionListener(e -> {
            DocumentFormDialog dlg = new DocumentFormDialog(SwingUtilities.getWindowAncestor(this), null);
            dlg.setVisible(true);
            if (dlg.isSaved()) {
                refreshData();
            }
        });

        btnUpload = ActionButton.primary("Tải lên tài liệu", VectorIcons.Type.UPLOAD);
        btnUpload.addActionListener(e -> {
            Document preselected = getSelectedDocumentQuietly();
            UploadDocumentDialog dlg = new UploadDocumentDialog(SwingUtilities.getWindowAncestor(this), preselected);
            dlg.setVisible(true);
            if (dlg.isUploaded()) {
                refreshData();
            }
        });

        rightActions.add(btnExport);
        rightActions.add(btnAddDoc);
        rightActions.add(btnUpload);
        header.add(titleBox, BorderLayout.WEST);
        header.add(rightActions, BorderLayout.EAST);

        // Cột danh mục bên trái
        RoundedPanel catPanel = new RoundedPanel(new BorderLayout(0, 8));
        catPanel.setPreferredSize(new Dimension(225, 0));
        catPanel.setBorder(new EmptyBorder(14, 12, 12, 12));
        JLabel catHeading = new JLabel("DANH MỤC");
        catHeading.setFont(AppFonts.TINY_BOLD);
        catHeading.setForeground(AppColors.TEXT_MUTED);
        catHeading.setBorder(new EmptyBorder(0, 6, 4, 0));

        categoryTreeList.setLayout(new BoxLayout(categoryTreeList, BoxLayout.Y_AXIS));
        categoryTreeList.setOpaque(false);
        JScrollPane catScroll = new JScrollPane(categoryTreeList);
        catScroll.setBorder(null);
        catScroll.getViewport().setOpaque(false);
        catScroll.setOpaque(false);

        btnNewCat = ActionButton.secondary("Danh mục mới", VectorIcons.Type.PLUS);
        btnNewCat.addActionListener(e -> {
            CategoryFormDialog dlg = new CategoryFormDialog(SwingUtilities.getWindowAncestor(this), null);
            dlg.setVisible(true);
            if (dlg.isSaved()) {
                refreshData();
            }
        });
        catPanel.add(catHeading, BorderLayout.NORTH);
        catPanel.add(catScroll, BorderLayout.CENTER);
        catPanel.add(btnNewCat, BorderLayout.SOUTH);

        // Vùng bên phải: Tìm kiếm + Thư mục nhanh + Bảng + Thanh thao tác
        JPanel mainRight = new JPanel(new BorderLayout(0, 12));
        mainRight.setOpaque(false);

        RoundedPanel searchBar = new RoundedPanel(new BorderLayout(10, 0));
        searchBar.setBorder(new EmptyBorder(10, 12, 10, 12));
        searchField.setFont(AppFonts.BODY);
        searchField.putClientProperty("JTextField.placeholderText", "Tìm kiếm theo mã, tên tài liệu, mô tả hoặc người tạo...");
        searchField.setPreferredSize(new Dimension(300, 34));
        searchField.addActionListener(e -> loadDocuments());

        statusFilter.addItem("Tất cả trạng thái");
        for (DocumentStatus st : DocumentStatus.values()) {
            statusFilter.addItem(st);
        }
        statusFilter.setPreferredSize(new Dimension(165, 34));
        statusFilter.addActionListener(e -> loadDocuments());

        JButton btnFilter = ActionButton.secondary("Lọc", VectorIcons.Type.FILTER);
        btnFilter.addActionListener(e -> loadDocuments());

        JPanel filterRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        filterRight.setOpaque(false);
        filterRight.add(statusFilter);
        filterRight.add(btnFilter);
        searchBar.add(searchField, BorderLayout.CENTER);
        searchBar.add(filterRight, BorderLayout.EAST);

        // Hàng thẻ thư mục nhanh
        JPanel folderWrap = new JPanel(new BorderLayout(0, 6));
        folderWrap.setOpaque(false);
        JLabel folderLbl = new JLabel("THƯ MỤC NHANH");
        folderLbl.setFont(AppFonts.TINY_BOLD);
        folderLbl.setForeground(AppColors.TEXT_MUTED);
        quickFoldersPanel.setOpaque(false);
        folderWrap.add(folderLbl, BorderLayout.NORTH);
        folderWrap.add(quickFoldersPanel, BorderLayout.CENTER);

        JPanel topRight = new JPanel(new BorderLayout(0, 10));
        topRight.setOpaque(false);
        topRight.add(searchBar, BorderLayout.NORTH);
        topRight.add(folderWrap, BorderLayout.CENTER);

        // Bảng tài liệu
        String[] cols = {"Mã & Tên tài liệu", "Danh mục", "Trạng thái", "Dung lượng", "Người tạo", "Cập nhật", "Phiên bản"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new StyledTable(tableModel);
        table.getColumnModel().getColumn(0).setPreferredWidth(270);
        table.getColumnModel().getColumn(1).setPreferredWidth(145);
        table.getColumnModel().getColumn(1).setCellRenderer(new PillBadgeCellRenderer(AppColors::categoryBadgeColor));
        table.getColumnModel().getColumn(2).setPreferredWidth(125);
        table.getColumnModel().getColumn(2).setCellRenderer(new PillBadgeCellRenderer(AppColors::statusBadgeColor));
        table.getColumnModel().getColumn(3).setPreferredWidth(85);
        table.getColumnModel().getColumn(4).setPreferredWidth(130);
        table.getColumnModel().getColumn(5).setPreferredWidth(95);
        table.getColumnModel().getColumn(6).setPreferredWidth(70);

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && table.getSelectedModelRow() >= 0) {
                    openDetail();
                }
            }
        });

        // Thanh hành động theo dòng
        RoundedPanel rowActions = new RoundedPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        JButton btnDetail = ActionButton.secondary("Xem chi tiết & Phiên bản", VectorIcons.Type.EYE);
        btnDetail.addActionListener(e -> openDetail());

        JButton btnDownload = ActionButton.secondary("Tải xuống", VectorIcons.Type.DOWNLOAD);
        btnDownload.addActionListener(e -> downloadLatest());

        btnEdit = ActionButton.secondary("Sửa", VectorIcons.Type.EDIT);
        btnEdit.addActionListener(e -> editSelected());

        btnSubmit = ActionButton.secondary("Gửi duyệt", VectorIcons.Type.CHECK);
        btnSubmit.addActionListener(e -> submitSelected());

        JButton btnShare = ActionButton.secondary("Chia sẻ", VectorIcons.Type.SHARE);
        btnShare.addActionListener(e -> shareSelected());

        btnArchive = ActionButton.danger("Ngừng sử dụng", VectorIcons.Type.TRASH);
        btnArchive.addActionListener(e -> archiveSelected());

        rowActions.add(btnDetail);
        rowActions.add(btnDownload);
        rowActions.add(btnEdit);
        rowActions.add(btnSubmit);
        rowActions.add(btnShare);
        rowActions.add(btnArchive);

        RoundedPanel tableCard = new RoundedPanel(new BorderLayout(0, 8));
        tableCard.setBorder(new EmptyBorder(10, 10, 10, 10));
        tableCard.add(StyledTable.wrap(table), BorderLayout.CENTER);
        tableCard.add(rowActions, BorderLayout.SOUTH);

        mainRight.add(topRight, BorderLayout.NORTH);
        mainRight.add(tableCard, BorderLayout.CENTER);

        JPanel body = new JPanel(new BorderLayout(16, 0));
        body.setOpaque(false);
        body.add(catPanel, BorderLayout.WEST);
        body.add(mainRight, BorderLayout.CENTER);

        add(header, BorderLayout.NORTH);
        add(body, BorderLayout.CENTER);

        refreshData();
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

        // Nút "Tất cả"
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
        tableModel.setRowCount(0);
        for (Document d : currentDocs) {
            tableModel.addRow(new Object[]{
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
        int row = table.getSelectedModelRow();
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
        if (d == null) return;
        DocumentDetailDialog dlg = new DocumentDetailDialog(SwingUtilities.getWindowAncestor(this), d);
        dlg.setVisible(true);
        if (dlg.isChanged()) {
            refreshData();
        }
    }

    private void editSelected() {
        Document d = requireSelectedDocument();
        if (d == null) return;
        DocumentFormDialog dlg = new DocumentFormDialog(SwingUtilities.getWindowAncestor(this), d);
        dlg.setVisible(true);
        if (dlg.isSaved()) {
            refreshData();
        }
    }

    private void downloadLatest() {
        Document d = requireSelectedDocument();
        if (d == null) return;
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
    }

    private void submitSelected() {
        Document d = requireSelectedDocument();
        if (d == null) return;
        String note = JOptionPane.showInputDialog(this, "Ghi chú gửi phê duyệt:", "Gửi duyệt tài liệu", JOptionPane.PLAIN_MESSAGE);
        if (note == null) return;
        try {
            ServiceFactory.getInstance().approvalService.submitForApproval(d.getDocumentId(), note);
            DialogUtils.info(this, "Đã gửi yêu cầu phê duyệt!");
            refreshData();
        } catch (Exception ex) {
            DialogUtils.error(this, ex.getMessage());
        }
    }

    private void shareSelected() {
        Document d = requireSelectedDocument();
        if (d == null) return;
        ShareDocumentDialog dlg = new ShareDocumentDialog(SwingUtilities.getWindowAncestor(this), d);
        dlg.setVisible(true);
    }

    private void archiveSelected() {
        Document d = requireSelectedDocument();
        if (d == null) return;
        if (DialogUtils.confirm(this, "Chuyển tài liệu " + d.getDocumentCode() + " sang trạng thái Ngừng sử dụng?")) {
            try {
                ServiceFactory.getInstance().documentService.archive(d.getDocumentId());
                refreshData();
            } catch (Exception ex) {
                DialogUtils.error(this, ex.getMessage());
            }
        }
    }

    private void exportCsv() {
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
    }
}
