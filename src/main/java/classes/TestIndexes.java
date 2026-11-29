package classes;

import services.earthengine.IEarthEngineService;
import services.earthengine.model.NdmiAnalysisParameters;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;

public class TestIndexes {

    private final IEarthEngineService earthEngineService;

    private static final String TEST_GEO_JSON = """
            {
              "type": "Feature",
              "properties": {},
              "geometry": {
                "type": "Polygon",
                "coordinates": [
                  [
                    [27.0, 53.7],
                    [27.6, 53.7],
                    [27.6, 54.1],
                    [27.0, 54.1],
                    [27.0, 53.7]
                  ]
                ]
              }
            }
            """;

    public TestIndexes(IEarthEngineService earthEngineService) {
        this.earthEngineService = earthEngineService;
    }

    public void testNDMI() {
        testIndex("NDMI", earthEngineService::computeNdmi);
    }

    public void testNDVI() {
        testIndex("NDVI", earthEngineService::computeNdvi);
    }

    public void testPRI() {
        testIndex("PRI", earthEngineService::computePri);
    }

    public void testCiRedEdge() {
        testIndex("CIrededge", earthEngineService::computeCiRedEdge);
    }

    private void testIndex(String indexName, IndexComputation computation) {

        try {
            System.out.println("Starting " + indexName + " computation...");

            NdmiAnalysisParameters parameters =
                    new NdmiAnalysisParameters(
                            TEST_GEO_JSON,
                            LocalDate.of(2026, 5, 1),
                            LocalDate.of(2026, 5, 31),
                            20
                    );

            try (InputStream result = computation.compute(parameters)) {

                Path outputPath = Path.of(
                        indexName.toLowerCase() + "-test.tif"
                ).toAbsolutePath();

                Files.copy(
                        result,
                        outputPath,
                        StandardCopyOption.REPLACE_EXISTING
                );

                System.out.println(
                        indexName + " successfully saved: " + outputPath
                );
            }

        } catch (Exception e) {
            System.err.println(indexName + " computation failed!");
            e.printStackTrace();
        }
    }

    @FunctionalInterface
    private interface IndexComputation {
        InputStream compute(NdmiAnalysisParameters parameters) throws Exception;
    }
}