/*
 * Eclipse Game Suite (EGS) - Engine Configuration
 * 
 * Defines the configuration parameters for initializing the game engine.
 * This class encapsulates all settings required to configure the engine
 * subsystems including graphics, audio, physics, and resource management.
 */
package com.egs.core.api;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Configuration container for all engine initialization parameters.
 * 
 * <p>The EngineConfiguration class provides a structured approach to configuring
 * the Eclipse Game Suite engine. All configuration is validated before use,
 * and sensible defaults are applied for unspecified parameters. This class
 * is immutable - to create a modified configuration, use the builder pattern.</p>
 * 
 * <p>Configuration Categories:</p>
 * <ul>
 *   <li>Graphics settings (API, resolution, display mode)</li>
 *   <li>Audio settings (device, channels, buffer size)</li>
 *   <li>Physics settings (engine, gravity, solver iterations)</li>
 *   <li>Resource settings (paths, cache policies)</li>
 *   <li>Debug settings (logging, profiling, hot-reload)</li>
 * </ul>
 * 
 * <p>Example Usage:</p>
 * <pre>{@code
 * EngineConfiguration config = EngineConfiguration.builder()
 *     .graphicsAPI(GraphicsAPI.OPENGL)
 *     .windowSize(1920, 1080)
 *     .fullscreen(false)
 *     .vsync(true)
 *     .audioDevice("Default")
 *     .physicsEngine(PhysicsEngine.JBOX2D)
 *     .resourcePath("/assets")
 *     .enableDebugMode(true)
 *     .build();
 * 
 * engine.initialize(config);
 * }</pre>
 * 
 * @author Eclipse Game Suite Development Team
 * @version 3.0.0
 * @since 1.0.0
 */
public final class EngineConfiguration {
    
    /** The graphics API to use for rendering */
    private final GraphicsAPI graphicsAPI;
    
    /** Target window width in pixels */
    private final int windowWidth;
    
    /** Target window height in pixels */
    private final int windowHeight;
    
    /** Whether to run in fullscreen mode */
    private final boolean fullscreen;
    
    /** Whether to enable vertical synchronization */
    private final boolean vsync;
    
    /** Target frame rate (0 for unlimited) */
    private final int targetFPS;
    
    /** Anti-aliasing sample count (0 to disable) */
    private final int antiAliasingSamples;
    
    /** Audio output device name */
    private final String audioDevice;
    
    /** Audio buffer size in samples */
    private final int audioBufferSize;
    
    /** Physics engine to use */
    private final PhysicsEngine physicsEngine;
    
    /** Gravity vector for physics simulation */
    private final float gravityX;
    private final float gravityY;
    private final float gravityZ;
    
    /** Base path for game resources */
    private final String resourcePath;
    
    /** Additional resource paths for mod support */
    private final List<String> modPaths;
    
    /** Enable debug features and console */
    private final boolean debugMode;
    
    /** Enable hot-reload for editor integration */
    private final boolean hotReloadEnabled;
    
    /** Enable development shortcuts (cheats, god mode) */
    private final boolean developmentMode;
    
    /** Custom engine startup parameters */
    private final Map<String, Object> customParameters;
    
    /**
     * Private constructor - use the Builder pattern instead.
     */
    private EngineConfiguration(Builder builder) {
        this.graphicsAPI = builder.graphicsAPI != null ? builder.graphicsAPI : GraphicsAPI.OPENGL;
        this.windowWidth = builder.windowWidth > 0 ? builder.windowWidth : 1280;
        this.windowHeight = builder.windowHeight > 0 ? builder.windowHeight : 720;
        this.fullscreen = builder.fullscreen;
        this.vsync = builder.vsync;
        this.targetFPS = builder.targetFPS > 0 ? builder.targetFPS : 60;
        this.antiAliasingSamples = Math.max(0, Math.min(builder.antiAliasingSamples, 16));
        this.audioDevice = builder.audioDevice != null ? builder.audioDevice : "Default";
        this.audioBufferSize = builder.audioBufferSize > 0 ? builder.audioBufferSize : 512;
        this.physicsEngine = builder.physicsEngine != null ? builder.physicsEngine : PhysicsEngine.JBOX2D;
        this.gravityX = builder.gravityX;
        this.gravityY = builder.gravityY;
        this.gravityZ = builder.gravityZ;
        this.resourcePath = builder.resourcePath != null ? builder.resourcePath : "assets";
        this.modPaths = List.copyOf(builder.modPaths);
        this.debugMode = builder.debugMode;
        this.hotReloadEnabled = builder.hotReloadEnabled;
        this.developmentMode = builder.developmentMode;
        this.customParameters = Map.copyOf(builder.customParameters);
    }
    
