/*
 * Eclipse Game Suite (EGS) - Scene Manager Interface
 * 
 * Defines the contract for scene management operations in EGS.
 * This interface provides comprehensive control over scene loading,
 * entity hierarchy, and scene transitions.
 */
package com.egs.core.api;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

/**
 * Service interface for managing game scenes and their entity hierarchies.
 * 
 * <p>The ISceneManager is the central authority for scene-related operations
 * in the Eclipse Game Suite. It handles scene loading, entity creation and
 * destruction, parent-child relationships, and scene transitions with smooth
 * cross-fading or instant switching.</p>
 * 
 * <p>Scene Structure:</p>
 * <ul>
 *   <li>Scenes form the top-level containers for game content</li>
 *   <li>Each scene contains a hierarchical tree of entities</li>
 *   <li>Entities can have multiple components attached</li>
 *   <li>Transform hierarchy affects child entity behavior</li>
 * </ul>
 * 
 * <p>Service Properties:</p>
 * <ul>
 *   <li>OSGi Service Property: com.egs.service.type=scene-manager</li>
 *   <li>Cardinality: singleton-global</li>
 *   <li>Activation: Automatic via Declarative Services</li>
 * </ul>
 * 
 * @author Eclipse Game Suite Development Team
 * @version 3.0.0
 * @since 1.0.0
 */
public interface ISceneManager {
    
    /**
     * Retrieves the currently active scene.
     * 
     * @return Optional containing the active scene, or empty if no scene is loaded
     */
    Optional<Scene> getActiveScene();
    
    /**
     * Retrieves all loaded scenes.
     * 
     * @return List of all currently loaded scenes
     */
    List<Scene> getLoadedScenes();
    
    /**
     * Checks if a scene is currently loaded.
     * 
     * @param sceneId The unique identifier of the scene
     * @return true if the scene is loaded
     */
    boolean isSceneLoaded(String sceneId);
    
    /**
     * Loads a scene asynchronously from the specified path.
     * 
     * <p>This method initiates an asynchronous load operation, returning immediately
     * with a CompletableFuture that will complete when the scene is fully loaded.
     * During loading, progress events will be fired to update listeners.</p>
     * 
     * <p>Loading Process:</p>
     * <ol>
     *   <li>Validate scene file exists and is readable</li>
     *   <li>Parse scene metadata and entity definitions</li>
     *   <li>Load referenced assets (textures, models, audio)</li>
     *   <li>Create entity hierarchy and attach components</li>
     *   <li>Initialize systems and event listeners</li>
     *   <li>Fire scene loaded event</li>
     * </ol>
     * 
     * @param scenePath Path to the scene file (.egsscene format)
     * @return CompletableFuture that completes with the loaded scene
     */
    CompletableFuture<Scene> loadSceneAsync(String scenePath);
    
    /**
     * Loads a scene synchronously from the specified path.
     * 
     * <p>This method blocks until the scene is fully loaded. For better user
     * experience, prefer using {@link #loadSceneAsync(String)} for large scenes.</p>
     * 
     * @param scenePath Path to the scene file
     * @return The loaded scene
     * @throws SceneLoadException if loading fails
     */
    Scene loadScene(String scenePath);
    
    /**
     * Creates a new empty scene with the specified name.
     * 
     * <p>This method creates a new scene with a root entity and basic setup.
     * The scene is not automatically saved - call {@link Scene#save()} when ready.</p>
     * 
     * @param sceneName Name for the new scene
     * @param sceneId Unique identifier for the scene
     * @return The newly created scene
     * @throws IllegalArgumentException if sceneId already exists
     */
    Scene createScene(String sceneName, String sceneId);
    
    /**
     * Saves the specified scene to its source file.
     * 
     * <p>This method serializes the scene hierarchy, entity data, and component
     * configurations to the scene's source file. The scene must have been loaded
     * from or saved to a file previously.</p>
     * 
     * @param scene The scene to save
     * @throws IllegalStateException if scene has no source path
     * @throws SceneSaveException if serialization fails
     */
    void saveScene(Scene scene);
    
    /**
     * Saves the scene to a specific file path.
     * 
     * <p>This method serializes the scene to the specified file, updating the
     * scene's source path for future save operations.</p>
     * 
     * @param scene The scene to save
     * @param path The destination file path
     * @throws SceneSaveException if serialization fails
     */
    void saveSceneAs(Scene scene, String path);
    
    /**
     * Unloads the specified scene and releases its resources.
     * 
     * <p>This method removes the scene from the loaded scenes list and releases
     * all associated resources including entities, components, and loaded assets.
     * If the scene is active, it will be deactivated first.</p>
     * 
     * @param scene The scene to unload
     */
    void unloadScene(Scene scene);
    
