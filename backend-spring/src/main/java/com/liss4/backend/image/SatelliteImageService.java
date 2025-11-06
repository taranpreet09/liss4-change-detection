package com.liss4.backend.image;

import com.liss4.backend.aoi.Aoi;
import com.liss4.backend.aoi.AoiRepository;
import org.locationtech.jts.geom.*;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class SatelliteImageService {
    private final SatelliteImageRepository repo;
    private final AoiRepository aoiRepo;

    public SatelliteImageService(SatelliteImageRepository repo, AoiRepository aoiRepo) {
        this.repo = repo;
        this.aoiRepo = aoiRepo;
    }

    public SatelliteImage create(Long aoiId, LocalDate captureDate, String source, String filePath, Double cloudCover, double[] bbox) {
        Aoi aoi = aoiRepo.findById(aoiId).orElseThrow(() -> new IllegalArgumentException("Invalid aoiId"));
        Geometry bboxGeom;
        if (bbox != null && bbox.length == 4) {
            double minx = bbox[0], miny = bbox[1], maxx = bbox[2], maxy = bbox[3];
            GeometryFactory gf = new GeometryFactory(new PrecisionModel(), 4326);
            Coordinate[] coords = new Coordinate[]{
                    new Coordinate(minx, miny),
                    new Coordinate(maxx, miny),
                    new Coordinate(maxx, maxy),
                    new Coordinate(minx, maxy),
                    new Coordinate(minx, miny)
            };
            bboxGeom = gf.createPolygon(gf.createLinearRing(coords), null);
            bboxGeom.setSRID(4326);
        } else {
            // fallback to AOI envelope
            bboxGeom = aoi.getGeometry().getEnvelope();
            bboxGeom.setSRID(4326);
        }
        SatelliteImage si = new SatelliteImage();
        si.setAoi(aoi);
        si.setCaptureDate(captureDate);
        si.setSource(source);
        si.setFilePath(filePath);
        si.setCloudCover(cloudCover);
        si.setBboxGeom(bboxGeom);
        return repo.save(si);
    }

    public List<SatelliteImage> listByAoi(Long aoiId) {
        Aoi aoi = aoiRepo.findById(aoiId).orElseThrow(() -> new IllegalArgumentException("Invalid aoiId"));
        return repo.findByAoi(aoi);
    }

    public SatelliteImage get(Long id) { return repo.findById(id).orElse(null); }

    public void delete(Long id) { repo.deleteById(id); }
}