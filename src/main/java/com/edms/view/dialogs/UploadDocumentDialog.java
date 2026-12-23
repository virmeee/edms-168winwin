package com.edms.view.dialogs;

import com.edms.model.Document;
import com.edms.service.ServiceFactory;
import com.edms.utils.DialogUtils;
import com.edms.utils.FileUtils;
import com.edms.utils.ValidationUtils;
import com.edms.view.components.ActionButton;
import com.edms.view.components.VectorIcons;
import com.edms.view.theme.AppColors;
import com.edms.view.theme.AppFonts;
import java.awt.*;
import java.io.File;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/**
 * Phụ trách: Thành viên 3 (TV3) - Hộp thoại tải tệp tài liệu lên (dùng JFileChooser).
 */
public class UploadDocumentDialog extends JDialog {

    private final JComboBox<Document> docBox = new JComboBox<>();
    private final JTextField filePathField = new JTextField(20);
    private final JTextArea noteArea = new JTextArea(3, 20);
    private File selectedFile;
    private boolean uploaded = false;

    public UploadDocumentDialog(Window owner, Document preselectedDoc) {
        super(owner, "Tải lên tệp tài liệu", ModalityType.APPLICATION_MODAL);
        setSize(520, 340);
        setLocationRelativeTo(owner);
        setResizable(false);
        getContentPane().setBackground(AppColors.SURFACE);

        for (Document d : ServiceFactory.getInstance().documentService.findVisibleDocuments()) {
            docBox.addItem(d);
            if (preselectedDoc != null && d.getDocumentId() == preselectedDoc.getDocumentId()) {
                docBox.setSelectedItem(d);
            }
        }

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        form.setBorder(new EmptyBorder(18, 22, 12, 22));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 4, 6, 4);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.NORTHWEST;

        addLabel(form, g, 0, "Chọn tài liệu *:");
        g.gridx = 1;
        g.weightx = 1;
        docBox.setPreferredSize(new Dimension(280, 34));
        form.add(docBox, g);

        addLabel(form, g, 1, "Chọn tệp *:");
        JPanel fileRow = new JPanel(new BorderLayout(6, 0));
        fileRow.setOpaque(false);
        filePathField.setEditable(false);
        filePathField.setPreferredSize(new Dimension(200, 34));
        JButton btnBrowse = ActionButton.secondary("Duyệt...", VectorIcons.Type.FOLDER);
        btnBrowse.addActionListener(e -> chooseFile());
        fileRow.add(filePathField, BorderLayout.CENTER);
        fileRow.add(btnBrowse, BorderLayout.EAST);
        g.gridx = 1;
        form.add(fileRow, g);

        g.gridx = 1;
        g.gridy = 2;
        JLabel hint = new JLabel("Định dạng: PDF, DOC/DOCX, XLS/XLSX, PPT/PPTX, TXT, JPG, PNG (tối đa 10 MB)");
        hint.setFont(AppFonts.SMALL);
        hint.setForeground(AppColors.TEXT_MUTED);
        form.add(hint, g);

        addLabel(form, g, 3, "Ghi chú phiên bản:");
        noteArea.setLineWrap(true);
        noteArea.setWrapStyleWord(true);
        JScrollPane sp = new JScrollPane(noteArea);
        sp.setPreferredSize(new Dimension(280, 72));
        g.gridx = 1;
        g.gridy = 3;
        form.add(sp, g);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 12));
        footer.setBackground(AppColors.SURFACE_ALT);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, AppColors.BORDER));
        JButton btnCancel = ActionButton.secondary("Hủy", null);
        btnCancel.addActionListener(e -> dispose());
        JButton btnUpload = ActionButton.primary("Tải lên ngay", VectorIcons.Type.UPLOAD);
        btnUpload.addActionListener(e -> doUpload());
        footer.add(btnCancel);
        footer.add(btnUpload);

        add(form, BorderLayout.CENTER);
        add(footer, BorderLayout.SOUTH);
    }

    private void addLabel(JPanel panel, GridBagConstraints g, int row, String text) {
        g.gridx = 0;
        g.gridy = row;
        g.weightx = 0;
        JLabel lbl = new JLabel(text);
        lbl.setFont(AppFonts.BODY_BOLD);
        lbl.setForeground(AppColors.TEXT_SECONDARY);
        panel.add(lbl, g);
    }

    private void chooseFile() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Chọn tệp tải lên");
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File f = chooser.getSelectedFile();
            if (!ValidationUtils.isAllowedExtension(f.getName())) {
                DialogUtils.warn(this, "Định dạng tệp không được phép!");
                return;
            }
            if (!ValidationUtils.isAllowedFileSize(f.length())) {
                DialogUtils.warn(this, "Tệp rỗng hoặc vượt quá giới hạn 10 MB!");
                return;
            }
            selectedFile = f;
            filePathField.setText(f.getName() + " (" + FileUtils.formatSize(f.length()) + ")");
        }
    }

    private void doUpload() {
        Document doc = (Document) docBox.getSelectedItem();
        if (doc == null) {
            DialogUtils.warn(this, "Vui lòng chọn tài liệu.");
            return;
        }
        if (selectedFile == null) {
            DialogUtils.warn(this, "Vui lòng chọn một tệp từ máy tính.");
            return;
        }
        try {
            ServiceFactory.getInstance().fileVersionService.uploadNewVersion(
                    doc.getDocumentId(), selectedFile.toPath(), noteArea.getText().trim());
            DialogUtils.info(this, "Tải lên phiên bản mới thành công!");
            uploaded = true;
            dispose();
        } catch (Exception ex) {
            DialogUtils.error(this, ex.getMessage());
        }
    }

    public boolean isUploaded() {
        return uploaded;
    }
}
