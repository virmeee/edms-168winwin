package com.edms.view.dialogs;

import com.edms.model.Document;
import com.edms.model.DocumentVersion;
import com.edms.service.ServiceFactory;
import com.edms.utils.DateTimeUtils;
import com.edms.utils.DialogUtils;
import com.edms.utils.FileUtils;
import com.edms.utils.SessionManager;
import com.edms.view.components.ActionButton;
import com.edms.view.components.PillBadge;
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
 * Phụ trách: Thành viên 2 (Thông tin) & Thành viên 3 (Phiên bản / Tải / Mở / Khôi phục).
 */
public class DocumentDetailDialog extends JDialog {

    private final Document document;
    private final DefaultTableModel versionModel;
    private final StyledTable versionTable;
    private List<DocumentVersion> versions = List.of();
    private boolean changed = false;

    public DocumentDetailDialog(Window owner, Document document) {
        super(owner, "Chi tiết tài liệu — " + document.getDocumentCode(), ModalityType.APPLICATION_MODAL);
        this.document = document;
        setSize(760, 520);
        setLocationRelativeTo(owner);
        getContentPane().setBackground(AppColors.CONTENT_BG);

        // Header
        JPanel header = new JPanel(new BorderLayout(10, 6));
        header.setBackground(AppColors.SURFACE);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, AppColors.BORDER),
                new EmptyBorder(16, 20, 16, 20)
        ));
        JLabel titleLbl = new JLabel(document.getTitle());
        titleLbl.setFont(AppFonts.PAGE_TITLE.deriveFont(18f));
        titleLbl.setForeground(AppColors.TEXT_PRIMARY);
        JLabel codeLbl = new JLabel("Mã: " + document.getDocumentCode() + "  •  Danh mục: " + document.getCategoryName());
        codeLbl.setFont(AppFonts.SMALL);
        codeLbl.setForeground(AppColors.TEXT_SECONDARY);
        JPanel titleBox = new JPanel(new GridLayout(2, 1, 0, 4));
        titleBox.setOpaque(false);
        titleBox.add(titleLbl);
        titleBox.add(codeLbl);
        header.add(titleBox, BorderLayout.CENTER);
        header.add(new PillBadge(document.getStatus().getDisplayName(),
                AppColors.statusBadgeColor(document.getStatus().getDisplayName()), Color.WHITE), BorderLayout.EAST);

        // Tabs
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(AppFonts.BODY_BOLD);
        tabs.setBorder(new EmptyBorder(10, 14, 10, 14));
        tabs.addTab("Thông tin chung", buildInfoTab());

        String[] cols = {"Phiên bản", "Tên tệp", "Loại", "Dung lượng", "Người cập nhật", "Ngày tạo", "Ghi chú"};
        versionModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        versionTable = new StyledTable(versionModel);
        tabs.addTab("Lịch sử phiên bản", buildVersionsTab());

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 10));
        footer.setBackground(AppColors.SURFACE);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, AppColors.BORDER));
        JButton btnClose = ActionButton.secondary("Đóng", null);
        btnClose.addActionListener(e -> dispose());
        footer.add(btnClose);

        add(header, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
        add(footer, BorderLayout.SOUTH);

        loadVersions();
    }

    private JPanel buildInfoTab() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(AppColors.SURFACE);
        panel.setBorder(new EmptyBorder(18, 22, 18, 22));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(8, 6, 8, 6);
        g.anchor = GridBagConstraints.NORTHWEST;
        g.fill = GridBagConstraints.HORIZONTAL;

        addInfoRow(panel, g, 0, "Mã tài liệu:", document.getDocumentCode());
        addInfoRow(panel, g, 1, "Tiêu đề:", document.getTitle());
        addInfoRow(panel, g, 2, "Danh mục:", document.getCategoryName());
        addInfoRow(panel, g, 3, "Phòng ban:", document.getDepartmentName());
        addInfoRow(panel, g, 4, "Người tạo:", document.getCreatedByName());
        addInfoRow(panel, g, 5, "Ngày tạo:", DateTimeUtils.formatDateTime(document.getCreatedAt()));
        addInfoRow(panel, g, 6, "Cập nhật gần nhất:", DateTimeUtils.formatDateTime(document.getUpdatedAt()));
        addInfoRow(panel, g, 7, "Mô tả:", document.getDescription() == null ? "—" : document.getDescription());
        return panel;
    }

    private void addInfoRow(JPanel p, GridBagConstraints g, int row, String label, String value) {
        g.gridx = 0;
        g.gridy = row;
        g.weightx = 0.25;
        JLabel l = new JLabel(label);
        l.setFont(AppFonts.BODY_BOLD);
        l.setForeground(AppColors.TEXT_SECONDARY);
        p.add(l, g);

        g.gridx = 1;
        g.weightx = 0.75;
        JLabel v = new JLabel("<html><body style='width:420px'>" + value + "</body></html>");
        v.setFont(AppFonts.BODY);
        v.setForeground(AppColors.TEXT_PRIMARY);
        p.add(v, g);
    }

    private JPanel buildVersionsTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(AppColors.SURFACE);
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        boolean canEdit = ServiceFactory.getInstance().permissionService
                .canEdit(SessionManager.getCurrentUser(), document);

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        toolbar.setOpaque(false);

        JButton btnUpload = ActionButton.primary("Tải lên phiên bản mới", VectorIcons.Type.UPLOAD);
        btnUpload.setEnabled(canEdit);
        btnUpload.addActionListener(e -> {
            UploadDocumentDialog dlg = new UploadDocumentDialog(this, document);
            dlg.setVisible(true);
            if (dlg.isUploaded()) {
                changed = true;
                loadVersions();
            }
        });

        JButton btnDownload = ActionButton.secondary("Tải xuống", VectorIcons.Type.DOWNLOAD);
        btnDownload.addActionListener(e -> downloadSelected());

        JButton btnOpen = ActionButton.secondary("Mở tệp", VectorIcons.Type.EYE);
        btnOpen.addActionListener(e -> openSelected());

        JButton btnRestore = ActionButton.secondary("Khôi phục bản này", VectorIcons.Type.REFRESH);
        btnRestore.setEnabled(canEdit);
        btnRestore.addActionListener(e -> restoreSelected());

        toolbar.add(btnUpload);
        toolbar.add(btnDownload);
        toolbar.add(btnOpen);
        toolbar.add(btnRestore);

        panel.add(toolbar, BorderLayout.NORTH);
        panel.add(StyledTable.wrap(versionTable), BorderLayout.CENTER);
        return panel;
    }

    private void loadVersions() {
        versionModel.setRowCount(0);
        versions = ServiceFactory.getInstance().fileVersionService.findVersions(document.getDocumentId());
        for (DocumentVersion v : versions) {
            versionModel.addRow(new Object[]{
                    "v" + v.getVersionNumber(),
                    v.getFileName(),
                    v.getFileType(),
                    FileUtils.formatSize(v.getFileSize()),
                    v.getUpdatedByName(),
                    DateTimeUtils.formatDateTime(v.getCreatedAt()),
                    v.getChangeNote()
            });
        }
    }

    private DocumentVersion getSelectedVersion() {
        int row = versionTable.getSelectedModelRow();
        if (row < 0 || row >= versions.size()) {
            DialogUtils.warn(this, "Vui lòng chọn một phiên bản trong bảng.");
            return null;
        }
        return versions.get(row);
    }

    private void downloadSelected() {
        DocumentVersion v = getSelectedVersion();
        if (v == null) return;
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new java.io.File(v.getFileName()));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                ServiceFactory.getInstance().fileVersionService.downloadVersion(
                        document.getDocumentId(), v, chooser.getSelectedFile().toPath());
                DialogUtils.info(this, "Đã tải xuống tệp thành công!");
            } catch (Exception ex) {
                DialogUtils.error(this, ex.getMessage());
            }
        }
    }

    private void openSelected() {
        DocumentVersion v = getSelectedVersion();
        if (v == null) return;
        try {
            FileUtils.openFile(v.getFilePath());
        } catch (Exception ex) {
            DialogUtils.warn(this, ex.getMessage());
        }
    }

    private void restoreSelected() {
        DocumentVersion v = getSelectedVersion();
        if (v == null) return;
        if (DialogUtils.confirm(this, "Khôi phục phiên bản v" + v.getVersionNumber() + " thành phiên bản mới nhất?")) {
            try {
                ServiceFactory.getInstance().fileVersionService.restoreVersion(document.getDocumentId(), v.getVersionId());
                changed = true;
                loadVersions();
                DialogUtils.info(this, "Đã khôi phục thành phiên bản mới!");
            } catch (Exception ex) {
                DialogUtils.error(this, ex.getMessage());
            }
        }
    }

    public boolean isChanged() {
        return changed;
    }
}
