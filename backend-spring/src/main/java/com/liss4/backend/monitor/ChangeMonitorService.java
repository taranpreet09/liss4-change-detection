package com.liss4.backend.monitor;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.liss4.backend.aoi.Aoi;
import com.liss4.backend.aoi.AoiRepository;
import com.liss4.backend.alert.AlertService;
import com.liss4.backend.image.SatelliteImage;
import com.liss4.backend.image.SatelliteImageRepository;
import com.liss4.backend.process.ChangeEvent;
import com.liss4.backend.process.ChangeEventRepository;
import org.locationtech.jts.io.WKTWriter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.*;

@Service
public class ChangeMonitorService {
    private final AoiRepository aoiRepo;
    private final SatelliteImageRepository imageRepo;
    private final ChangeEventRepository changeRepo;
    private final AlertService alertService;
    private final WebClient webClient;

    @Value("${CHANGE_ALERT_THRESHOLD:2.0}")
    private double thresholdSqKm;

    public ChangeMonitorService(AoiRepository aoiRepo, SatelliteImageRepository imageRepo, ChangeEventRepository changeRepo, AlertService alertService, WebClient.Builder webClientBuilder) {
        this.aoiRepo = aoiRepo;
        this.imageRepo = imageRepo;
        this.changeRepo = changeRepo;
        this.alertService = alertService;
        this.webClient = webClientBuilder.baseUrl("http://fastapi:8000").build();
    }

    @Scheduled(cron = "${MONITOR_INTERVAL_CRON:0 0 */6 * * *}")
    public void scheduledRun() { runOnce(); }

    public void runOnce() {
        List<Aoi> aois = aoiRepo.findAll();
        for (Aoi aoi : aois) {
            List<SatelliteImage> imgs = imageRepo.findByAoi(aoi);
            imgs.sort(Comparator.comparing(SatelliteImage::getCaptureDate));
            if (imgs.size() < 2) continue;
            SatelliteImage before = imgs.get(imgs.size()-2);
            SatelliteImage after = imgs.get(imgs.size()-1);
            if (changeRepo.existsByAoiAndBeforeImageIdAndAfterImageId(aoi, before.getId(), after.getId())) continue;
            try {
                WKTWriter w = new WKTWriter();
                Map<String,Object> payload = new HashMap<>();
                payload.put("aoi_id", aoi.getId());
                payload.put("before_path", before.getFilePath());
                payload.put("after_path", after.getFilePath());
                payload.put("aoi_wkt", w.write(aoi.getGeometry()));
                Map resp = this.webClient.post().uri("/process/ndvi").contentType(MediaType.APPLICATION_JSON).bodyValue(payload).retrieve().bodyToMono(Map.class).block();
                ChangeEvent ce = new ChangeEvent();
                ce.setAoi(aoi); ce.setBeforeImage(before); ce.setAfterImage(after); ce.setMethod("NDVI_DIFF");
                if (resp != null && resp.get("change_area")!=null) ce.setChangeArea(Double.valueOf(resp.get("change_area").toString()));
                if (resp != null) ce.setOutputPath((String) resp.get("output_path"));
                ce = changeRepo.save(ce);
                if (ce.getChangeArea()!=null && ce.getChangeArea() > thresholdSqKm) {
                    String msg = String.format("AOI %d changed %.2f sq km between %s and %s.", aoi.getId(), ce.getChangeArea(), before.getCaptureDate(), after.getCaptureDate());
                    alertService.createAndSend(aoi, ce, msg);
                }
            } catch (Exception ignored) {}
        }
    }
}

@RestController
@RequestMapping("/api/monitor")
class MonitorController {
    private final ChangeMonitorService service;
    public MonitorController(ChangeMonitorService service) { this.service = service; }
    @PostMapping("/run")
    public Map<String, String> run() { service.runOnce(); return Map.of("status","OK"); }
}