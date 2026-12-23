package com.edms.view.dialogs;

import com.edms.model.Document;
import com.edms.model.User;
import com.edms.service.ServiceFactory;
import com.edms.utils.DialogUtils;
import com.edms.utils.SessionManager;
import com.edms.view.components.ActionButton;
import com.edms.view.components.VectorIcons;
import com.edms.view.theme.AppColors;
import com.edms.view.theme.AppFonts;
import java.awt.*;
import java.time.LocalDateTime;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/**
 * Phụ trách: Thành viên 4 (TV4) - Hộp thoại chia sẻ tài liệu.
 */
public class ShareDocumentDialog extends JDialog {

    private final JComboBox<Document> docBox = new JComboBox<>();
    private final JComboBox<User> userBox = new JComboBox<>();
    private final JComboBox<String> expiryBox = new JComboBox<>(new String[]{
            "Không giới hạn", "7 ngày", "30 ngày", "90 ngày"
    });
    private boolean shared = false;

    public ShareDocumentDialog(Window owner, Document preselectedDoc) {
        super(owner, "Chia sẻ tài liệu", ModalityType.APPLICATION_MODAL);
        setSize(470, 290);
        setLocationRelativeTo(owner);
        setResizable(false);
        getContentPane().setBackground(AppColors.SURFACE);

        ServiceFactory sf = ServiceFactory.getInstance();
        for (Document d : sf.documentService.findVisibleDocuments()) {
            docBox.addItem(d);
            if (preselectedDoc != null && d.getDocumentId() == preselectedDoc.getDocumentId()) {
                docBox.setSelectedItem(d);
            }
        }
        User current = SessionManager.getCurrentUser();
        for (User u : sf.userService.findAll()) {
            if (current != null && u.getUserId() == current.getUserId()) continue;
            if (!u.isActive()) continue;
            userBox.addItem(u);
        }

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        form.setBorder(new EmptyBorder(18, 22, 12, 22));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(8, 4, 8, 4);
        g.fill = GridBagConstraints.HORIZONTAL;

        addRow(form, g, 0, "Tài liệu:", docBox);
        addRow(form, g, 1, "Chia sẻ cho:", userBox);
        addRow(form, g, 2, "Thời hạn:", expiryBox);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 12));
        footer.setBackground(AppColors.SURFACE_ALT);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, AppColors.BORDER));
        JButton btnCancel = ActionButton.secondary("Hủy", null);
        btnCancel.addActionListener(e -> dispose());
        JButton btnShare = ActionButton.primary("Chia sẻ ngay", VectorIcons.Type.SHARE);
        btnShare.addActionListener(e -> doShare());
        footer.add(btnCancel);
        footer.add(btnShare);

        add(form, BorderLayout.CENTER);
        add(footer, BorderLayout.SOUTH);
    }

    private void addRow(JPanel panel, GridBagConstraints g, int row, String label, JComponent field) {
        g.gridx = 0;
        g.gridy = row;
        g.weightx = 0;
        JLabel lbl = new JLabel(label);
        lbl.setFont(AppFonts.BODY_BOLD);
        lbl.setForeground(AppColors.TEXT_SECONDARY);
        panel.add(lbl, g);
        g.gridx = 1;
        g.weightx = 1;
        field.setPreferredSize(new Dimension(260, 34));
        panel.add(field, g);
    }

    private void doShare() {
        Document doc = (Document) docBox.getSelectedItem();
        User target = (User) userBox.getSelectedItem();
        if (doc == null || target == null) {
            DialogUtils.warn(this, "Vui lòng chọn tài liệu và người nhận.");
            return;
        }
        LocalDateTime expiresAt = switch (expiryBox.getSelectedIndex()) {
            case 1 -> LocalDateTime.now().plusDays(7);
            case 2 -> LocalDateTime.now().plusDays(30);
            case 3 -> LocalDateTime.now().plusDays(90);
            default -> null;
        };
        try {
            ServiceFactory.getInstance().shareService.share(doc.getDocumentId(), target.getUserId(), expiresAt);
            DialogUtils.info(this, "Đã chia sẻ tài liệu cho " + target.getFullName() + "!");
            shared = true;
            dispose();
        } catch (Exception ex) {
            DialogUtils.error(this, ex.getMessage());
        }
    }

    public boolean isShared() {
        return shared;
    }
}
