package classes;

import configuration.Configurator;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import services.earthengine.*;


@WebListener
public class AppInitListener implements ServletContextListener {

    private IApplicationFactory app;

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        System.out.println("========== APP INITIALIZATION STARTED ==========");
        try {
            app = new ApplicationFactory();

            //конфигурация
            app.addSingleton(Configurator.class, new Configurator());

            // Earth Engine
            app.addSingleton(EarthEngineAuthService.class, new EarthEngineAuthService(app.get(Configurator.class)));
            app.addSingleton(IEarthEngineApiClient.class, new EarthEngineApiClient(app.get(EarthEngineAuthService.class), app.get(Configurator.class)));
            app.addSingleton(IEarthEngineService.class, new EarthEngineService(app.get(EarthEngineApiClient.class), app.get(Configurator.class)));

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
                IApplicationFactory.class.getName()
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