    /**
     * Unloads all loaded scenes.
     * 
     * <p>This convenience method unloads all scenes, useful during application
     * shutdown or when loading a completely new game project.</p>
     */
    void unloadAllScenes();
    
    /**
     * Activates the specified scene, making it the current active scene.
     * 
     * <p>When a scene becomes active, all its entities are enabled and their
     * update methods will be called. The previously active scene is deactivated
     * but remains loaded.</p>
     * 
     * <p>Activation Sequence:</p>
     * <ol>
     *   <li>Deactivate current active scene (if any)</li>
     *   <li>Fire scene deactivating event</li>
     *   <li>Activate new scene</li>
     *   <li>Initialize new scene systems</li>
     *   <li>Fire scene activated event</li>
     * </ol>
     * 
     * @param scene The scene to activate
     * @throws IllegalArgumentException if scene is not loaded
     */
    void activateScene(Scene scene);
    
    /**
     * Deactivates the current active scene.
     * 
     * <p>When a scene is deactivated, all its entities are disabled and stop
     * receiving update calls. The scene remains loaded and can be reactivated.</p>
     */
    void deactivateCurrentScene();
    
    /**
     * Creates a new entity as a child of the specified parent.
     * 
     * <p>This factory method creates a new entity with a unique ID and attaches
     * it to the entity hierarchy under the specified parent. If no parent is
     * specified, the entity becomes a direct child of the scene root.</p>
     * 
     * @param parent The parent entity (null for root)
     * @param name The name for the new entity
     * @return The newly created entity
     */
    Entity createEntity(Entity parent, String name);
    
    /**
     * Creates a new entity with the specified components.
     * 
     * <p>This factory method creates a new entity and immediately attaches
     * the specified components. This is useful for creating common entity types
     * with predefined component configurations.</p>
     * 
     * @param parent The parent entity (null for root)
     * @param name The name for the new entity
     * @param components The components to attach
     * @return The newly created entity
     */
    Entity createEntityWithComponents(Entity parent, String name, Component... components);
    
    /**
     * Duplicates an existing entity and its hierarchy.
     * 
     * <p>This method creates a deep copy of the specified entity, including all
     * child entities and their components. The copied entities are given new
     * unique IDs and are added to the same parent.</p>
     * 
     * @param entity The entity to duplicate
     * @param newName The name for the copy (null to append "_copy")
     * @return The duplicated entity
     */
    Entity duplicateEntity(Entity entity, String newName);
    
    /**
     * Destroys an entity and its entire hierarchy.
     * 
     * <p>This method removes the specified entity and all its children from
     * the scene, releasing all associated resources. This operation cannot
     * be undone.</p>
     * 
     * @param entity The entity to destroy
     */
    void destroyEntity(Entity entity);
    
    /**
     * Finds an entity by its unique ID.
     * 
     * @param entityId The unique entity identifier
     * @return Optional containing the entity if found
     */
    Optional<Entity> findEntityById(long entityId);
    
    /**
     * Finds an entity by its name within the active scene.
     * 
     * <p>This method searches the entity hierarchy for an entity with the
     * specified name. If multiple entities share the same name, the first
     * one found is returned.</p>
     * 
     * @param name The entity name to search for
     * @return Optional containing the first matching entity
     */
    Optional<Entity> findEntityByName(String name);
    
    /**
     * Finds all entities with the specified tag.
     * 
     * <p>This method searches the active scene for all entities that have
     * been tagged with the specified string.</p>
     * 
     * @param tag The tag to search for
     * @return List of all entities with the tag (may be empty)
     */
    List<Entity> findEntitiesByTag(String tag);
    
    /**
     * Finds all entities with the specified component type.
     * 
     * <p>This method uses the ECS query system to find all entities in the
     * active scene that have the specified component type attached.</p>
     * 
     * @param componentClass The component class to search for
     * @return List of all entities with the component
     */
    <T extends Component> List<Entity> findEntitiesWithComponent(Class<T> componentClass);
    
    /**
     * Registers a listener for scene events.
     * 
     * @param listener The listener to register
     */
    void addSceneListener(ISceneListener listener);
    
    /**
     * Removes a previously registered scene listener.
     * 
     * @param listener The listener to remove
     */
    void removeSceneListener(ISceneListener listener);
    
    /**
     * Represents a complete scene containing an entity hierarchy.
     */
    interface Scene {
        
        /**
         * Returns the unique identifier for this scene.
         * 
         * @return Scene identifier string
         */
        String getId();
        
