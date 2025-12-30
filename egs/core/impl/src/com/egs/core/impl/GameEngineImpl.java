/*
 * Eclipse Game Suite (EGS) - Game Engine Implementation
 * 
 * Implementation of the core game engine service.
 * This class provides the primary entry point for all game operations.
 */
package com.egs.core.impl;

import com.egs.core.api.*;
import com.egs.core.api.events.IEngineLifecycleListener;
import com.egs.core.api.exceptions.EGSException;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Primary implementation of the IGameEngine interface.
 * 
 * <p>This class serves as the central hub for all game engine operations,
 * managing subsystems, scene state, and the game loop. It coordinates
 * between the editor context and runtime execution.</p>
 * 
 * <p>Subsystems Managed:</p>
 * <ul>
 *   <li>Scene Management (ISceneManager)</li>
 *   <li>Asset Loading (IAssetProvider)</li>
 *   <li>Entity Component System (IECSManager)</li>
 *   <li>Rendering (IRenderService) - when available</li>
 *   <li>Physics (IPhysicsService) - when available</li>
 * </ul>
 * 
 * @author Eclipse Game Suite Development Team
 * @version 3.0.0
 * @since 1.0.0
 */
public final class GameEngineImpl implements IGameEngine {
    
    /** Logger instance for this class */
    private static final Logger logger = LoggerFactory.getLogger(GameEngineImpl.class);
    
    /** Engine version string */
    private static final String VERSION = "3.0.0-SNAPSHOT";
    
    /** Current engine state */
    private final AtomicReference<EngineState> state;
    
    /** Engine configuration */
    private volatile EngineConfiguration configuration;
    
    /** Listeners for lifecycle events */
    private final List<IEngineLifecycleListener> lifecycleListeners;
    
    /** Executor for async operations */
    private final ExecutorService executor;
    
    /** Frame timing for game loop */
    private volatile float targetDeltaTime;
    private volatile boolean shouldStop;
    
    /** Performance metrics */
    private volatile long totalTimeNanos;
    private volatile int frameCount;
    private volatile float currentFPS;
    private volatile float currentFrameTime;
    
    /** Subsystem references */
    private volatile ISceneManager sceneManager;
    private volatile IAssetProvider assetProvider;
    private volatile IECSManager ecsManager;
    private volatile IRenderService renderService;
    private volatile IPhysicsService physicsService;
    
    /**
     * Creates a new game engine instance.
     */
    public GameEngineImpl() {
        this.state = new AtomicReference<>(EngineState.UNINITIALIZED);
        this.lifecycleListeners = new CopyOnWriteArrayList<>();
        this.executor = Executors.newCachedThreadPool(r -> {
            Thread thread = new Thread(r, "EGS-Worker");
            thread.setDaemon(true);
            return thread;
        });
        this.targetDeltaTime = 1.0f / 60.0f; // 60 FPS target
        this.shouldStop = false;
        
        logger.info("GameEngineImpl created");
    }
    
    @Override
    public String getVersion() {
        return VERSION;
    }
    
    @Override
    public EngineState getState() {
        return state.get();
    }
    
    @Override
    public ISceneManager getSceneManager() {
        return sceneManager;
    }
    
    @Override
    public IAssetProvider getAssetProvider() {
        return assetProvider;
    }
    
    @Override
    public IECSManager getECSManager() {
        return ecsManager;
    }
    
    @Override
    public IRenderService getRenderService() {
        return renderService;
    }
    
    @Override
    public IPhysicsService getPhysicsService() {
        return physicsService;
    }
    
    @Override
    public synchronized void initialize(EngineConfiguration configuration) {
        if (state.get() != EngineState.UNINITIALIZED) {
            throw new IllegalStateException(
                "Engine already initialized. Current state: " + state.get()
            );
        }
        
        if (configuration == null) {
            throw new IllegalArgumentException("Configuration cannot be null");
        }
        
        logger.info("Initializing game engine with configuration");
        logger.debug("Graphics API: {}", configuration.getGraphicsAPI());
        logger.debug("Window size: {}x{}", configuration.getWindowWidth(), 
                     configuration.getWindowHeight());
        logger.debug("Target FPS: {}", configuration.getTargetFPS());
        
        // Transition to initializing
        state.set(EngineState.INITIALIZING);
        fireLifecycleEvent(listener -> listener.onInitializing(configuration));
        
        try {
            // Store configuration
            this.configuration = configuration;
            
            // Set target delta time
            if (configuration.getTargetFPS() > 0) {
                this.targetDeltaTime = 1.0f / configuration.getTargetFPS();
            }
            
            // Initialize subsystems (in dependency order)
            initializeSubsystems();
            
            // Transition to ready
            state.set(EngineState.READY);
            fireLifecycleEvent(IEngineLifecycleListener::onInitialized);
            
            logger.info("Game engine initialized successfully. State: READY");
            
        } catch (Exception e) {
            logger.error("Engine initialization failed", e);
            state.set(EngineState.ERROR);
            fireLifecycleEvent(listener -> listener.onInitializationFailed(e));
            throw new EGSException("Failed to initialize engine", 100, e);
        }
    }
    
