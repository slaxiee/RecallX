package com.recallx.model;

import java.time.LocalDateTime;

public class AppInfo {
    private int infoId;
    private Integer adminId;
    private String infoType;
    private String title;
    private String content;
    private LocalDateTime lastUpdated;

    public int getInfoId() { return infoId; }
    public void setInfoId(int infoId) { this.infoId = infoId; }
    public Integer getAdminId() { return adminId; }
    public void setAdminId(Integer adminId) { this.adminId = adminId; }
    public String getInfoType() { return infoType; }
    public void setInfoType(String infoType) { this.infoType = infoType; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public LocalDateTime getLastUpdated() { return lastUpdated; }
    public void setLastUpdated(LocalDateTime lastUpdated) { this.lastUpdated = lastUpdated; }
}
