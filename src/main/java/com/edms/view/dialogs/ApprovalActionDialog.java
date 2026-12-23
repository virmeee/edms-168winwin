package com.edms.view.dialogs;

import com.edms.model.Approval;
import com.edms.service.ServiceFactory;
import com.edms.utils.DialogUtils;
import com.edms.view.components.ActionButton;
import com.edms.view.components.VectorIcons;
import com.edms.view.theme.AppColors;
import com.edms.view.theme.AppFonts;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/**
 * Phụ trách: Thành viên 5 (TV5) - Hộp thoại xử lý phê duyệt / từ chối tài liệu.
 */
public class ApprovalActionDialog extends JDialog {

    private final Approval approval;
    private final JTextArea commentArea = new JTextArea(4, 24);
    private boolean processed = false;

    public ApprovalActionDialog(Window owner, Approval approval) {
        super(owner, "Xử lý phê duyệt — " + approval.getDocumentCode(), ModalityType.APPLICATION_MODAL);
        this.approval = approval;
        setSize(480, 320);
        setLocationRelativeTo(owner);
        setResizable(false);
        getContentPane().setBackground(AppColors.SURFACE);

        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setOpaque(false);
        content.setBorder(new EmptyBorder(18, 22, 12, 22));

        JPanel info = new JPanel(new GridLayout(3, 1, 0, 4));
        info.setOpaque(false);
        JLabel docLbl = new JLabel("Tài liệu: " + approval.getDocumentCode() + " - " + approval.getDocumentTitle());
        docLbl.setFont(AppFonts.BODY_BOLD);
        docLbl.setForeground(AppColors.TEXT_PRIMARY);
        JLabel subLbl = new JLabel("Người gửi duyệt: " + approval.getSubmittedByName());
        subLbl.setFont(AppFonts.SMALL);
        subLbl.setForeground(AppColors.TEXT_SECONDARY);
        JLabel noteLbl = new JLabel("Ghi chú gửi duyệt: " + (approval.getComments() == null ? "—" : approval.getComments()));
        noteLbl.setFont(AppFonts.SMALL);
        noteLbl.setForeground(AppColors.TEXT_MUTED);
        info.add(docLbl);
        info.add(subLbl);
        info.add(noteLbl);

        JPanel commentBox = new JPanel(new BorderLayout(0, 6));
        commentBox.setOpaque(false);
        JLabel lbl = new JLabel("Nhận xét / Lý do từ chối:");
        lbl.setFont(AppFonts.BODY_BOLD);
        lbl.setForeground(AppColors.TEXT_SECONDARY);
        commentArea.setLineWrap(true);
        commentArea.setWrapStyleWord(true);
        commentBox.add(lbl, BorderLayout.NORTH);
        commentBox.add(new JScrollPane(commentArea), BorderLayout.CENTER);

        content.add(info, BorderLayout.NORTH);
        content.add(commentBox, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 12));
        footer.setBackground(AppColors.SURFACE_ALT);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, AppColors.BORDER));

        JButton btnCancel = ActionButton.secondary("Đóng", null);
        btnCancel.addActionListener(e -> dispose());
        JButton btnReject = ActionButton.danger("Từ chối", VectorIcons.Type.TRASH);
        btnReject.addActionListener(e -> onReject());
        JButton btnApprove = ActionButton.success("Phê duyệt", VectorIcons.Type.CHECK);
        btnApprove.addActionListener(e -> onApprove());

        footer.add(btnCancel);
        footer.add(btnReject);
        footer.add(btnApprove);

        add(content, BorderLayout.CENTER);
        add(footer, BorderLayout.SOUTH);
    }

    private void onApprove() {
        try {
            ServiceFactory.getInstance().approvalService.approve(approval.getApprovalId(), commentArea.getText().trim());
            DialogUtils.info(this, "Đã phê duyệt tài liệu!");
            processed = true;
            dispose();
        } catch (Exception ex) {
            DialogUtils.error(this, ex.getMessage());
        }
    }

    private void onReject() {
        try {
            ServiceFactory.getInstance().approvalService.reject(approval.getApprovalId(), commentArea.getText().trim());
            DialogUtils.info(this, "Đã từ chối phê duyệt tài liệu!");
            processed = true;
            dispose();
        } catch (Exception ex) {
            DialogUtils.error(this, ex.getMessage());
        }
    }

    public boolean isProcessed() {
        return processed;
    }
}