        /**
         * Returns the human-readable name of this scene.
         * 
         * @return Scene name
         */
        String getName();
        
        /**
         * Sets the scene name.
         * 
         * @param name The new name
         */
        void setName(String name);
        
        /**
         * Returns the source file path for this scene.
         * 
         * @return Path to the scene file, or null if unsaved
         */
        String getSourcePath();
        
        /**
         * Returns the root entity of this scene's hierarchy.
         * 
         * @return The root entity
         */
        Entity getRootEntity();
        
        /**
         * Returns all top-level entities in this scene.
         * 
         * @return List of direct children of the root
         */
        List<Entity> getTopLevelEntities();
        
        /**
         * Returns the total number of entities in this scene.
         * 
         * @return Entity count including hierarchy
         */
        int getEntityCount();
        
        /**
         * Returns whether this scene is currently active.
         * 
         * @return true if active
         */
        boolean isActive();
        
        /**
         * Returns whether this scene has unsaved changes.
         * 
         * @return true if modified
         */
        boolean isDirty();
        
        /**
         * Marks this scene as modified.
         */
        void setDirty();
        
        /**
         * Saves this scene to its source file.
         * 
         * @throws SceneSaveException if serialization fails
         */
        void save();
        
        /**
         * Saves this scene to a specific file.
         * 
         * @param path The destination file path
         * @throws SceneSaveException if serialization fails
         */
        void saveAs(String path);
        
        /**
         * Closes this scene and releases resources.
         */
        void close();
    }
    
    /**
     * Represents an entity within a scene hierarchy.
     */
    interface Entity {
        
        /**
         * Returns the unique identifier for this entity.
         * 
         * @return Entity ID
         */
        long getId();
        
        /**
         * Returns the name of this entity.
         * 
         * @return Entity name
         */
        String getName();
        
        /**
         * Sets the entity name.
         * 
         * @param name The new name
         */
        void setName(String name);
        
        /**
         * Returns the scene containing this entity.
         * 
         * @return The parent scene
         */
        Scene getScene();
        
        /**
         * Returns the parent entity, or null if this is a root entity.
         * 
         * @return Parent entity or null
         */
        Entity getParent();
        
        /**
         * Returns all direct children of this entity.
         * 
         * @return List of child entities
         */
        List<Entity> getChildren();
        
        /**
         * Returns the depth of this entity in the hierarchy.
         * 
         * @return Depth from root (root = 0)
         */
        int getDepth();
        
        /**
         * Checks if this entity is a descendant of the specified entity.
         * 
         * @param ancestor The potential ancestor
         * @return true if ancestor is in the parent chain
         */
        boolean isDescendantOf(Entity ancestor);
        
        /**
         * Adds a tag to this entity.
         * 
         * @param tag The tag to add
         */
        void addTag(String tag);
        
        /**
         * Removes a tag from this entity.
         * 
         * @param tag The tag to remove
         */
        void removeTag(String tag);
        
        /**
         * Checks if this entity has the specified tag.
         * 
         * @param tag The tag to check
         * @return true if the tag exists
         */
        boolean hasTag(String tag);
        
        /**
         * Returns all tags attached to this entity.
         * 
         * @return Set of tags
         */
        java.util.Set<String> getTags();
        
        /**
         * Checks if this entity has the specified component.
         * 
         * @param componentClass The component class
         * @return true if attached
         */
        boolean hasComponent(Class<? extends Component> componentClass);
        
        /**
         * Gets the specified component if attached.
         * 
         * @param componentClass The component class
         * @param <T> Component type
         * @return Optional containing the component
         */
        <T extends Component> Optional<T> getComponent(Class<T> componentClass);
        
        /**
         * Returns all components attached to this entity.
         * 
         * @return List of all components
         */
        List<Component> getAllComponents();
        
        /**
         * Attaches a component to this entity.
         * 
         * @param component The component to attach
         * @throws IllegalArgumentException if component is null
         */
        void addComponent(Component component);
        
        /**
         * Removes the specified component.
         * 
         * @param componentClass The component class to remove
         * @return The removed component, or null if not found
         */
        <T extends Component> T removeComponent(Class<T> componentClass);
        
        /**
         * Enables this entity and all its children.
         */
        void enable();
        
        /**
         * Disables this entity and all its children.
         */
        void disable();
        
        /**
         * Checks if this entity is enabled.
         * 
         * @return true if enabled
         */
        boolean isEnabled();
        
        /**
         * Checks if this entity and all its parents are enabled.
         * 
         * @return true if fully enabled in hierarchy
         */
        boolean isEffectivelyEnabled();
        
