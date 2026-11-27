package classes;

import configuration.Configurator;
import dataaccess.repository.IAnalysisTaskRepository;
import dataaccess.repository.InMemoryAnalysisTaskRepository;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import services.analysis.AnalysisService;
import services.analysis.AnalysisTaskProcessor;
import services.analysis.AnalysisTaskScheduler;
import services.analysis.GeoJsonValidationService;
import services.earthengine.*;


@WebListener
public class AppInitListener implements ServletContextListener {

    private IApplicationFactory app;

    private AnalysisTaskProcessor taskProcessor;
    private AnalysisTaskScheduler taskScheduler;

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
                    IEarthEngineService.class,
                    new EarthEngineService(
                            app.get(IEarthEngineApiClient.class),
                            app.get(Configurator.class)
                    )
            );
            // Repository
            app.addSingleton(
                    IAnalysisTaskRepository.class,
                    new InMemoryAnalysisTaskRepository()
            );

            app.addSingleton(
                    GeoJsonValidationService.class,
                    new GeoJsonValidationService()
            );

            // Background processor
            app.addSingleton(
                    AnalysisTaskProcessor.class,
                    new AnalysisTaskProcessor(
                            app.get(IAnalysisTaskRepository.class),
                            app.get(IEarthEngineService.class)
                    )
            );

            app.addSingleton(
                    AnalysisService.class,
                    new AnalysisService(
                            app.get(IAnalysisTaskRepository.class),
                            app.get(GeoJsonValidationService.class),
                            app.get(AnalysisTaskProcessor.class)
                    )
            );

            // Task scheduler
            app.addSingleton(
                    AnalysisTaskScheduler.class,
                    new AnalysisTaskScheduler(
                            app.get(IAnalysisTaskRepository.class),
                            app.get(IEarthEngineService.class)
                    )
            );

            sce.getServletContext().setAttribute(
                    IApplicationFactory.class.getName(),
                    app
            );

            taskProcessor = app.get(AnalysisTaskProcessor.class);
            taskScheduler = app.get(AnalysisTaskScheduler.class);

            System.out.println("ApplicationFactory successfully initialized");



            IEarthEngineService earthEngineService = app.get(IEarthEngineService.class);

            String response = earthEngineService.testConnection();

            System.out.println("Earth Engine connection successful!");
            System.out.println(response);

            app.get(AnalysisTaskScheduler.class).start();
        }
        catch (Exception e) {
            System.err.println("ApplicationFactory init error");
            e.printStackTrace();

            if (taskScheduler != null) {
                taskScheduler.close();
            }

            if (taskProcessor != null) {
                taskProcessor.close();
            }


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
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        sce.getServletContext().removeAttribute(
                IApplicationFactory.class.getName()
        );

        if (taskScheduler != null) {
            taskScheduler.close();
        }

        if (taskProcessor != null) {
            taskProcessor.close();
        }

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
