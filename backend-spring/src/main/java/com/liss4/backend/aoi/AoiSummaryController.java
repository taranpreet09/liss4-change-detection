package com.liss4.backend.aoi;

import com.liss4.backend.aoi.dto.ApiResponse;
import com.liss4.backend.process.ChangeEvent;
import com.liss4.backend.process.ChangeEventRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/aoi/summary")
public class AoiSummaryController {
    private final AoiRepository aoiRepo;
    private final ChangeEventRepository changeRepo;

    public AoiSummaryController(AoiRepository aoiRepo, ChangeEventRepository changeRepo) {
        this.aoiRepo = aoiRepo;
        this.changeRepo = changeRepo;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<Map<String,Object>>>> list() {
        List<Map<String,Object>> out = aoiRepo.findAll().stream().map(a -> {
            ChangeEvent last = changeRepo.findTopByAoiOrderByCreatedAtDesc(a);
            java.util.Map<String,Object> m = new java.util.LinkedHashMap<>();
            m.put("id", a.getId());
            m.put("name", a.getName());
            m.put("lastChangeArea", last!=null? last.getChangeArea(): null);
            m.put("lastUpdated", last!=null? last.getCreatedAt(): null);
            return m;
        }).collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success(out));
    }
}