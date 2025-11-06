package com.liss4.backend.image;

import com.liss4.backend.aoi.dto.ApiResponse;
import com.liss4.backend.image.dto.ImageDto;
import com.liss4.backend.image.dto.ImageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/image")
public class ImageController {

    private final SatelliteImageService service;

    public ImageController(SatelliteImageService service) { this.service = service; }

    @PostMapping
    public ResponseEntity<ApiResponse<ImageDto>> create(@RequestBody ImageRequest request) {
        if (request.getAoiId() == null || request.getCaptureDate() == null || request.getFilePath() == null) {
            return ResponseEntity.badRequest().body(ApiResponse.error("aoiId, captureDate, filePath are required"));
        }
        try {
            LocalDate date = LocalDate.parse(request.getCaptureDate());
            SatelliteImage si = service.create(
                    request.getAoiId(),
                    date,
                    request.getSource(),
                    request.getFilePath(),
                    request.getCloudCover(),
                    request.getBbox()
            );
            ImageDto dto = new ImageDto(
                    si.getId(), si.getAoi().getId(), si.getCaptureDate(), si.getSource(), si.getFilePath(), si.getCloudCover(), si.getCreatedAt()
            );
            return ResponseEntity.ok(ApiResponse.success(dto));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ImageDto>>> list(@RequestParam(name = "aoiId") Long aoiId) {
        List<ImageDto> list = service.listByAoi(aoiId).stream()
                .map(si -> new ImageDto(si.getId(), si.getAoi().getId(), si.getCaptureDate(), si.getSource(), si.getFilePath(), si.getCloudCover(), si.getCreatedAt()))
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success(list));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ImageDto>> get(@PathVariable Long id) {
        SatelliteImage si = service.get(id);
        if (si == null) return ResponseEntity.status(404).body(ApiResponse.error("Image not found"));
        return ResponseEntity.ok(ApiResponse.success(new ImageDto(si.getId(), si.getAoi().getId(), si.getCaptureDate(), si.getSource(), si.getFilePath(), si.getCloudCover(), si.getCreatedAt())));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        SatelliteImage si = service.get(id);
        if (si == null) return ResponseEntity.status(404).body(ApiResponse.error("Image not found"));
        service.delete(id);
        return ResponseEntity.ok(new ApiResponse<>("success", null, ""));
    }
}