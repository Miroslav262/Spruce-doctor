package classes;

import configuration.Configurator;
import dataaccess.repository.DiskAnalysisResultStorage;
import dataaccess.repository.IAnalysisResultStorage;
import dataaccess.repository.IAnalysisTaskRepository;
import dataaccess.repository.InMemoryAnalysisTaskRepository;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import presentation.commands.CreateAnalysisCommand;
import presentation.commands.DeleteAnalysisCommand;
import presentation.commands.DownloadAnalysisCommand;
import presentation.commands.GetAnalysisStatusCommand;
import presentation.routing.ApiRouter;
import presentation.routing.IApiRouter;
import services.analysis.*;
import services.earthengine.*;
import services.earthengine.expression.IEarthEngineExpressionBuilder;
import services.earthengine.expression.NdmiExpressionBuilder;
import services.earthengine.model.NdmiAnalysisParameters;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;


@WebListener
public class AppInitListener implements ServletContextListener {

    private IApplicationFactory app;

    private IAnalysisTaskProcessor taskProcessor;

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        System.out.println("========== APP INITIALIZATION STARTED ==========");
        try {
            app = new ApplicationFactory();

            //конфигурация
            app.addSingleton(Configurator.class, new Configurator());

            // Earth Engine
            app.addSingleton(
                    IEarthEngineAuthService.class,
                    new EarthEngineAuthService(
                            app.get(Configurator.class)
                    )
            );

            app.addSingleton(
                    IEarthEngineApiClient.class,
                    new EarthEngineApiClient(
                            app.get(IEarthEngineAuthService.class),
                            app.get(Configurator.class)
                    )
            );
            app.addSingleton(
                    IEarthEngineExpressionBuilder.class,
                    new NdmiExpressionBuilder(app.get(Configurator.class))
            );

            app.addSingleton(
                    IEarthEngineService.class,
                    new EarthEngineService(
                            app.get(IEarthEngineApiClient.class),
                            app.get(IEarthEngineExpressionBuilder.class),
                            app.get(Configurator.class)
                    )
            );
            // Repository
            app.addSingleton(
                    IAnalysisTaskRepository.class,
                    new InMemoryAnalysisTaskRepository()
            );

            app.addSingleton(
                    IGeoJsonValidationService.class,
                    new GeoJsonValidationService()
            );

            app.addSingleton(
                    IAnalysisTaskProcessor.class,
                    new AnalysisTaskProcessor(
                            app.get(IAnalysisTaskRepository.class),
                            app.get(IEarthEngineService.class)
                    )
            );
            app.addSingleton(
                    IAnalysisResultStorage.class,
                    new DiskAnalysisResultStorage(Path.of(
                            app.get(Configurator.class).ANALYSIS_STORAGE_PATH))
            );


            app.addSingleton(
                    IAnalysisService.class,
                    new AnalysisService(
                            app.get(IAnalysisTaskRepository.class),
                            app.get(IGeoJsonValidationService.class),
                            app.get(IAnalysisTaskProcessor.class),
                            app.get(IAnalysisResultStorage.class)
                    )
            );

            // Commands
            app.addSingleton(
                    CreateAnalysisCommand.class,
                    new CreateAnalysisCommand(
                            app.get(IAnalysisService.class),
                            app.get(Configurator.class)
                    )
            );

            app.addSingleton(
                    GetAnalysisStatusCommand.class,
                    new GetAnalysisStatusCommand(
                            app.get(IAnalysisService.class)
                    )
            );

            app.addSingleton(
                    DeleteAnalysisCommand.class,
                    new DeleteAnalysisCommand(
                            app.get(IAnalysisService.class)
                    )
            );

            app.addSingleton(
                    DownloadAnalysisCommand.class,
                    new DownloadAnalysisCommand(
                            app.get(IAnalysisService.class),
                            app.get(IAnalysisResultStorage.class)
                    )
            );

            app.addSingleton(
                    IApiRouter.class,
                    new ApiRouter()
                            .register("POST","/analysis", app.get(CreateAnalysisCommand.class))
                            .register("GET","/analysis/{id}", app.get(GetAnalysisStatusCommand.class))
                            .register("GET","/analysis/{id}/download", app.get(DownloadAnalysisCommand.class))
                            .register("DELETE","/analysis/{id}", app.get(DeleteAnalysisCommand.class))
            );

            sce.getServletContext().setAttribute(
                    IApplicationFactory.class.getName(),
                    app
            );

            taskProcessor = app.get(IAnalysisTaskProcessor.class);

            System.out.println("ApplicationFactory successfully initialized");



            IEarthEngineService earthEngineService = app.get(IEarthEngineService.class);

            String response = earthEngineService.testConnection();

            System.out.println("Earth Engine connection successful!");
            System.out.println(response);


            try {
                String token = app.get(IEarthEngineAuthService.class).getAccessToken();

                System.out.println("OAuth authorization successful!");
                System.out.println("Access token received: " + (token != null));

            } catch (Exception e) {
                System.err.println("OAuth authorization failed!");
                e.printStackTrace();
            }
        }
        catch (Exception e) {
            System.err.println("ApplicationFactory init error");
            e.printStackTrace();

            closeTasks();


            if (app != null) {
                try {
                    app.close();
                }
                catch (Exception closeException) {
                    e.addSuppressed(closeException);
                }
            }

            throw new RuntimeException("Не удалось инициализировать приложение", e);
        }
        String testGeoJson = """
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
        try {
            System.out.println("Starting NDMI computation...");

            NdmiAnalysisParameters parameters =
                    new NdmiAnalysisParameters(
                            testGeoJson,
                            LocalDate.of(2026, 5, 1),
                            LocalDate.of(2026, 5, 31),
                            20
                    );

            try (InputStream result =
                         app.get(IEarthEngineService.class).computeNdmi(parameters)) {

                Path outputPath = Path.of("ndmi-test.tif").toAbsolutePath();

                Files.copy(
                        result,
                        outputPath,
                        StandardCopyOption.REPLACE_EXISTING
                );

                System.out.println("NDMI successfully saved: " + outputPath);
            }

        } catch (Exception e) {
            System.err.println("NDMI computation failed!");
            e.printStackTrace();
        }
    }

    private void closeTasks() {

        if (taskProcessor != null) {
            try {
                taskProcessor.close();
            } catch (Exception ex) {
                throw new RuntimeException(ex);
            }
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        sce.getServletContext().removeAttribute(
                IApplicationFactory.class.getName()
        );

        closeTasks();

        if (app != null) {
            try {
                app.close();
                System.out.println("ApplicationFactory successfully closed");
            } catch (Exception e) {
                System.err.println("Error closing ApplicationFactory");
                e.printStackTrace();
            }
        }
    }
}
