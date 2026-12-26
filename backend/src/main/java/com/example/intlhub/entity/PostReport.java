package com.example.intlhub.entity;

import java.time.LocalDateTime;

// AI-assisted: one row of the post_report table (the last four fields come from joins)
public class PostReport {
    private Long id;
    private Long postId;
    private Long reporterId;
    private String reason;
    private String status;
    private LocalDateTime createdAt;
    private String postTitle;
    private String postStatus;
    private String postAuthorName;
    private String reporterName;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getPostId() { return postId; }
    public void setPostId(Long postId) { this.postId = postId; }
    public Long getReporterId() { return reporterId; }
    public void setReporterId(Long reporterId) { this.reporterId = reporterId; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public String getPostTitle() { return postTitle; }
    public void setPostTitle(String postTitle) { this.postTitle = postTitle; }
    public String getPostStatus() { return postStatus; }
    public void setPostStatus(String postStatus) { this.postStatus = postStatus; }
    public String getPostAuthorName() { return postAuthorName; }
    public void setPostAuthorName(String postAuthorName) { this.postAuthorName = postAuthorName; }
    public String getReporterName() { return reporterName; }
    public void setReporterName(String reporterName) { this.reporterName = reporterName; }
}
