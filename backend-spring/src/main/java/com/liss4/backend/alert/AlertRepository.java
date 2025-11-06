package com.liss4.backend.alert;

import com.liss4.backend.aoi.Aoi;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AlertRepository extends JpaRepository<Alert, Long> {
    List<Alert> findTop20ByOrderBySentAtDesc();
    List<Alert> findByAoiOrderBySentAtDesc(Aoi aoi);
}