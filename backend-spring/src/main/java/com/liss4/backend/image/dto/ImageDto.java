package com.liss4.backend.image.dto;

import java.time.LocalDate;
import java.sql.Timestamp;

public class ImageDto {
    private Long id;
    private Long aoiId;
    private LocalDate captureDate;
    private String source;
    private String filePath;
    private Double cloudCover;
    private Timestamp createdAt;

    public ImageDto() {}

    public ImageDto(Long id, Long aoiId, LocalDate captureDate, String source, String filePath, Double cloudCover, Timestamp createdAt) {
        this.id = id;
        this.aoiId = aoiId;
        this.captureDate = captureDate;
        this.source = source;
        this.filePath = filePath;
        this.cloudCover = cloudCover;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getAoiId() { return aoiId; }
    public void setAoiId(Long aoiId) { this.aoiId = aoiId; }
    public LocalDate getCaptureDate() { return captureDate; }
    public void setCaptureDate(LocalDate captureDate) { this.captureDate = captureDate; }
    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }
    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }
    public Double getCloudCover() { return cloudCover; }
    public void setCloudCover(Double cloudCover) { this.cloudCover = cloudCover; }
    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}