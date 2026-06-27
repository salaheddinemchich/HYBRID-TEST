package com.example.config;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

/**
 * The Jakarta-native equivalent of Spring Boot's auto-bootstrap: a plain
 * Servlet lifecycle hook the app server (Payara Micro here) calls
 * automatically on deploy/undeploy. This is the only place this fixture
 * reaches outside the CDI container.
 */
@WebListener
public class AppStartupListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        SpringContextBootstrapper.start();
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        SpringContextBootstrapper.stop();
    }
}