    /**
     * Initializes all engine subsystems.
     */
    private void initializeSubsystems() {
        logger.info("Initializing subsystems");
        
        // Initialize ECS Manager (foundational)
        logger.debug("Initializing ECS Manager");
        this.ecsManager = new ECSManagerImpl();
        
        // Initialize Asset Provider
        logger.debug("Initializing Asset Provider");
        this.assetProvider = new AssetProviderImpl();
        
        // Initialize Scene Manager
        logger.debug("Initializing Scene Manager");
        this.sceneManager = new SceneManagerImpl(this);
        
        // Initialize Physics (optional)
        logger.debug("Initializing Physics Service");
        this.physicsService = new PhysicsServiceImpl();
        
        // Initialize Rendering (optional, depends on graphics)
        logger.debug("Initializing Render Service");
        this.renderService = new RenderServiceImpl(configuration);
        
        logger.info("All subsystems initialized");
    }
    
    @Override
    public synchronized void play() {
        EngineState currentState = state.get();
        
        if (currentState != EngineState.READY && currentState != EngineState.PAUSED) {
            throw new IllegalStateException(
                "Cannot play from state: " + currentState
            );
        }
        
        logger.info("Starting game playback");
        
        EngineState previousState = currentState;
        
        if (currentState == EngineState.PAUSED) {
            // Resume from paused
            state.set(EngineState.PLAYING);
            fireLifecycleEvent(listener -> listener.onPaused(EngineState.PLAYING));
        } else {
            // Start fresh
            state.set(EngineState.PLAYING);
            fireLifecycleEvent(listener -> listener.onPlaying(previousState));
        }
        
        // Start game loop
        shouldStop = false;
        startGameLoop();
        
        logger.info("Game playback started");
    }
    
    @Override
    public synchronized void pause() {
        if (state.get() != EngineState.PLAYING) {
            throw new IllegalStateException(
                "Cannot pause from state: " + state.get()
            );
        }
        
        logger.info("Pausing game playback");
        
        state.set(EngineState.PAUSED);
        fireLifecycleEvent(listener -> listener.onPaused(EngineState.PAUSED));
        
        logger.info("Game playback paused");
    }
    
    @Override
    public synchronized void resume() {
        if (state.get() != EngineState.PAUSED) {
            throw new IllegalStateException(
                "Cannot resume from state: " + state.get()
            );
        }
        
        logger.info("Resuming game playback");
        
        state.set(EngineState.PLAYING);
        fireLifecycleEvent(listener -> listener.onPaused(EngineState.PLAYING));
        
        logger.info("Game playback resumed");
    }
    
    @Override
    public synchronized void stop() {
        EngineState currentState = state.get();
        
        if (currentState != EngineState.PLAYING && currentState != EngineState.PAUSED) {
            throw new IllegalStateException(
                "Cannot stop from state: " + currentState
            );
        }
        
        logger.info("Stopping game playback");
        
        shouldStop = true;
        state.set(EngineState.STOPPING);
        fireLifecycleEvent(listener -> listener.onStopped(currentState));
        
        // Wait for game loop to finish
        try {
            // Game loop will exit shortly
        } catch (Exception e) {
            logger.warn("Error during game loop termination", e);
        }
        
        state.set(EngineState.READY);
        fireLifecycleEvent(listener -> listener.onShutdown(currentState));
        
        logger.info("Game playback stopped");
    }
    
    @Override
    public void shutdown() {
        EngineState currentState = state.get();
        
        if (currentState == EngineState.PLAYING || currentState == EngineState.PAUSED) {
            stop();
        }
        
        if (currentState != EngineState.UNINITIALIZED && 
            currentState != EngineState.ERROR) {
            
            logger.info("Shutting down game engine");
            fireLifecycleEvent(listener -> 
                listener.onShuttingDown(IEngineLifecycleListener.ShutdownReason.USER_REQUEST)
            );
            
            // Shutdown subsystems
            shutdownSubsystems();
            
            state.set(EngineState.UNINITIALIZED);
            fireLifecycleEvent(listener -> listener.onShutdown(currentState));
            
            logger.info("Game engine shutdown complete");
        }
    }
    
    /**
     * Shuts down all subsystems.
     */
    private void shutdownSubsystems() {
        logger.info("Shutting down subsystems");
        
        // Shutdown services in reverse order
        if (physicsService != null) {
            try {
                physicsService = null;
            } catch (Exception e) {
                logger.warn("Error shutting down physics service", e);
            }
        }
        
        if (renderService != null) {
            try {
                renderService = null;
            } catch (Exception e) {
                logger.warn("Error shutting down render service", e);
            }
        }
        
        if (sceneManager != null) {
            try {
                sceneManager.unloadAllScenes();
                sceneManager = null;
            } catch (Exception e) {
                logger.warn("Error shutting down scene manager", e);
            }
        }
        
        if (assetProvider != null) {
            try {
                assetProvider = null;
            } catch (Exception e) {
                logger.warn("Error shutting down asset provider", e);
            }
        }
        
        if (ecsManager != null) {
            try {
                ecsManager.clear();
                ecsManager = null;
            } catch (Exception e) {
                logger.warn("Error shutting down ECS manager", e);
            }
        }
        
        logger.info("All subsystems shut down");
    }
    
