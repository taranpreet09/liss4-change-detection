package com.liss4.backend.image.dto;

public class ImageRequest {
    private Long aoiId;
    private String captureDate; // yyyy-MM-dd
    private String source;
    private String filePath;
    private Double cloudCover;
    private double[] bbox; // [minx,miny,maxx,maxy] optional

    public Long getAoiId() { return aoiId; }
    public void setAoiId(Long aoiId) { this.aoiId = aoiId; }
    public String getCaptureDate() { return captureDate; }
    public void setCaptureDate(String captureDate) { this.captureDate = captureDate; }
    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }
    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }
    public Double getCloudCover() { return cloudCover; }
    public void setCloudCover(Double cloudCover) { this.cloudCover = cloudCover; }
    public double[] getBbox() { return bbox; }
    public void setBbox(double[] bbox) { this.bbox = bbox; }
}