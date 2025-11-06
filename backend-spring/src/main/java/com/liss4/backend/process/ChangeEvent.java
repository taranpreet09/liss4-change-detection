package com.liss4.backend.process;

import com.liss4.backend.aoi.Aoi;
import com.liss4.backend.image.SatelliteImage;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.sql.Timestamp;

@Entity
@Table(name = "change_event")
public class ChangeEvent {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "aoi_id", nullable = false)
    private Aoi aoi;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "before_image_id", nullable = false)
    private SatelliteImage beforeImage;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "after_image_id", nullable = false)
    private SatelliteImage afterImage;

    private String method; // NDVI_DIFF

    private Double changeArea; // sq km

    private String outputPath;

    @CreationTimestamp
    private Timestamp createdAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Aoi getAoi() { return aoi; }
    public void setAoi(Aoi aoi) { this.aoi = aoi; }
    public SatelliteImage getBeforeImage() { return beforeImage; }
    public void setBeforeImage(SatelliteImage beforeImage) { this.beforeImage = beforeImage; }
    public SatelliteImage getAfterImage() { return afterImage; }
    public void setAfterImage(SatelliteImage afterImage) { this.afterImage = afterImage; }
    public String getMethod() { return method; }
    public void setMethod(String method) { this.method = method; }
    public Double getChangeArea() { return changeArea; }
    public void setChangeArea(Double changeArea) { this.changeArea = changeArea; }
    public String getOutputPath() { return outputPath; }
    public void setOutputPath(String outputPath) { this.outputPath = outputPath; }
    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}