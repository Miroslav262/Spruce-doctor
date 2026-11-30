package classes;

import configuration.Configurator;
import services.earthengine.IEarthEngineService;
import services.earthengine.model.NdmiAnalysisParameters;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class TestIndexes {

    private final IEarthEngineService earthEngineService;
    private final Configurator configurator;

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

    public TestIndexes(IEarthEngineService earthEngineService, Configurator configurator) {
        this.configurator = configurator;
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

    public void testAllParallel() {

        ExecutorService executor = Executors.newFixedThreadPool(4);

        try {
            System.out.println("Starting parallel index computation...");

            List<CompletableFuture<Void>> tasks = List.of(
                    CompletableFuture.runAsync(this::testNDMI, executor),
                    CompletableFuture.runAsync(this::testNDVI, executor),
                    CompletableFuture.runAsync(this::testPRI, executor),
                    CompletableFuture.runAsync(this::testCiRedEdge, executor)
            );

            CompletableFuture.allOf(
                    tasks.toArray(new CompletableFuture[0])
            ).join();

            System.out.println("All index computations completed!");

        } finally {
            executor.shutdown();
        }
    }

    private void testIndex(
            String indexName,
            IndexComputation computation
    ) {

        try {
            System.out.println(
                    "Starting " + indexName + " computation..."
            );

            NdmiAnalysisParameters parameters =
                    new NdmiAnalysisParameters(
                            TEST_GEO_JSON,
                            LocalDate.of(2026, 5, 1),
                            LocalDate.of(2026, 5, 31),
                            20
                    );

            try (InputStream result = computation.compute(parameters)) {

                Path outputDirectory = Path.of(
                        configurator.ANALYSIS_STORAGE_PATH
                );

                Files.createDirectories(outputDirectory);

                Path outputPath = outputDirectory.resolve(
                        indexName.toLowerCase() + "-test.tif"
                );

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
            System.err.println(
                    indexName + " computation failed!"
            );
            e.printStackTrace();
        }
    }

    @FunctionalInterface
    private interface IndexComputation {
        InputStream compute(
                NdmiAnalysisParameters parameters
        ) throws Exception;
    }
}