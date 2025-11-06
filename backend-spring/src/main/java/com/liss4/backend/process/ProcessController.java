package com.liss4.backend.process;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.liss4.backend.aoi.Aoi;
import com.liss4.backend.aoi.AoiRepository;
import com.liss4.backend.aoi.dto.ApiResponse;
import com.liss4.backend.image.SatelliteImage;
import com.liss4.backend.image.SatelliteImageRepository;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.io.WKTWriter;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/process")
public class ProcessController {

    private final SatelliteImageRepository imageRepo;
    private final AoiRepository aoiRepo;
    private final ChangeEventRepository changeRepo;
    private final WebClient webClient;

    public ProcessController(SatelliteImageRepository imageRepo, AoiRepository aoiRepo, ChangeEventRepository changeRepo, WebClient.Builder webClientBuilder) {
        this.imageRepo = imageRepo;
        this.aoiRepo = aoiRepo;
        this.changeRepo = changeRepo;
        this.webClient = webClientBuilder.baseUrl("http://fastapi:8000").build();
    }

    @PostMapping("/change")
    public ResponseEntity<ApiResponse<Map<String, Object>>> runChange(@RequestBody Map<String, Object> req) {
        try {
            Long aoiId = ((Number) req.get("aoiId")).longValue();
            Long beforeId = ((Number) req.get("beforeImageId")).longValue();
            Long afterId = ((Number) req.get("afterImageId")).longValue();
            Aoi aoi = aoiRepo.findById(aoiId).orElseThrow();
            SatelliteImage before = imageRepo.findById(beforeId).orElseThrow();
            SatelliteImage after = imageRepo.findById(afterId).orElseThrow();

            // Build payload for ML: use file paths and AOI polygon as GeoJSON
            WKTWriter writer = new WKTWriter();
            Geometry geom = aoi.getGeometry();
            String aoiWkt = writer.write(geom);
            Map<String, Object> payload = new HashMap<>();
            payload.put("aoi_id", aoiId);
            payload.put("before_path", before.getFilePath());
            payload.put("after_path", after.getFilePath());
            payload.put("aoi_wkt", aoiWkt);

            Map resp = this.webClient.post().uri("/process/ndvi")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(payload)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();

            // Save change event
            ChangeEvent ce = new ChangeEvent();
            ce.setAoi(aoi);
            ce.setBeforeImage(before);
            ce.setAfterImage(after);
            ce.setMethod("NDVI_DIFF");
            if (resp.get("change_area") != null)
                ce.setChangeArea(Double.valueOf(resp.get("change_area").toString()));
            ce.setOutputPath((String) resp.get("output_path"));
            changeRepo.save(ce);

            Map<String, Object> out = new HashMap<>();
            out.put("id", ce.getId());
            out.put("aoi_id", aoiId);
            out.put("change_area", ce.getChangeArea());
            out.put("output_path", ce.getOutputPath());
            return ResponseEntity.ok(ApiResponse.success(out));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
}