    // Getters
    
    /**
     * Returns the configured graphics API.
     * 
     * @return The {@link GraphicsAPI} enumeration value
     */
    public GraphicsAPI getGraphicsAPI() {
        return graphicsAPI;
    }
    
    /**
     * Returns the target window width in pixels.
     * 
     * @return Window width as a positive integer
     */
    public int getWindowWidth() {
        return windowWidth;
    }
    
    /**
     * Returns the target window height in pixels.
     * 
     * @return Window height as a positive integer
     */
    public int getWindowHeight() {
        return windowHeight;
    }
    
    /**
     * Returns whether fullscreen mode is enabled.
     * 
     * @return true if fullscreen, false for windowed mode
     */
    public boolean isFullscreen() {
        return fullscreen;
    }
    
    /**
     * Returns whether vertical synchronization is enabled.
     * 
     * @return true if VSync is enabled
     */
    public boolean isVsync() {
        return vsync;
    }
    
    /**
     * Returns the target frame rate.
     * 
     * @return Target FPS (0 means unlimited)
     */
    public int getTargetFPS() {
        return targetFPS;
    }
    
    /**
     * Returns the anti-aliasing sample count.
     * 
     * @return MSAA samples (0 means disabled)
     */
    public int getAntiAliasingSamples() {
        return antiAliasingSamples;
    }
    
    /**
     * Returns the configured audio device name.
     * 
     * @return Audio device identifier
     */
    public String getAudioDevice() {
        return audioDevice;
    }
    
    /**
     * Returns the audio buffer size in samples.
     * 
     * @return Buffer size as a positive integer
     */
    public int getAudioBufferSize() {
        return audioBufferSize;
    }
    
    /**
     * Returns the configured physics engine.
     * 
     * @return The {@link PhysicsEngine} enumeration value
     */
    public PhysicsEngine getPhysicsEngine() {
        return physicsEngine;
    }
    
    /**
     * Returns the X component of gravity.
     * 
     * @return Gravity force in X direction
     */
    public float getGravityX() {
        return gravityX;
    }
    
    /**
     * Returns the Y component of gravity.
     * 
     * @return Gravity force in Y direction
     */
    public float getGravityY() {
        return gravityY;
    }
    
    /**
     * Returns the Z component of gravity.
     * 
     * @return Gravity force in Z direction (for 3D physics)
     */
    public float getGravityZ() {
        return gravityZ;
    }
    
    /**
     * Returns the base resource path.
     * 
     * @return Resource directory path
     */
    public String getResourcePath() {
        return resourcePath;
    }
    
    /**
     * Returns the list of mod resource paths.
     * 
     * @return Immutable list of mod paths
     */
    public List<String> getModPaths() {
        return modPaths;
    }
    
    /**
     * Returns whether debug mode is enabled.
     * 
     * @return true if debug features are enabled
     */
    public boolean isDebugMode() {
        return debugMode;
    }
    
    /**
     * Returns whether hot-reload is enabled for editor integration.
     * 
     * @return true if hot-reload is enabled
     */
    public boolean isHotReloadEnabled() {
        return hotReloadEnabled;
    }
    
    /**
     * Returns whether development mode is enabled.
     * 
     * @return true if development features are enabled
     */
    public boolean isDevelopmentMode() {
        return developmentMode;
    }
    
    /**
     * Returns a custom parameter value.
     * 
     * @param key The parameter key
     * @return Optional containing the value if present
     */
    public Optional<Object> getCustomParameter(String key) {
        return Optional.ofNullable(customParameters.get(key));
    }
    
