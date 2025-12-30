/*
 * Eclipse Game Suite (EGS) - Core API Package
 * 
 * This package contains the foundational interfaces and abstractions for the Eclipse Game Suite.
 * All core services, ECS components, and event definitions are defined here.
 * 
 * Module Hierarchy:
 *   Level 1: Core API (Contracts only)
 *   Level 2: Core Implementation (Business logic)
 *   Level 3: UI Foundation (Eclipse RCP)
 *   Level 4: Editor Modules (Feature plugins)
 * 
 * Key Design Principles:
 *   - All interfaces are immutable and thread-safe
 *   - Services use OSGi Declarative Services (@Component annotation)
 *   - Events use OSGi Event Admin for loose coupling
 *   - Data models are serializable and versioned
 */
package com.egs.core.api;

/**
 * The primary entry point interface for the Eclipse Game Suite runtime.
 * This interface defines the core contract for game engine operations.
 * 
 * <p>The IGameEngine service is the central hub for all game-related operations
 * in the EGS ecosystem. It provides access to scene management, entity systems,
 * asset loading, and rendering capabilities. All game operations flow through
 * this interface, ensuring consistent behavior across different runtime environments.</p>
 * 
 * <p>Implementation Responsibilities:</p>
 * <ul>
 *   <li>Initialize and configure the game engine subsystems</li>
 *   <li>Manage the active scene and entity hierarchy</li>
 *   <li>Provide access to core services through service locator pattern</li>
 *   <li>Handle game loop execution and frame timing</li>
 *   <li>Coordinate between editor and runtime contexts</li>
 * </ul>
 * 
 * <p>Service Registration:</p>
 * <ul>
 *   <li>OSGi Service Property: com.egs.service.type=engine</li>
 *   <li>OSGi Service Property: com.egs.engine.version=3.0.0</li>
 *   <li>Cardinality: singleton-global</li>
 * </ul>
 * 
 * @author Eclipse Game Suite Development Team
 * @version 3.0.0
 * @since 1.0.0
 */
public interface IGameEngine {
    
    /**
     * Retrieves the current version identifier of the game engine.
     * 
     * <p>The version string follows semantic versioning (MAJOR.MINOR.PATCH) with
     * optional qualifier for pre-release builds. This information is useful for
     * plugin compatibility checking and diagnostic purposes.</p>
     * 
     * @return A string representing the engine version (e.g., "3.0.0", "3.0.0-SNAPSHOT")
     */
    String getVersion();
    
    /**
     * Retrieves the current operational state of the game engine.
     * 
     * <p>The engine progresses through distinct states during its lifecycle:</p>
     * <ul>
     *   <li>{@link EngineState#UNINITIALIZED} - Engine has not been configured</li>
     *   <li>{@link EngineState#INITIALIZING} - Subsystems are being set up</li>
     *   <li>{@link EngineState#READY} - Engine is ready but not running</li>
     *   <li>{@link EngineState#PLAYING} - Game is actively running</li>
     *   <li>{@link EngineState#PAUSED} - Game execution is suspended</li>
     *   <li>{@link EngineState#STOPPING} - Resources are being released</li>
     *   <li>{@link EngineState#ERROR} - An unrecoverable error occurred</li>
     * </ul>
     * 
     * @return The current {@link EngineState} enumeration value
     */
    EngineState getState();
    
    /**
     * Retrieves the scene manager for the currently loaded game project.
     * 
     * <p>The scene manager controls the hierarchical organization of game entities,
     * including scene loading, entity creation, and scene transitions. It provides
     * the primary interface for structural manipulation of the game world.</p>
     * 
     * @return The active {@link ISceneManager} instance, or null if no project is loaded
     */
    ISceneManager getSceneManager();
    
    /**
     * Retrieves the asset provider for loading and managing game resources.
     * 
     * <p>The asset provider handles all resource loading operations including textures,
     * models, audio files, and configuration data. It implements caching, asynchronous
     * loading, and dependency tracking for efficient resource management.</p>
     * 
     * @return The active {@link IAssetProvider} instance, or null if no project is loaded
     */
    IAssetProvider getAssetProvider();
    
    /**
     * Retrieves the entity component system manager for the current scene.
     * 
     * <p>The ECS manager provides the core data-oriented architecture for game entities.
     * It manages entity creation, component attachment, and system execution in a
     * cache-friendly, data-oriented manner suitable for high-performance game logic.</p>
     * 
     * @return The active {@link IECSManager} instance, or null if no scene is active
     */
    IECSManager getECSManager();
    
    /**
     * Retrieves the rendering service for graphical output operations.
     * 
     * <p>The rendering service abstracts the underlying graphics API (OpenGL/Vulkan/Metal)
     * and provides high-level primitives for scene composition, material application,
     * and visual effects. It coordinates with the editor's viewport for real-time preview.</p>
     * 
     * @return The active {@link IRenderService} instance, or null if rendering is unavailable
     */
    IRenderService getRenderService();
    
    /**
     * Retrieves the physics simulation service for physics-based interactions.
     * 
     * <p>The physics service provides rigid body dynamics, collision detection,
     * and constraint solving for realistic physical simulation. It integrates
     * with the ECS system for efficient component-based physics entities.</p>
     * 
     * @return The active {@link IPhysicsService} instance, or null if physics is disabled
     */
    IPhysicsService getPhysicsService();
    
