
package classes;

import configuration.Configurator;
import dataaccess.connection.IDbConnectionFactory;
import dataaccess.connection.PostgresConnectionFactory;
import dataaccess.repository.*;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import presentation.commands.*;
import presentation.routing.ApiRouter;
import presentation.routing.IApiRouter;
import services.analysis.*;
import services.earthengine.*;
import services.earthengine.expression.IEarthEngineExpressionBuilder;
import services.earthengine.expression.EarthEngineExpressionBuilder;

import java.nio.file.Path;

@WebListener
public class AppInitListener implements ServletContextListener {

    private IApplicationFactory app;
    private IAnalysisTaskProcessor taskProcessor;

    @Override
    public void contextInitialized(ServletContextEvent sce) {

        System.out.println("========== APP INITIALIZATION STARTED ==========");

        try {
            app = new ApplicationFactory();

            // Configuration
            app.addSingleton(
                    Configurator.class,
                    new Configurator()
            );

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
                    new EarthEngineExpressionBuilder(
                            app.get(Configurator.class)
                    )
            );

            app.addSingleton(
                    IEarthEngineService.class,
                    new EarthEngineService(
                            app.get(IEarthEngineApiClient.class),
                            app.get(IEarthEngineExpressionBuilder.class),
                            app.get(Configurator.class)
                    )
            );

            // Database connection
            app.addSingleton(
                    IDbConnectionFactory.class,
                    new PostgresConnectionFactory(
                            app.get(Configurator.class)
                    )
            );

            // Repositories
            app.addSingleton(
                    IAnalysisTaskRepository.class,
                    new AnalysisTaskRepository(
                            app.get(IDbConnectionFactory.class)
                    )
            );

            app.addSingleton(
                    IAnalysisResultRepository.class,
                    new AnalysisResultRepository(
                            app.get(IDbConnectionFactory.class)
                    )
            );

            // Validation service
            app.addSingleton(
                    IGeoJsonValidationService.class,
                    new GeoJsonValidationService()
            );

            // Result storage
            app.addSingleton(
                    IAnalysisResultStorage.class,
                    new DiskAnalysisResultStorage(
                            Path.of(
                                    app.get(Configurator.class).ANALYSIS_STORAGE_PATH
                            )
                    )
            );

            // Task processor
            app.addSingleton(
                    IAnalysisTaskProcessor.class,
                    new AnalysisTaskProcessor(
                            app.get(IAnalysisTaskRepository.class),
                            app.get(IAnalysisResultRepository.class),
                            app.get(IAnalysisResultStorage.class),
                            app.get(IEarthEngineService.class)
                    )
            );

            // Analysis service
            app.addSingleton(
                    IAnalysisService.class,
                    new AnalysisService(
                            app.get(IAnalysisTaskRepository.class),
                            app.get(IAnalysisResultRepository.class),
                            app.get(IAnalysisResultStorage.class),
                            app.get(IGeoJsonValidationService.class),
                            app.get(IAnalysisTaskProcessor.class),
                            app.get(Configurator.class)
                    )
            );

            // Commands
            app.addSingleton(
                    CreateAnalysisCommand.class,
                    new CreateAnalysisCommand(
                            app.get(IAnalysisService.class)
                    )
            );

            app.addSingleton(
                    GetAnalysisCommand.class,
                    new GetAnalysisCommand(
                            app.get(IAnalysisService.class)
                    )
            );

            app.addSingleton(
                    GetAnalysisResultsCommand.class,
                    new GetAnalysisResultsCommand(
                            app.get(IAnalysisService.class)
                    )
            );

            app.addSingleton(
                    GetAnalysisResultCommand.class,
                    new GetAnalysisResultCommand(
                            app.get(IAnalysisService.class)
                    )
            );

            app.addSingleton(
                    GetResultsArchiveCommand.class,
                    new GetResultsArchiveCommand(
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
                    GetAnalysesCommand.class,
                    new GetAnalysesCommand(
                            app.get(IAnalysisService.class)
                    )
            );

            // API Router
            app.addSingleton(
                    IApiRouter.class,
                    new ApiRouter()
                            .register(
                                    "POST",
                                    "/analysis",
                                    app.get(CreateAnalysisCommand.class)
                            )
                            .register(
                                    "GET",
                                    "/analysis/{id}/results/archive",
                                    app.get(GetResultsArchiveCommand.class)
                            )
                            .register(
                                    "GET",
                                    "/analysis/{id}/results/{index}",
                                    app.get(GetAnalysisResultCommand.class)
                            )
                            .register(
                                    "GET",
                                    "/analysis/{id}/results",
                                    app.get(GetAnalysisResultsCommand.class)
                            )
                            .register(
                                    "GET",
                                    "/analysis/{id}",
                                    app.get(GetAnalysisCommand.class)
                            )
                            .register(
                                    "GET",
                                    "/analysis",
                                    app.get(GetAnalysesCommand.class)
                            )
                            .register(
                                    "DELETE",
                                    "/analysis/{id}",
                                    app.get(DeleteAnalysisCommand.class)
                            )
            );

            // Register application factory in ServletContext
            sce.getServletContext().setAttribute(
                    IApplicationFactory.class.getName(),
                    app
            );

            taskProcessor = app.get(IAnalysisTaskProcessor.class);

            System.out.println("ApplicationFactory successfully initialized");

            // Test Earth Engine connection
            IEarthEngineService earthEngineService =
                    app.get(IEarthEngineService.class);

            String response = earthEngineService.testConnection();

            System.out.println("Earth Engine connection successful!");
            System.out.println(response);

            // Test OAuth authorization
            try {
                String token = app.get(
                        IEarthEngineAuthService.class
                ).getAccessToken();

                System.out.println("OAuth authorization successful!");
                System.out.println(
                        "Access token received: " + (token != null)
                );

            } catch (Exception e) {
                System.err.println("OAuth authorization failed!");
                e.printStackTrace();
            }

        } catch (Exception e) {

            System.err.println("ApplicationFactory init error");
            e.printStackTrace();

            closeTasks();

            if (app != null) {
                try {
                    app.close();
                } catch (Exception closeException) {
                    e.addSuppressed(closeException);
                }
            }

            throw new RuntimeException(
                    "Не удалось инициализировать приложение",
                    e
            );
        }
/*
        // Test all indices
        TestIndexes testIndexes = new TestIndexes(
                app.get(IEarthEngineService.class),
                app.get(Configurator.class)
        );

        testIndexes.testAllParallel();
*/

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
                System.out.println(
                        "ApplicationFactory successfully closed"
                );
            } catch (Exception e) {
                System.err.println(
                        "Error closing ApplicationFactory"
                );
                e.printStackTrace();
            }
        }
    }
}
