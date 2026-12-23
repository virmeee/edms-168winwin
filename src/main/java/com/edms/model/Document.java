package com.edms.model;

import java.time.LocalDateTime;

public class Document {
    private int documentId;
    private String documentCode;
    private String title;
    private String description;
    private Integer categoryId;
    private String categoryName;
    private Integer departmentId;
    private String departmentName;
    private int createdBy;
    private String createdByName;
    private DocumentStatus status = DocumentStatus.DRAFT;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    // Thông tin tệp phiên bản mới nhất (tiện hiển thị bảng)
    private String latestFileType;
    private long latestFileSize;
    private int latestVersionNumber;

    public Document() {
    }

    public int getDocumentId() {
        return documentId;
    }

    public void setDocumentId(int documentId) {
        this.documentId = documentId;
    }

    public String getDocumentCode() {
        return documentCode;
    }

    public void setDocumentCode(String documentCode) {
        this.documentCode = documentCode;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Integer categoryId) {
        this.categoryId = categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public Integer getDepartmentId() {
        return departmentId;
    }

    public void setDepartmentId(Integer departmentId) {
        this.departmentId = departmentId;
    }

    public String getDepartmentName() {
        return departmentName;
    }

    public void setDepartmentName(String departmentName) {
        this.departmentName = departmentName;
    }

    public int getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(int createdBy) {
        this.createdBy = createdBy;
    }

    public String getCreatedByName() {
        return createdByName;
    }

    public void setCreatedByName(String createdByName) {
        this.createdByName = createdByName;
    }

    public DocumentStatus getStatus() {
        return status;
    }

    public void setStatus(DocumentStatus status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getLatestFileType() {
        return latestFileType;
    }

    public void setLatestFileType(String latestFileType) {
        this.latestFileType = latestFileType;
    }

    public long getLatestFileSize() {
        return latestFileSize;
    }

    public void setLatestFileSize(long latestFileSize) {
        this.latestFileSize = latestFileSize;
    }

    public int getLatestVersionNumber() {
        return latestVersionNumber;
    }

    public void setLatestVersionNumber(int latestVersionNumber) {
        this.latestVersionNumber = latestVersionNumber;
    }

    @Override
    public String toString() {
        return documentCode + " - " + title;
    }
}
