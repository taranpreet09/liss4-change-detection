package com.liss4.backend.aoi;

import com.fasterxml.jackson.databind.JsonNode;
import com.liss4.backend.aoi.dto.ApiResponse;
import com.liss4.backend.aoi.dto.AoiDto;
import com.liss4.backend.aoi.dto.AoiRequest;
import org.locationtech.jts.geom.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/aoi")
public class AoiController {

    private final AoiService service;

    public AoiController(AoiService service) { this.service = service; }

    @PostMapping
    public ResponseEntity<ApiResponse<AoiDto>> create(@RequestBody AoiRequest request) {
        if (request.getName() == null || request.getName().isBlank()) {
            return ResponseEntity.badRequest().body(ApiResponse.error("name is required"));
        }
        JsonNode geomNode = request.getGeometry();
        if (geomNode == null) {
            return ResponseEntity.badRequest().body(ApiResponse.error("geometry is required"));
        }
        try {
            if (!geomNode.has("type") || !"Polygon".equalsIgnoreCase(geomNode.get("type").asText())) {
                return ResponseEntity.badRequest().body(ApiResponse.error("Only Polygon geometry is supported"));
            }
            JsonNode coords = geomNode.get("coordinates");
            if (coords == null || !coords.isArray() || coords.size() == 0) {
                return ResponseEntity.badRequest().body(ApiResponse.error("Invalid coordinates"));
            }
            // First linear ring
            JsonNode ring = coords.get(0);
            List<Coordinate> coordinateList = new ArrayList<>();
            for (JsonNode pt : ring) {
                if (!pt.isArray() || pt.size() < 2) {
                    return ResponseEntity.badRequest().body(ApiResponse.error("Invalid coordinate pair"));
                }
                double lon = pt.get(0).asDouble();
                double lat = pt.get(1).asDouble();
                coordinateList.add(new Coordinate(lon, lat));
            }
            // Ensure closed ring
            if (!coordinateList.get(0).equals2D(coordinateList.get(coordinateList.size() - 1))) {
                coordinateList.add(new Coordinate(coordinateList.get(0)));
            }
            GeometryFactory gf = new GeometryFactory(new PrecisionModel(), 4326);
            LinearRing shell = gf.createLinearRing(coordinateList.toArray(new Coordinate[0]));
            Polygon polygon = gf.createPolygon(shell, null);
            if (polygon.isEmpty()) {
                return ResponseEntity.badRequest().body(ApiResponse.error("Invalid or empty geometry"));
            }
            polygon.setSRID(4326);
            Aoi saved = service.create(request.getName(), request.getDescription(), polygon);
            AoiDto dto = new AoiDto(saved.getId(), saved.getName(), saved.getDescription(), saved.getCreatedAt());
            return ResponseEntity.ok(ApiResponse.success(dto));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error("Invalid GeoJSON: " + e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<AoiDto>>> list() {
        List<AoiDto> list = service.findAll().stream()
                .map(a -> new AoiDto(a.getId(), a.getName(), a.getDescription(), a.getCreatedAt()))
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success(list));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<AoiDto>> get(@PathVariable Long id) {
        Aoi aoi = service.findById(id);
        if (aoi == null) {
            return ResponseEntity.status(404).body(ApiResponse.error("AOI not found"));
        }
        return ResponseEntity.ok(ApiResponse.success(new AoiDto(aoi.getId(), aoi.getName(), aoi.getDescription(), aoi.getCreatedAt())));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        Aoi aoi = service.findById(id);
        if (aoi == null) {
            return ResponseEntity.status(404).body(ApiResponse.error("AOI not found"));
        }
        service.delete(id);
        return ResponseEntity.ok(new ApiResponse<>("success", null, ""));
    }
}