        /**
         * Creates a copy of this entity as a sibling.
         * 
         * @param newName Name for the copy
         * @return The duplicated entity
         */
        Entity duplicate(String newName);
        
        /**
         * Destroys this entity and its children.
         */
        void destroy();
        
        /**
         * Returns the world transform matrix for this entity.
         * 
         * @return 4x4 transformation matrix
         */
        Matrix4 getWorldTransform();
        
        /**
         * Returns the local transform matrix for this entity.
         * 
         * @return 4x4 transformation matrix
         */
        Matrix4 getLocalTransform();
        
        /**
         * Sets the local position.
         * 
         * @param x X coordinate
         * @param y Y coordinate
         * @param z Z coordinate
         */
        void setPosition(float x, float y, float z);
        
        /**
         * Sets the local rotation (Euler angles in degrees).
         * 
         * @param pitch Pitch angle
         * @param yaw Yaw angle
         * @param roll Roll angle
         */
        void setRotation(float pitch, float yaw, float roll);
        
        /**
         * Sets the local scale.
         * 
         * @param x X scale
         * @param y Y scale
         * @param z Z scale
         */
        void setScale(float x, float y, float z);
        
        /**
         * Translates the entity by the specified offset.
         * 
         * @param dx X offset
         * @param dy Y offset
         * @param dz Z offset
         */
        void translate(float dx, float dy, float dz);
        
        /**
         * Rotates the entity by the specified angles.
         * 
         * @param pitch Pitch angle
         * @param yaw Yaw angle
         * @param roll Roll angle
         */
        void rotate(float pitch, float yaw, float roll);
    }
    
    /**
     * Base interface for all entity components.
     */
    interface Component {
        
        /**
         * Returns the unique type identifier for this component.
         * 
         * @return Component type ID
         */
        String getTypeId();
        
        /**
         * Returns the entity this component is attached to.
         * 
         * @return Parent entity or null if detached
         */
        Entity getEntity();
        
        /**
         * Called when the component is attached to an entity.
         * 
         * @param entity The parent entity
         */
        void onAttach(Entity entity);
        
        /**
         * Called when the component is detached from an entity.
         */
        void onDetach();
        
        /**
         * Called each frame while the entity is enabled.
         * 
         * @param deltaTime Time since last frame in seconds
         */
        void update(float deltaTime);
        
        /**
         * Creates a copy of this component.
         * 
         * @return A new component instance with copied data
         */
        Component clone();
        
        /**
         * Serializes this component to a data structure.
         * 
         * @return Serializable representation
         */
        java.util.Map<String, Object> serialize();
        
        /**
         * Deserializes this component from a data structure.
         * 
         * @param data The serialized data
         */
        void deserialize(java.util.Map<String, Object> data);
    }
    
    /**
     * 4x4 transformation matrix for entity transforms.
     */
    interface Matrix4 {
        
        /**
         * Creates an identity matrix.
         * 
         * @return Identity matrix
         */
        static Matrix4 identity() {
            return null; // Implementation in core.impl
        }
        
        /**
         * Creates a translation matrix.
         * 
         * @param x X translation
         * @param y Y translation
         * @param z Z translation
         * @return Translation matrix
         */
        static Matrix4 translation(float x, float y, float z) {
            return null; // Implementation in core.impl
        }
        
        /**
         * Creates a rotation matrix from Euler angles.
         * 
         * @param pitch Pitch in degrees
         * @param yaw Yaw in degrees
         * @param roll Roll in degrees
         * @return Rotation matrix
         */
        static Matrix4 rotation(float pitch, float yaw, float roll) {
            return null; // Implementation in core.impl
        }
        
        /**
         * Creates a scaling matrix.
         * 
         * @param x X scale
         * @param y Y scale
         * @param z Z scale
         * @return Scaling matrix
         */
        static Matrix4 scale(float x, float y, float z) {
            return null; // Implementation in core.impl
        }
        
        /**
         * Multiplies this matrix with another.
         * 
         * @param other The matrix to multiply
         * @return Result matrix
         */
        Matrix4 multiply(Matrix4 other);
        
        /**
         * Inverts this matrix.
         * 
         * @return Inverted matrix
         */
        Matrix4 invert();
        
        /**
         * Transposes this matrix.
         * 
         * @return Transposed matrix
         */
        Matrix4 transpose();
        
        /**
         * Transforms a vector by this matrix.
         * 
         * @param x X component
         * @param y Y component
         * @param z Z component
         * @param w W component
         * @return Transformed vector as array
         */
        float[] transform(float x, float y, float z, float w);
    }
}
