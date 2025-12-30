/*
 * Eclipse Game Suite (EGS) - Core Implementation Activator
 * 
 * OSGi bundle activator for the core implementation module.
 * This class manages the lifecycle of the core bundle and registers
 * all core services with the OSGi service registry.
 */
package com.egs.core.impl;

import org.osgi.framework.BundleActivator;
import org.osgi.framework.BundleContext;
import org.osgi.framework.ServiceRegistration;
import org.osgi.service.component.ComponentContext;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Deactivate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * OSGi bundle activator for the EGS Core Implementation module.
 * 
 * <p>This activator manages the lifecycle of the core bundle, initializing
 * services on startup and properly shutting them down on termination. It
 * also registers all core services with the OSGi service registry.</p>
 * 
 * <p>Services Registered:</p>
 * <ul>
 *   <li>IGameEngine - Main game engine service</li>
 *   <li>ISceneManager - Scene management service</li>
 *   <li>IAssetProvider - Asset loading service</li>
 *   <li>IECSManager - Entity component system manager</li>
 * </ul>
 * 
 * @author Eclipse Game Suite Development Team
 * @version 3.0.0
 * @since 1.0.0
 */
public class Activator implements BundleActivator {
    
    /** Logger instance for this class */
    private static final Logger logger = LoggerFactory.getLogger(Activator.class);
    
    /** Singleton instance of this activator */
    private static Activator instance;
    
    /** Bundle context for service registration */
    private BundleContext bundleContext;
    
    /** Service registrations for cleanup on shutdown */
    private java.util.List<ServiceRegistration<?>> serviceRegistrations;
    
    /** Reference to the game engine service */
    private IGameEngine gameEngine;
    
    /**
     * Returns the singleton instance of this activator.
     * 
     * @return Activator instance
     */
    public static Activator getInstance() {
        return instance;
    }
    
    /**
     * Returns the bundle context.
     * 
     * @return Bundle context or null if not started
     */
    public BundleContext getBundleContext() {
        return bundleContext;
    }
    
    /**
     * Called when the bundle is starting.
     * 
     * @param context The bundle context
     */
    @Override
    public void start(BundleContext context) {
        instance = this;
        this.bundleContext = context;
        this.serviceRegistrations = new java.util.ArrayList<>();
        
        logger.info("Starting EGS Core Implementation Bundle");
        
        try {
            initializeServices();
            logger.info("EGS Core Implementation Bundle started successfully");
        } catch (Exception e) {
            logger.error("Failed to start EGS Core Implementation Bundle", e);
            throw new RuntimeException("Bundle startup failed", e);
        }
    }
    
    /**
     * Called when the bundle is stopping.
     * 
     * @param context The bundle context
     */
    @Override
    public void stop(BundleContext context) {
        logger.info("Stopping EGS Core Implementation Bundle");
        
        try {
            shutdownServices();
            bundleContext = null;
            instance = null;
            logger.info("EGS Core Implementation Bundle stopped successfully");
        } catch (Exception e) {
            logger.error("Error during EGS Core Implementation Bundle shutdown", e);
        }
    }
    
    /**
     * Called when a component is being activated.
     * 
     * @param context The component context
     */
    @Activate
    public void activate(ComponentContext context) {
        logger.debug("Component activated: {}", context.getProperties());
    }
    
    /**
     * Called when a component is being deactivated.
     * 
     * @param context The component context
     */
    @Deactivate
    public void deactivate(ComponentContext context) {
        logger.debug("Component deactivated: {}", context.getProperties());
    }
    
    /**
     * Initializes all core services.
     */
    private void initializeServices() {
        logger.info("Initializing core services");
        
        // Create and register game engine
        gameEngine = new GameEngineImpl();
        registerService(IGameEngine.class, gameEngine);
        logger.info("Registered IGameEngine service");
        
        // Create and register scene manager
        ISceneManager sceneManager = new SceneManagerImpl(gameEngine);
        registerService(ISceneManager.class, sceneManager);
        logger.info("Registered ISceneManager service");
        
        // Create and register asset provider
        IAssetProvider assetProvider = new AssetProviderImpl();
        registerService(IAssetProvider.class, assetProvider);
        logger.info("Registered IAssetProvider service");
        
        // Create and register ECS manager
        IECSManager ecsManager = new ECSManagerImpl();
        registerService(IECSManager.class, ecsManager);
        logger.info("Registered IECSManager service");
        
        logger.info("All core services initialized");
    }
    
    /**
     * Shuts down all core services.
     */
    private void shutdownServices() {
        logger.info("Shutting down core services");
        
        // Shutdown game engine
        if (gameEngine != null) {
            try {
                gameEngine.shutdown();
                logger.info("Game engine shutdown complete");
            } catch (Exception e) {
                logger.error("Error shutting down game engine", e);
            }
            gameEngine = null;
        }
        
        // Unregister all services
        if (serviceRegistrations != null) {
            for (ServiceRegistration<?> registration : serviceRegistrations) {
                try {
                    registration.unregister();
                } catch (Exception e) {
                    logger.warn("Error unregistering service", e);
                }
            }
            serviceRegistrations.clear();
            serviceRegistrations = null;
        }
        
        logger.info("All core services shut down");
    }
    
    /**
     * Registers a service with the OSGi service registry.
     * 
     * @param <T> Service type
     * @param serviceInterface Service interface class
     * @param service Service instance
     */
    private <T> void registerService(Class<T> serviceInterface, T service) {
        ServiceRegistration<T> registration = bundleContext.registerService(
            serviceInterface,
            service,
            null
        );
        serviceRegistrations.add(registration);
    }
    
    /**
     * Returns the game engine instance.
     * 
     * @return IGameEngine instance
     */
    public IGameEngine getGameEngine() {
        return gameEngine;
    }
}
