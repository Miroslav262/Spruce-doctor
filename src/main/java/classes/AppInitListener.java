package classes;

import configuration.Configurator;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import services.earthengine.EarthEngineApiClient;
import services.earthengine.EarthEngineAuthService;
import services.earthengine.EarthEngineService;



@WebListener
public class AppInitListener implements ServletContextListener {

    private ApplicationFactory app;

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        System.out.println("========== APP INITIALIZATION STARTED ==========");
        try {
            app = new ApplicationFactoryImpl();

            //конфигурация
            app.addSingleton(Configurator.class, new Configurator());

            // Earth Engine
            app.addSingleton(EarthEngineAuthService.class, new EarthEngineAuthService(app.get(Configurator.class)));
            app.addSingleton(EarthEngineApiClient.class, new EarthEngineApiClient(app.get(EarthEngineAuthService.class), app.get(Configurator.class)));
            app.addSingleton(EarthEngineService.class, new EarthEngineService(app.get(EarthEngineApiClient.class), app.get(Configurator.class)));

            System.out.println("ApplicationFactory successfully initialized");

            EarthEngineService earthEngineService = app.get(EarthEngineService.class);

            String response = earthEngineService.testConnection();

            System.out.println("Earth Engine connection successful!");
            System.out.println(response);
        }
        catch (Exception e) {
            System.err.println("ApplicationFactory init error");
            e.printStackTrace();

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
                ApplicationFactory.class.getName()
        );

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
