package com.liss4.backend.aoi.dto;

import com.fasterxml.jackson.databind.JsonNode;

public class AoiRequest {
    private String name;
    private String description;
    private JsonNode geometry; // GeoJSON object

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public JsonNode getGeometry() { return geometry; }
    public void setGeometry(JsonNode geometry) { this.geometry = geometry; }
}