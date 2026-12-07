package services.earthengine;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import configuration.Configurator;
import org.gdal.gdal.gdal;
import org.gdal.ogr.Geometry;
import org.gdal.ogr.ogr;
import org.gdal.osr.CoordinateTransformation;
import org.gdal.osr.SpatialReference;
import org.gdal.osr.osrConstants;
import services.earthengine.expression.IEarthEngineExpressionBuilder;
import services.earthengine.model.AnalysisParameters;

import java.io.IOException;
import java.io.InputStream;

public class EarthEngineService implements IEarthEngineService{

    private final IEarthEngineApiClient apiClient;
    private final IEarthEngineExpressionBuilder expressionBuilder;
    private final ObjectMapper objectMapper;
    private final Configurator configurator;

    static {
        gdal.AllRegister();
        ogr.RegisterAll();

        System.out.println("GDAL and OGR drivers registered");
    }

    public EarthEngineService(
            IEarthEngineApiClient apiClient,
            IEarthEngineExpressionBuilder expressionBuilder,
            Configurator configurator
    ) {

        this.apiClient = apiClient;
        this.expressionBuilder = expressionBuilder;
        this.configurator = configurator;
        this.objectMapper = new ObjectMapper();
    }


    public String testConnection()
            throws IOException, InterruptedException {

        return apiClient.get(
                "/projects/earthengine-public/assets/LANDSAT"
        );
    }

    public String startAnalysis(String geoJson) {
        throw new UnsupportedOperationException(
                "Analysis export is not implemented yet"
        );
    }

    @Override
    public InputStream computeNdmi(
            AnalysisParameters parameters
    ) throws Exception {

        String expressionJson =
                expressionBuilder.buildNdmiExpression(parameters);

        return computeIndex(
                expressionJson,
                "NDMI",
                parameters.getGeoJson()
        );
    }

    @Override
    public InputStream computeNdvi(
            AnalysisParameters parameters
    ) throws Exception {

        String expressionJson =
                expressionBuilder.buildNdviExpression(parameters);

        return computeIndex(
                expressionJson,
                "NDVI",
                parameters.getGeoJson()
        );
    }

    @Override
    public InputStream computePri(
            AnalysisParameters parameters
    ) throws Exception {

        String expressionJson =
                expressionBuilder.buildPriExpression(parameters);

        return computeIndex(
                expressionJson,
                "PRI",
                parameters.getGeoJson()
        );
    }

    @Override
    public InputStream computeCiRedEdge(
            AnalysisParameters parameters
    ) throws Exception {

        String expressionJson =
                expressionBuilder.buildCiRedEdgeExpression(parameters);

        return computeIndex(
                expressionJson,
                "CIrededge",
                parameters.getGeoJson()
        );
    }

    private InputStream computeIndex(
            String expressionJson,
            String indexName,
            String geoJson
    ) throws Exception {

        JsonNode expression = objectMapper.readTree(expressionJson);

        ObjectNode requestBody = objectMapper.createObjectNode();

        requestBody.set("expression", expression);

        requestBody.put("fileFormat", "GEO_TIFF");

        requestBody.putArray("bandIds")
                .add(indexName);

        requestBody.set(
                "grid",
                buildGrid(geoJson)
        );

        String jsonBody =
                objectMapper.writeValueAsString(requestBody);

        String endpoint =
                "/projects/" + configurator.GOOGLE_CLOUD_PROJECT_ID
                        + "/image:computePixels";

        return apiClient.postBinary(endpoint, jsonBody);
    }

    private synchronized ObjectNode buildGrid(String geoJson) throws Exception {

        System.out.println("========== BUILD GRID ==========");
        System.out.println("Received GeoJSON:");
        System.out.println(geoJson);
        System.out.println("================================");


        final double resolution = 20.0;

        JsonNode root = objectMapper.readTree(geoJson);
        JsonNode geometryNode = root.get("geometry");

        if (geometryNode == null || geometryNode.isNull()) {
            throw new IllegalArgumentException(
                    "GeoJSON Feature must contain geometry"
            );
        }

        Geometry geometry = ogr.CreateGeometryFromJson(
                geometryNode.toString()
        );

        if (geometry == null || geometry.IsEmpty()) {
            throw new IllegalArgumentException(
                    "Cannot create geometry from GeoJSON"
            );
        }

        SpatialReference sourceCrs = new SpatialReference();
        SpatialReference targetCrs = new SpatialReference();

        CoordinateTransformation transformation = null;

        try {
            sourceCrs.ImportFromEPSG(4326);
            targetCrs.ImportFromEPSG(32635);

            sourceCrs.SetAxisMappingStrategy(
                    osrConstants.OAMS_TRADITIONAL_GIS_ORDER
            );

            targetCrs.SetAxisMappingStrategy(
                    osrConstants.OAMS_TRADITIONAL_GIS_ORDER
            );

            transformation = new CoordinateTransformation(
                    sourceCrs,
                    targetCrs
            );

            int transformResult = geometry.Transform(transformation);

            if (transformResult != 0) {
                throw new IllegalArgumentException(
                        "Failed to transform GeoJSON to EPSG:32635"
                );
            }

            double[] envelope = new double[4];
            geometry.GetEnvelope(envelope);

            double minX = envelope[0];
            double maxX = envelope[1];
            double minY = envelope[2];
            double maxY = envelope[3];

            double left = Math.floor(minX / resolution) * resolution;
            double right = Math.ceil(maxX / resolution) * resolution;

            double bottom = Math.floor(minY / resolution) * resolution;
            double top = Math.ceil(maxY / resolution) * resolution;

            int width = (int) Math.round(
                    (right - left) / resolution
            );

            int height = (int) Math.round(
                    (top - bottom) / resolution
            );

            if (width <= 0 || height <= 0) {
                throw new IllegalArgumentException(
                        "Invalid raster dimensions: "
                                + width + "x" + height
                );
            }

            ObjectNode grid = objectMapper.createObjectNode();

            ObjectNode dimensions = grid.putObject("dimensions");
            dimensions.put("width", width);
            dimensions.put("height", height);

            ObjectNode transform = grid.putObject("affineTransform");

            transform.put("scaleX", resolution);
            transform.put("shearX", 0);
            transform.put("translateX", left);

            transform.put("shearY", 0);
            transform.put("scaleY", -resolution);
            transform.put("translateY", top);

            grid.put("crsCode", "EPSG:32635");

            System.out.println(
                    "Generated GeoTIFF grid:"
            );

            System.out.println(
                    "CRS: EPSG:32635"
            );

            System.out.println(
                    "Resolution: " + resolution + " m"
            );

            System.out.println(
                    "Bounds: X[" + left + ", " + right
                            + "], Y[" + bottom + ", " + top + "]"
            );

            System.out.println(
                    "Dimensions: " + width + " x " + height
            );

            return grid;

        } finally {
            if (transformation != null) {
                transformation.delete();
            }

            sourceCrs.delete();
            targetCrs.delete();
            geometry.delete();
        }
    }

}