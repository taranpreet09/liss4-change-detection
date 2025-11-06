package com.liss4.backend.aoi;

import org.locationtech.jts.geom.Geometry;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AoiService {
    private final AoiRepository repository;

    public AoiService(AoiRepository repository) {
        this.repository = repository;
    }

    public Aoi create(String name, String description, Geometry geometry) {
        Aoi aoi = new Aoi();
        aoi.setName(name);
        aoi.setDescription(description);
        aoi.setGeometry(geometry);
        return repository.save(aoi);
    }

    public List<Aoi> findAll() { return repository.findAll(); }

    public Aoi findById(Long id) { return repository.findById(id).orElse(null); }

    public void delete(Long id) { repository.deleteById(id); }
}