    @Override
    public void tick(float deltaTime) {
        if (state.get() == EngineState.PLAYING) {
            throw new IllegalStateException("Cannot tick while playing");
        }
        
        // Single frame update for debugging/testing
        updateFrame(deltaTime);
    }
    
    /**
     * Starts the game loop in a new thread.
     */
    private void startGameLoop() {
        Thread gameLoopThread = new Thread(() -> {
            logger.info("Game loop started");
            
            long lastTime = System.nanoTime();
            int framesThisSecond = 0;
            long secondStartTime = lastTime;
            
            while (!shouldStop && state.get() == EngineState.PLAYING) {
                long currentTime = System.nanoTime();
                long elapsedNanos = currentTime - lastTime;
                lastTime = currentTime;
                
                float deltaTime = elapsedNanos / 1_000_000_000.0f;
                
                // Cap delta time to prevent spiral of death
                deltaTime = Math.min(deltaTime, 0.25f);
                
                // Update frame
                updateFrame(deltaTime);
                
                // FPS calculation
                framesThisSecond++;
                if (currentTime - secondStartTime >= 1_000_000_000) {
                    currentFPS = framesThisSecond;
                    framesThisSecond = 0;
                    secondStartTime = currentTime;
                    
                    // Fire performance update
                    firePerformanceUpdate();
                }
                
                // Frame rate limiting
                if (configuration.isVsync()) {
                    // VSync handles pacing
                } else if (configuration.getTargetFPS() > 0) {
                    long targetNanos = (long)(targetDeltaTime * 1_000_000_000);
                    long sleepTime = targetNanos - (System.nanoTime() - currentTime);
                    if (sleepTime > 0) {
                        try {
                            Thread.sleep(sleepTime / 1_000_000, (int)(sleepTime % 1_000_000));
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                            break;
                        }
                    }
                }
            }
            
            logger.info("Game loop ended");
        }, "EGS-GameLoop");
        
        gameLoopThread.setDaemon(true);
        gameLoopThread.start();
    }
    
    /**
     * Updates a single frame.
     * 
     * @param deltaTime Time since last frame in seconds
     */
    private void updateFrame(float deltaTime) {
        totalTimeNanos += (long)(deltaTime * 1_000_000_000);
        frameCount++;
        currentFrameTime = deltaTime * 1000.0f;
        
        // Fire frame update event
        fireLifecycleEvent(listener -> 
            listener.onFrameUpdate(deltaTime, totalTimeNanos / 1_000_000_000.0f)
        );
        
        // Update ECS systems
        if (ecsManager != null) {
            ecsManager.update(deltaTime);
        }
        
        // Update physics
        if (physicsService != null && state.get() == EngineState.PLAYING) {
            physicsService.stepSimulation(deltaTime);
            physicsService.synchronizeTransforms();
        }
        
        // Update scene
        if (sceneManager != null) {
            ISceneManager.Scene activeScene = sceneManager.getActiveScene().orElse(null);
            if (activeScene != null) {
                // Scene-specific updates
            }
        }
    }
    
    /**
     * Fires performance update to listeners.
     */
    private void firePerformanceUpdate() {
        Runtime runtime = Runtime.getRuntime();
        long usedMemory = runtime.totalMemory() - runtime.freeMemory();
        
        for (IEngineLifecycleListener listener : lifecycleListeners) {
            try {
                listener.onPerformanceUpdate(currentFPS, currentFrameTime, usedMemory);
            } catch (Exception e) {
                logger.warn("Error in performance update listener", e);
            }
        }
    }
    
    @Override
    public void addLifecycleListener(IEngineLifecycleListener listener) {
        if (listener != null) {
            lifecycleListeners.add(listener);
        }
    }
    
    @Override
    public void removeLifecycleListener(IEngineLifecycleListener listener) {
        lifecycleListeners.remove(listener);
    }
    
    /**
     * Fires a lifecycle event to all listeners.
     * 
     * @param action Action to perform on each listener
     */
    private void fireLifecycleEvent(java.util.function.Consumer<IEngineLifecycleListener> action) {
        for (IEngineLifecycleListener listener : lifecycleListeners) {
            try {
                action.accept(listener);
            } catch (Exception e) {
                logger.warn("Error in lifecycle listener", e);
            }
        }
    }
    
    /**
     * Logger factory for this class.
     */
    private static Logger LoggerFactory.getLogger(Class<?> clazz) {
        return org.slf4j.LoggerFactory.getLogger(clazz);
    }
}
