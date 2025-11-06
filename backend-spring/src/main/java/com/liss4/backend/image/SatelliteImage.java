package com.liss4.backend.image;

import com.liss4.backend.aoi.Aoi;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.locationtech.jts.geom.Geometry;

import java.sql.Timestamp;
import java.time.LocalDate;

@Entity
@Table(name = "satellite_image")
public class SatelliteImage {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "aoi_id", nullable = false)
    private Aoi aoi;

    private LocalDate captureDate;

    private String source;

    private String filePath;

    private Double cloudCover;

    @Column(name = "bbox_geom", columnDefinition = "geometry(Geometry,4326)")
    private Geometry bboxGeom;

    @CreationTimestamp
    private Timestamp createdAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Aoi getAoi() { return aoi; }
    public void setAoi(Aoi aoi) { this.aoi = aoi; }

    public LocalDate getCaptureDate() { return captureDate; }
    public void setCaptureDate(LocalDate captureDate) { this.captureDate = captureDate; }

    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }

    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }

    public Double getCloudCover() { return cloudCover; }
    public void setCloudCover(Double cloudCover) { this.cloudCover = cloudCover; }

    public Geometry getBboxGeom() { return bboxGeom; }
    public void setBboxGeom(Geometry bboxGeom) { this.bboxGeom = bboxGeom; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}