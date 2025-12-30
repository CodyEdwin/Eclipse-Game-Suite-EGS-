/*
 * Eclipse Game Suite (EGS) - Lifecycle and Event Interfaces
 * 
 * Defines the contract for engine lifecycle events and listeners.
 * This package provides comprehensive event handling for the EGS ecosystem.
 */
package com.egs.core.api.events;

import com.egs.core.api.EngineConfiguration;

/**
 * Interface for receiving engine lifecycle events.
 * 
 * <p>The IEngineLifecycleListener provides callbacks for all major engine state
 * transitions and lifecycle events. Implement this interface to react to engine
 * initialization, play/pause/stop events, and error conditions.</p>
 * 
 * <p>Event Order:</p>
 * <ol>
 *   <li>Initializing - Subsystems being configured</li>
 *   <li>Initialized - All subsystems ready</li>
 *   <li>Playing - Game loop active</li>
 *   <li>Paused - Game loop suspended</li>
 *   <li>Stopped - Game loop stopped, state preserved</li>
 *   <li>ShuttingDown - Resources being released</li>
 *   <li>ShutDown - All resources released</li>
 * </ol>
 * 
 * @author Eclipse Game Suite Development Team
 * @version 3.0.0
 * @since 1.0.0
 */
public interface IEngineLifecycleListener {
    
    /**
     * Called when engine initialization begins.
     * 
     * @param configuration The configuration being applied
     */
    default void onInitializing(EngineConfiguration configuration) {}
    
    /**
     * Called when engine initialization completes successfully.
     */
    default void onInitialized() {}
    
    /**
     * Called if engine initialization fails.
     * 
     * @param error The exception that caused the failure
     */
    default void onInitializationFailed(Throwable error) {}
    
    /**
     * Called when the engine starts playing.
     * 
     * @param fromState The previous engine state
     */
    default void onPlaying(com.egs.core.api.IGameEngine.EngineState fromState) {}
    
    /**
     * Called when the engine pauses.
     * 
     * @param toState The state transitioning to
     */
    default void onPaused(com.egs.core.api.IGameEngine.EngineState toState) {}
    
    /**
     * Called when the engine stops playing.
     * 
     * @param fromState The previous engine state
     */
    default void onStopped(com.egs.core.api.IGameEngine.EngineState fromState) {}
    
    /**
     * Called when the engine begins shutdown.
     * 
     * @param reason Reason for shutdown
     */
    default void onShuttingDown(ShutdownReason reason) {}
    
    /**
     * Called when engine shutdown completes.
     * 
     * @param reason The reason for shutdown
     */
    default void onShutdown(com.egs.core.api.IGameEngine.EngineState previousState) {}
    
    /**
     * Called when an error occurs during engine operation.
     * 
     * @param error The error that occurred
     * @param fatal Whether the error is fatal
     */
    default void onError(Throwable error, boolean fatal) {}
    
    /**
     * Called each frame during active play.
     * 
     * @param deltaTime Time since last frame in seconds
     * @param totalTime Total elapsed time in seconds
     */
    default void onFrameUpdate(float deltaTime, float totalTime) {}
    
    /**
     * Called when performance metrics are updated.
     * 
     * @param fps Current frames per second
     * @param frameTime Average frame time in milliseconds
     * @param memoryUsage Current memory usage in bytes
     */
    default void onPerformanceUpdate(float fps, float frameTime, long memoryUsage) {}
    
    /**
     * Reasons for engine shutdown.
     */
    enum ShutdownReason {
        USER_REQUEST,
        APPLICATION_QUIT,
        ERROR_FATAL,
        RESOURCE_CLEANUP,
        SCENE_CHANGE,
        UNKNOWN
    }
}
