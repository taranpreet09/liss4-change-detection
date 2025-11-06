package com.liss4.backend.process;

import com.liss4.backend.aoi.Aoi;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ChangeEventRepository extends JpaRepository<ChangeEvent, Long> {
    List<ChangeEvent> findByAoi(Aoi aoi);
    boolean existsByAoiAndBeforeImageIdAndAfterImageId(Aoi aoi, Long beforeImageId, Long afterImageId);
    ChangeEvent findTopByAoiOrderByCreatedAtDesc(Aoi aoi);
}