    /**
     * Initializes the game engine with the specified configuration.
     * 
     * <p>This method must be called before any other engine operations. It configures
     * the rendering backend, physics engine, audio system, and other subsystems
     * according to the provided configuration parameters.</p>
     * 
     * <p>Configuration Requirements:</p>
     * <ul>
     *   <li>Graphics API selection (OpenGL/Vulkan/Metal)</li>
     *   <li>Window dimensions and display mode</li>
     *   <li>Audio device and buffer settings</li>
     *   <li>Physics simulation parameters</li>
     *   <li>Resource loading paths and policies</li>
     * </ul>
     * 
     * @param configuration The {@link EngineConfiguration} containing all initialization parameters
     * @throws IllegalStateException if the engine is already initialized
     * @throws IllegalArgumentException if configuration is null or invalid
     */
    void initialize(EngineConfiguration configuration);
    
    /**
     * Starts the game loop and begins active game execution.
     * 
     * <p>This method transitions the engine from READY to PLAYING state and begins
     * the continuous update-render cycle. The game loop handles delta time calculation,
     * fixed timestep updates for physics, and variable rendering.</p>
     * 
     * <p>While playing, the engine will:</p>
     * <ul>
     *   <li>Process input events from keyboard, mouse, and controllers</li>
     *   <li>Execute ECS systems for game logic</li>
     *   <li>Update physics simulation</li>
     *   <li>Render the current frame</li>
     *   <li>Synchronize with editor for hot-reload support</li>
     * </ul>
     * 
     * @throws IllegalStateException if the engine is not in READY state
     */
    void play();
    
    /**
     * Pauses game execution while maintaining the current state.
     * 
     * <p>This method transitions the engine from PLAYING to PAUSED state. The game
     * loop continues running but skips update operations, allowing for debugging,
     * UI interaction, or application switching without losing game state.</p>
     * 
     * @throws IllegalStateException if the engine is not in PLAYING state
     */
    void pause();
    
    /**
     * Resumes game execution from a paused state.
     * 
     * <p>This method transitions the engine from PAUSED back to PLAYING state,
     * resuming normal game loop operation from the exact point of pause.</p>
     * 
     * @throws IllegalStateException if the engine is not in PAUSED state
     */
    void resume();
    
    /**
     * Stops game execution and returns to the ready state.
     * 
     * <p>This method transitions the engine from PLAYING or PAUSED to READY state.
     * Game entities retain their current state, allowing for continued editing
     * and potential replay without full reinitialization.</p>
     * 
     * @throws IllegalStateException if the engine is not in PLAYING or PAUSED state
     */
    void stop();
    
    /**
     * Shuts down the game engine and releases all resources.
     * 
     * <p>This method performs a clean shutdown of all engine subsystems, releasing
     * GPU resources, closing file handles, and unregistering services. After
     * shutdown, the engine must be reinitialized to be used again.</p>
     * 
     * <p>Shutdown Sequence:</p>
     * <ol>
     *   <li>Stop all active game loops</li>
     *   <li>Save current scene state</li>
     *   <li>Release GPU resources</li>
     *   <li>Close audio devices</li>
     *   <li>Clear caches and temporary files</li>
     *   <li>Unregister OSGi services</li>
     * </ol>
     * 
     * @throws IllegalStateException if the engine is still playing
     */
    void shutdown();
    
    /**
     * Executes a single update tick for debugging or testing purposes.
     * 
     * <p>This method allows controlled advancement of game state without running
     * the full game loop. It is useful for unit testing, deterministic replay,
     * and frame-by-frame debugging scenarios.</p>
     * 
     * <p>Tick Behavior:</p>
     * <ul>
     *   <li>Delta time is set to the specified value</li>
     *   <li>All ECS systems are executed once</li>
     *   <li>Physics simulation advances by the delta time</li>
     *   <li>Rendering is performed with the updated state</li>
     * </ul>
     * 
     * @param deltaTime The elapsed time in seconds since the last update
     * @throws IllegalStateException if the engine is in PLAYING state
     */
    void tick(float deltaTime);
    
    /**
     * Registers a listener to receive engine lifecycle events.
     * 
     * <p>The listener will be notified of state changes, errors, and other
     * significant engine events. Multiple listeners can be registered simultaneously
     * and will receive events in registration order.</p>
     * 
     * <p>Event Types:</p>
     * <ul>
     *   <li>State change notifications</li>
     *   <li>Error and warning events</li>
     *   <li>Performance metrics updates</li>
     *   <li>Resource loading progress</li>
     * </ul>
     * 
     * @param listener The {@link IEngineLifecycleListener} to register
     * @throws IllegalArgumentException if listener is null
     */
    void addLifecycleListener(IEngineLifecycleListener listener);
    
    /**
     * Removes a previously registered lifecycle listener.
     * 
     * <p>After removal, the listener will no longer receive engine events.
     * If the listener was not registered, this method has no effect.</p>
     * 
     * @param listener The {@link IEngineLifecycleListener} to remove
     */
    void removeLifecycleListener(IEngineLifecycleListener listener);
    
    /**
     * Enumeration of possible engine operational states.
     * 
     * <p>This enum defines the complete lifecycle of a game engine instance,
     * from uninitialized through active operation to complete shutdown.</p>
     */
    enum EngineState {
        /** Engine has not been configured or initialized yet */
        UNINITIALIZED,
        
        /** Subsystems are being set up and configured */
        INITIALIZING,
        
        /** Engine is ready to play but not currently running */
        READY,
        
        /** Game is actively running and updating */
        PLAYING,
        
        /** Game execution is suspended but state is preserved */
        PAUSED,
        
        /** Engine is in the process of stopping */
        STOPPING,
        
        /** An unrecoverable error has occurred */
        ERROR
    }
}
