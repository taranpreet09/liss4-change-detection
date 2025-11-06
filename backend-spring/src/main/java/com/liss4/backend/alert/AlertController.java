package com.liss4.backend.alert;

import com.liss4.backend.aoi.dto.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/alerts")
public class AlertController {
    private final AlertRepository repo;

    public AlertController(AlertRepository repo) { this.repo = repo; }

    @GetMapping
    public ResponseEntity<ApiResponse<?>> list() {
        return ResponseEntity.ok(ApiResponse.success(repo.findTop20ByOrderBySentAtDesc()));
    }
}