    /**
     * Returns all custom parameters as an unmodifiable map.
     * 
     * @return Map of custom parameter keys to values
     */
    public Map<String, Object> getCustomParameters() {
        return customParameters;
    }
    
    /**
     * Creates a new builder initialized with values from this configuration.
     * 
     * @return A new {@link Builder} instance
     */
    public Builder toBuilder() {
        return new Builder()
            .graphicsAPI(this.graphicsAPI)
            .windowSize(this.windowWidth, this.windowHeight)
            .fullscreen(this.fullscreen)
            .vsync(this.vsync)
            .targetFPS(this.targetFPS)
            .antiAliasingSamples(this.antiAliasingSamples)
            .audioDevice(this.audioDevice)
            .audioBufferSize(this.audioBufferSize)
            .physicsEngine(this.physicsEngine)
            .gravity(this.gravityX, this.gravityY, this.gravityZ)
            .resourcePath(this.resourcePath)
            .modPaths(this.modPaths)
            .debugMode(this.debugMode)
            .hotReloadEnabled(this.hotReloadEnabled)
            .developmentMode(this.developmentMode);
    }
    
    /**
     * Creates a new builder with default configuration values.
     * 
     * @return A new {@link Builder} with default settings
     */
    public static Builder builder() {
        return new Builder();
    }
    
    /**
     * Builder class for constructing EngineConfiguration instances.
     */
    public static final class Builder {
        private GraphicsAPI graphicsAPI;
        private int windowWidth;
        private int windowHeight;
        private boolean fullscreen;
        private boolean vsync;
        private int targetFPS;
        private int antiAliasingSamples;
        private String audioDevice;
        private int audioBufferSize;
        private PhysicsEngine physicsEngine;
        private float gravityX;
        private float gravityY;
        private float gravityZ;
        private String resourcePath;
        private List<String> modPaths = List.of();
        private boolean debugMode;
        private boolean hotReloadEnabled;
        private boolean developmentMode;
        private Map<String, Object> customParameters = Map.of();
        
        private Builder() {
            // Default gravity (Earth-like)
            this.gravityX = 0.0f;
            this.gravityY = -9.81f;
            this.gravityZ = 0.0f;
        }
        
        /**
         * Sets the graphics API to use for rendering.
         * 
         * @param graphicsAPI The {@link GraphicsAPI} to use
         * @return This builder for chaining
         */
        public Builder graphicsAPI(GraphicsAPI graphicsAPI) {
            this.graphicsAPI = graphicsAPI;
            return this;
        }
        
        /**
         * Sets the window dimensions.
         * 
         * @param width Window width in pixels
         * @param height Window height in pixels
         * @return This builder for chaining
         */
        public Builder windowSize(int width, int height) {
            this.windowWidth = width;
            this.windowHeight = height;
            return this;
        }
        
        /**
         * Sets the window width.
         * 
         * @param width Window width in pixels
         * @return This builder for chaining
         */
        public Builder windowWidth(int width) {
            this.windowWidth = width;
            return this;
        }
        
        /**
         * Sets the window height.
         * 
         * @param height Window height in pixels
         * @return This builder for chaining
         */
        public Builder windowHeight(int height) {
            this.windowHeight = height;
            return this;
        }
        
        /**
         * Sets whether to run in fullscreen mode.
         * 
         * @param fullscreen true for fullscreen, false for windowed
         * @return This builder for chaining
         */
        public Builder fullscreen(boolean fullscreen) {
            this.fullscreen = fullscreen;
            return this;
        }
        
        /**
         * Sets whether to enable vertical synchronization.
         * 
         * @param vsync true to enable VSync
         * @return This builder for chaining
         */
        public Builder vsync(boolean vsync) {
            this.vsync = vsync;
            return this;
        }
        
        /**
         * Sets the target frame rate.
         * 
         * @param fps Target FPS (0 for unlimited)
         * @return This builder for chaining
         */
        public Builder targetFPS(int fps) {
            this.targetFPS = fps;
            return this;
        }
        
