package services.analysis;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

public class GeoJsonValidationService implements IGeoJsonValidationService{

    private final ObjectMapper objectMapper = new ObjectMapper();

    public void validate(String geoJson) throws Exception {

        JsonNode root = objectMapper.readTree(geoJson);

        if (!"Feature".equals(root.path("type").asText())) {
            throw new IllegalArgumentException(
                    "GeoJSON must contain a Feature"
            );
        }

        JsonNode geometry = root.path("geometry");

        String geometryType = geometry.path("type").asText();

        if (!"Polygon".equals(geometryType)
                && !"MultiPolygon".equals(geometryType)) {

            throw new IllegalArgumentException(
                    "Only Polygon and MultiPolygon are supported"
            );
        }

        JsonNode coordinates = geometry.path("coordinates");

        if (coordinates.isMissingNode() || !coordinates.isArray()
                || coordinates.isEmpty()) {

            throw new IllegalArgumentException(
                    "Geometry coordinates are missing"
            );
        }
    }
}