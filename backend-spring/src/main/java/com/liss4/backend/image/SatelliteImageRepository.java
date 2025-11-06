package com.liss4.backend.image;

import com.liss4.backend.aoi.Aoi;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SatelliteImageRepository extends JpaRepository<SatelliteImage, Long> {
    List<SatelliteImage> findByAoi(Aoi aoi);
}