        /**
         * Sets the anti-aliasing sample count.
         * 
         * @param samples MSAA samples (typically 0, 2, 4, 8, 16)
         * @return This builder for chaining
         */
        public Builder antiAliasingSamples(int samples) {
            this.antiAliasingSamples = samples;
            return this;
        }
        
        /**
         * Sets the audio output device.
         * 
         * @param device Audio device name or "Default" for system default
         * @return This builder for chaining
         */
        public Builder audioDevice(String device) {
            this.audioDevice = device;
            return this;
        }
        
        /**
         * Sets the audio buffer size.
         * 
         * @param bufferSize Buffer size in samples
         * @return This builder for chaining
         */
        public Builder audioBufferSize(int bufferSize) {
            this.audioBufferSize = bufferSize;
            return this;
        }
        
        /**
         * Sets the physics engine to use.
         * 
         * @param physicsEngine The {@link PhysicsEngine} to use
         * @return This builder for chaining
         */
        public Builder physicsEngine(PhysicsEngine physicsEngine) {
            this.physicsEngine = physicsEngine;
            return this;
        }
        
        /**
         * Sets the gravity vector for physics simulation.
         * 
         * @param x X component of gravity
         * @param y Y component of gravity
         * @param z Z component of gravity
         * @return This builder for chaining
         */
        public Builder gravity(float x, float y, float z) {
            this.gravityX = x;
            this.gravityY = y;
            this.gravityZ = z;
            return this;
        }
        
        /**
         * Sets the base resource path.
         * 
         * @param path Path to the resources directory
         * @return This builder for chaining
         */
        public Builder resourcePath(String path) {
            this.resourcePath = path;
            return this;
        }
        
        /**
         * Sets the list of mod resource paths.
         * 
         * @param paths List of mod resource paths
         * @return This builder for chaining
         */
        public Builder modPaths(List<String> paths) {
            this.modPaths = paths;
            return this;
        }
        
        /**
         * Sets whether debug mode is enabled.
         * 
         * @param debugMode true to enable debug features
         * @return This builder for chaining
         */
        public Builder debugMode(boolean debugMode) {
            this.debugMode = debugMode;
            return this;
        }
        
        /**
         * Sets whether hot-reload is enabled.
         * 
         * @param hotReloadEnabled true to enable hot-reload
         * @return This builder for chaining
         */
        public Builder hotReloadEnabled(boolean hotReloadEnabled) {
            this.hotReloadEnabled = hotReloadEnabled;
            return this;
        }
        
        /**
         * Sets whether development mode is enabled.
         * 
         * @param developmentMode true to enable development features
         * @return This builder for chaining
         */
        public Builder developmentMode(boolean developmentMode) {
            this.developmentMode = developmentMode;
            return this;
        }
        
        /**
         * Adds a custom parameter to the configuration.
         * 
         * @param key Parameter key
         * @param value Parameter value
         * @return This builder for chaining
         */
        public Builder customParameter(String key, Object value) {
            this.customParameters = new java.util.HashMap<>(this.customParameters);
            this.customParameters.put(key, value);
            return this;
        }
        
        /**
         * Builds the EngineConfiguration with current settings.
         * 
         * @return A new immutable {@link EngineConfiguration}
         */
        public EngineConfiguration build() {
            return new EngineConfiguration(this);
        }
    }
    
    /**
     * Enumeration of supported graphics APIs.
     */
    public enum GraphicsAPI {
        /** OpenGL 4.5+ core profile */
        OPENGL,
        
        /** OpenGL ES 3.0+ for mobile/web */
        OPENGL_ES,
        
        /** Vulkan 1.3+ for modern desktops */
        VULKAN,
        
        /** DirectX 12 for Windows */
        DIRECTX12,
        
        /** Metal for macOS/iOS */
        METAL,
        
        /** WebGPU for web applications */
        WEBGPU
    }
    
    /**
     * Enumeration of supported physics engines.
     */
    public enum PhysicsEngine {
        /** JBox2D - 2D physics engine */
        JBOX2D,
        
        /** Bullet Physics - 3D physics engine */
        BULLET,
        
        /** PhysX - NVIDIA physics engine */
        PHYSX,
        
        /** No physics simulation */
        NONE
    }
}
