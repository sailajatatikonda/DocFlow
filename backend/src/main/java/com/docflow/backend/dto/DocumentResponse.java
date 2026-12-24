
package com.docflow.backend.dto;

import java.time.LocalDateTime;

public class DocumentResponse {

    private Long id;
    private String title;
    private String category;
    private String fileName;
    private String status;
    private String remarks;
    private LocalDateTime uploadedAt;

    public DocumentResponse(Long id, String title, String category,
                            String fileName, String status,
                            String remarks, LocalDateTime uploadedAt) {

        this.id = id;
        this.title = title;
        this.category = category;
        this.fileName = fileName;
        this.status = status;
        this.remarks = remarks;
        this.uploadedAt = uploadedAt;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getCategory() {
        return category;
    }

    public String getFileName() {
        return fileName;
    }

    public String getStatus() {
        return status;
    }

    public String getRemarks() {
        return remarks;
    }

    public LocalDateTime getUploadedAt() {
        return uploadedAt;
    }
}
