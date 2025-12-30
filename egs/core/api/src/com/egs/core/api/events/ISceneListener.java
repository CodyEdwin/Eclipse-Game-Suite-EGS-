/*
 * Eclipse Game Suite (EGS) - Scene Listener Interface
 * 
 * Defines the contract for receiving scene-related events.
 */
package com.egs.core.api.events;

import com.egs.core.api.ISceneManager.Scene;
import com.egs.core.api.ISceneManager.Entity;

/**
 * Interface for receiving scene events.
 * 
 * <p>Implement this interface to react to scene lifecycle events including
 * loading, activation, entity changes, and scene modifications.</p>
 * 
 * @author Eclipse Game Suite Development Team
 * @version 3.0.0
 * @since 1.0.0
 */
public interface ISceneListener {
    
    /**
     * Called when scene loading begins.
     * 
     * @param scenePath Path being loaded
     */
    default void onSceneLoading(String scenePath) {}
    
    /**
     * Called during scene loading progress.
     * 
     * @param scenePath Path being loaded
     * @param progress Progress from 0.0 to 1.0
     * @param message Current loading message
     */
    default void onSceneLoadingProgress(String scenePath, float progress, String message) {}
    
    /**
     * Called when a scene is loaded.
     * 
     * @param scene The loaded scene
     */
    default void onSceneLoaded(Scene scene) {}
    
    /**
     * Called if scene loading fails.
     * 
     * @param scenePath Path that failed to load
     * @param error The error that occurred
     */
    default void onSceneLoadFailed(String scenePath, Throwable error) {}
    
    /**
     * Called when a new scene is created.
     * 
     * @param scene The created scene
     */
    default void onSceneCreated(Scene scene) {}
    
    /**
     * Called when a scene is saved.
     * 
     * @param scene The saved scene
     */
    default void onSceneSaved(Scene scene) {}
    
    /**
     * Called when a scene is about to be unloaded.
     * 
     * @param scene The scene being unloaded
     */
    default void onSceneUnloading(Scene scene) {}
    
    /**
     * Called when a scene is unloaded.
     * 
     * @param sceneId ID of the unloaded scene
     */
    default void onSceneUnloaded(String sceneId) {}
    
    /**
     * Called when a scene is activated.
     * 
     * @param scene The activated scene
     */
    default void onSceneActivated(Scene scene) {}
    
    /**
     * Called when the current scene is deactivated.
     * 
     * @param scene The deactivated scene
     */
    default void onSceneDeactivated(Scene scene) {}
    
    /**
     * Called when an entity is created.
     * 
     * @param entity The created entity
     */
    default void onEntityCreated(Entity entity) {}
    
    /**
     * Called when an entity is about to be destroyed.
     * 
     * @param entity The entity being destroyed
     */
    default void onEntityDestroying(Entity entity) {}
    
    /**
     * Called when an entity is destroyed.
     * 
     * @param entityId ID of the destroyed entity
     * @param sceneId ID of the containing scene
     */
    default void onEntityDestroyed(long entityId, String sceneId) {}
    
    /**
     * Called when an entity's parent changes.
     * 
     * @param entity The entity that changed
     * @param oldParent The old parent entity
     * @param newParent The new parent entity
     */
    default void onEntityParentChanged(Entity entity, Entity oldParent, Entity newParent) {}
    
    /**
     * Called when an entity's name changes.
     * 
     * @param entity The entity that changed
     * @param oldName The old name
     * @param newName The new name
     */
    default void onEntityNameChanged(Entity entity, String oldName, String newName) {}
    
    /**
     * Called when a component is attached to an entity.
     * 
     * @param entity The entity
     * @param componentType The component type that was attached
     */
    default void onComponentAdded(Entity entity, String componentType) {}
    
    /**
     * Called when a component is removed from an entity.
     * 
     * @param entity The entity
     * @param componentType The component type that was removed
     */
    default void onComponentRemoved(Entity entity, String componentType) {}
    
    /**
     * Called when an entity's transform changes.
     * 
     * @param entity The entity that changed
     */
    default void onEntityTransformChanged(Entity entity) {}
    
    /**
     * Called when an entity is enabled.
     * 
     * @param entity The enabled entity
     */
    default void onEntityEnabled(Entity entity) {}
    
    /**
     * Called when an entity is disabled.
     * 
     * @param entity The disabled entity
     */
    default void onEntityDisabled(Entity entity) {}
    
    /**
     * Called when a tag is added to an entity.
     * 
     * @param entity The entity
     * @param tag The tag that was added
     */
    default void onTagAdded(Entity entity, String tag) {}
    
    /**
     * Called when a tag is removed from an entity.
     * 
     * @param entity The entity
     * @param tag The tag that was removed
     */
    default void onTagRemoved(Entity entity, String tag) {}
    
    /**
     * Called when the scene becomes dirty (unsaved changes).
     * 
     * @param scene The dirty scene
     */
    default void onSceneDirty(Scene scene) {}
    
    /**
     * Called when the scene hierarchy changes.
     * 
     * @param scene The affected scene
     * @param changeType Type of hierarchy change
     */
    default void onHierarchyChanged(Scene scene, HierarchyChangeType changeType) {}
    
    /**
     * Types of hierarchy changes.
     */
    enum HierarchyChangeType {
        ENTITY_CREATED,
        ENTITY_DESTROYED,
        PARENT_CHANGED,
        ORDER_CHANGED,
        COMPONENT_ADDED,
        COMPONENT_REMOVED
    }
}
