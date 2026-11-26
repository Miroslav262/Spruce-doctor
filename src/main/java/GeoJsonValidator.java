import com.fasterxml.jackson.databind.JsonNode;

public class GeoJsonValidator {

    public static void validate(
            JsonNode root
    ) {
        if (!"Polygon".equals(
                root.path("type").asText()
        )) {
            throw new IllegalArgumentException(
                    "Ожидается GeoJSON Polygon"
            );
        }

        JsonNode points =
                root.path("coordinates").get(0);

        if (points == null || points.size() < 4) {
            throw new IllegalArgumentException(
                    "Недостаточно точек для полигона"
            );
        }

        JsonNode first = points.get(0);
        JsonNode last = points.get(points.size() - 1);

        if (!first.equals(last)) {
            throw new IllegalArgumentException(
                    "Контур полигона не замкнут"
            );
        }

        for (JsonNode point : points) {
            double lon = point.get(0).asDouble();
            double lat = point.get(1).asDouble();

            if (lon < -180 || lon > 180 ||
                    lat < -90 || lat > 90) {
                throw new IllegalArgumentException(
                        "Некорректные координаты"
                );
            }
        }
    }
}