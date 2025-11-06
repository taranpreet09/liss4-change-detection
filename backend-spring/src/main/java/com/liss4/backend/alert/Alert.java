package com.liss4.backend.alert;

import com.liss4.backend.aoi.Aoi;
import com.liss4.backend.process.ChangeEvent;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.sql.Timestamp;

@Entity
@Table(name = "alert")
public class Alert {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "aoi_id", nullable = false)
    private Aoi aoi;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "change_event_id", nullable = false)
    private ChangeEvent changeEvent;

    @Column(length = 1000)
    private String message;

    @CreationTimestamp
    private Timestamp sentAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Aoi getAoi() { return aoi; }
    public void setAoi(Aoi aoi) { this.aoi = aoi; }
    public ChangeEvent getChangeEvent() { return changeEvent; }
    public void setChangeEvent(ChangeEvent changeEvent) { this.changeEvent = changeEvent; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public Timestamp getSentAt() { return sentAt; }
    public void setSentAt(Timestamp sentAt) { this.sentAt = sentAt; }
}