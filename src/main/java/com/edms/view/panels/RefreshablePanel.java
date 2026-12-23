package com.edms.view.panels;

/**
 * Giao diện chung cho 9 màn hình chính trong CardLayout của MainFrame.
 * Mỗi khi chuyển tab, MainFrame sẽ tự động gọi refreshData() để cập nhật số liệu mới nhất.
 */
public interface RefreshablePanel {
    void refreshData();
}
