/*
 * Eclipse Game Suite (EGS) - Scene Manager Implementation
 * 
 * Implementation of the scene management service.
 * This class handles scene loading, entity hierarchy, and scene lifecycle.
 */
package com.egs.core.impl;

import com.egs.core.api.*;
import com.egs.core.api.events.ISceneListener;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Implementation of the ISceneManager interface.
 * 
 * <p>This class manages the complete lifecycle of game scenes including
 * loading, activation, entity hierarchy management, and serialization.</p>
 * 
 * <p>Key Responsibilities:</p>
 * <ul>
 *   <li>Scene loading and unloading</li>
 *   <li>Entity creation and destruction</li>
 *   <li>Parent-child entity relationships</li>
 *   <li>Scene activation and deactivation</li>
 *   <li>Scene serialization and persistence</li>
 * </ul>
 * 
 * @author Eclipse Game Suite Development Team
 * @version 3.0.0
 * @since 1.0.0
 */
public final class SceneManagerImpl implements ISceneManager {
    
    /** Logger instance for this class */
    private static final Logger logger = LoggerFactory.getLogger(SceneManagerImpl.class);
    
    /** Reference to the game engine */
    private final IGameEngine gameEngine;
    
    /** Map of loaded scenes by ID */
    private final Map<String, SceneImpl> scenes;
    
    /** Currently active scene */
    private volatile SceneImpl activeScene;
    
    /** Next entity ID */
    private final AtomicLong nextEntityId;
    
    /** Map of entity IDs to entities */
    private final Map<Long, EntityImpl> entities;
    
    /** Listeners for scene events */
    private final List<ISceneListener> listeners;
    
    /** Executor for async operations */
    private final ExecutorService executor;
    
    /**
     * Creates a new scene manager.
     * 
     * @param gameEngine Reference to the game engine
     */
    public SceneManagerImpl(IGameEngine gameEngine) {
        this.gameEngine = gameEngine;
        this.scenes = new ConcurrentHashMap<>();
        this.activeScene = null;
        this.nextEntityId = new AtomicLong(1);
        this.entities = new ConcurrentHashMap<>();
        this.listeners = new CopyOnWriteArrayList<>();
        this.executor = Executors.newCachedThreadPool(r -> {
            Thread thread = new Thread(r, "EGS-SceneLoader");
            thread.setDaemon(true);
            return thread;
        });
        
        logger.info("SceneManagerImpl created");
    }
    
    @Override
    public Optional<Scene> getActiveScene() {
        return Optional.ofNullable(activeScene);
    }
    
    @Override
    public List<Scene> getLoadedScenes() {
        return new ArrayList<>(scenes.values());
    }
    
    @Override
    public boolean isSceneLoaded(String sceneId) {
        return scenes.containsKey(sceneId);
    }
    
    @Override
    public CompletableFuture<Scene> loadSceneAsync(String scenePath) {
        return CompletableFuture.supplyAsync(() -> {
            logger.info("Loading scene asynchronously: {}", scenePath);
            Scene scene = loadScene(scenePath);
            return scene;
        }, executor);
    }
    
    @Override
    public Scene loadScene(String scenePath) {
        logger.info("Loading scene: {}", scenePath);
        
        // Fire loading event
        fireSceneLoading(scenePath, 0.0f, "Opening scene file");
        
        try {
            // Parse scene file
            fireSceneLoading(scenePath, 0.1f, "Parsing scene file");
            SceneData sceneData = parseSceneFile(scenePath);
            
            // Create scene instance
            fireSceneLoading(scenePath, 0.2f, "Creating scene");
            SceneImpl scene = new SceneImpl(sceneData.getId(), sceneData.getName(), scenePath);
            
            // Load entities
            fireSceneLoading(scenePath, 0.3f, "Loading entities");
            int totalEntities = sceneData.getEntities().size();
            int loadedEntities = 0;
            
            for (EntityData entityData : sceneData.getEntities()) {
                EntityImpl entity = loadEntity(entityData, null);
                scene.addEntity(entity);
                loadedEntities++;
                float progress = 0.3f + (0.6f * loadedEntities / totalEntities);
                fireSceneLoading(scenePath, progress, "Loading entity: " + entityData.getName());
            }
            
            // Register scene
            scenes.put(scene.getId(), scene);
            
            // Fire loaded event
            fireSceneLoaded(scene);
            
            logger.info("Scene loaded successfully: {} ({} entities)", scene.getId(), scene.getEntityCount());
            return scene;
            
        } catch (Exception e) {
            logger.error("Failed to load scene: {}", scenePath, e);
            fireSceneLoadFailed(scenePath, e);
            throw new SceneLoadException("Failed to load scene: " + scenePath, scenePath, e);
        }
    }
    
    @Override
    public Scene createScene(String sceneName, String sceneId) {
        if (scenes.containsKey(sceneId)) {
            throw new IllegalArgumentException("Scene ID already exists: " + sceneId);
        }
        
        SceneImpl scene = new SceneImpl(sceneId, sceneName, null);
        scenes.put(sceneId, scene);
        
        fireSceneCreated(scene);
        
        logger.info("Scene created: {} ({})", sceneName, sceneId);
        return scene;
    }
    
    @Override
    public void saveScene(Scene scene) {
        if (scene.getSourcePath() == null) {
            throw new IllegalStateException("Scene has no source path. Use saveAs() instead.");
        }
        
        saveSceneAs(scene, scene.getSourcePath());
    }
    
    @Override
    public void saveSceneAs(Scene scene, String path) {
        logger.info("Saving scene: {} to {}", scene.getId(), path);
        
        try {
            // Serialize scene data
            SceneData sceneData = serializeScene((SceneImpl) scene);
            
            // Write to file
            writeSceneFile(path, sceneData);
            
            logger.info("Scene saved successfully");
            
        } catch (Exception e) {
            logger.error("Failed to save scene: {}", path, e);
            throw new SceneSaveException("Failed to save scene: " + path, path, e);
        }
    }
    
    @Override
    public void unloadScene(Scene scene) {
        SceneImpl sceneImpl = (SceneImpl) scene;
        
        logger.info("Unloading scene: {}", scene.getId());
        
        // Fire unloading event
        fireSceneUnloading(scene);
        
        // Deactivate if active
        if (activeScene == sceneImpl) {
            deactivateCurrentScene();
        }
        
        // Destroy all entities
        for (EntityImpl entity : sceneImpl.getAllEntities()) {
            destroyEntityInternal(entity);
        }
        
        // Remove from map
        scenes.remove(scene.getId());
        
        // Fire unloaded event
        fireSceneUnloaded(scene.getId());
        
        logger.info("Scene unloaded: {}", scene.getId());
    }
    
    @Override
    public void unloadAllScenes() {
        logger.info("Unloading all scenes");
        
        // Copy list to avoid modification during iteration
        new ArrayList<>(scenes.values()).forEach(this::unloadScene);
        
        logger.info("All scenes unloaded");
    }
    
    @Override
    public void activateScene(Scene scene) {
        SceneImpl sceneImpl = (SceneImpl) scene;
        
        if (!scenes.containsKey(sceneImpl.getId())) {
            throw new IllegalArgumentException("Scene is not loaded: " + sceneImpl.getId());
        }
        
        // Deactivate current scene
        if (activeScene != null) {
            activeScene.setActive(false);
            fireSceneDeactivated(activeScene);
        }
        
        // Activate new scene
        activeScene = sceneImpl;
        activeScene.setActive(true);
        fireSceneActivated(scene);
        
        logger.info("Scene activated: {}", scene.getId());
    }
    
    @Override
    public void deactivateCurrentScene() {
        if (activeScene != null) {
            activeScene.setActive(false);
            fireSceneDeactivated(activeScene);
            activeScene = null;
        }
    }
    
    @Override
    public Entity createEntity(Entity parent, String name) {
        EntityImpl parentEntity = parent != null ? (EntityImpl) parent : null;
        long entityId = nextEntityId.getAndIncrement();
        
        EntityImpl entity = new EntityImpl(entityId, name, this);
        
        if (parentEntity != null) {
            entity.setParent(parentEntity);
            parentEntity.addChild(entity);
        }
        
        entities.put(entityId, entity);
        
        fireEntityCreated(entity);
        
        return entity;
    }
    
    @Override
    public Entity createEntityWithComponents(Entity parent, String name, Component... components) {
        Entity entity = createEntity(parent, name);
        
        for (Component component : components) {
            entity.addComponent(component);
        }
        
        return entity;
    }
    
    @Override
    public Entity duplicateEntity(Entity entity, String newName) {
        EntityImpl sourceEntity = (EntityImpl) entity;
        
        // Create new entity with same parent
        Entity newEntity = createEntity(entity.getParent(), 
            newName != null ? newName : entity.getName() + "_copy");
        
        // Copy components
        for (Component component : entity.getAllComponents()) {
            newEntity.addComponent(component.clone());
        }
        
        // Copy transform
        if (entity.getParent() != null) {
            // Preserve local transform
        }
        
        // Duplicate children recursively
        for (Entity child : sourceEntity.getChildren()) {
            duplicateEntity(child, null);
        }
        
        return newEntity;
    }
    
    @Override
    public void destroyEntity(Entity entity) {
        EntityImpl entityImpl = (EntityImpl) entity;
        destroyEntityInternal(entityImpl);
    }
    
    /**
     * Internal entity destruction.
     * 
     * @param entity The entity to destroy
     */
    private void destroyEntityInternal(EntityImpl entity) {
        // Destroy children first
        new ArrayList<>(entity.getChildren()).forEach(this::destroyEntityInternal);
        
        // Remove from parent
        if (entity.getParent() != null) {
            entity.getParent().removeChild(entity);
        }
        
        // Remove from entity map
        entities.remove(entity.getId());
        
        // Fire event
        fireEntityDestroyed(entity);
        
        logger.debug("Entity destroyed: {} ({})", entity.getName(), entity.getId());
    }
    
    @Override
    public Optional<Entity> findEntityById(long entityId) {
        return Optional.ofNullable(entities.get(entityId));
    }
    
    @Override
    public Optional<Entity> findEntityByName(String name) {
        return entities.values().stream()
            .filter(e -> e.getName().equals(name))
            .findFirst();
    }
    
    @Override
    public List<Entity> findEntitiesByTag(String tag) {
        List<Entity> result = new ArrayList<>();
        
        for (EntityImpl entity : entities.values()) {
            if (entity.hasTag(tag)) {
                result.add(entity);
            }
        }
        
        return result;
    }
    
    @Override
    public <T extends Component> List<Entity> findEntitiesWithComponent(Class<T> componentClass) {
        List<Entity> result = new ArrayList<>();
        
        for (EntityImpl entity : entities.values()) {
            if (entity.hasComponent(componentClass)) {
                result.add(entity);
            }
        }
        
        return result;
    }
    
    @Override
    public void addSceneListener(ISceneListener listener) {
        if (listener != null) {
            listeners.add(listener);
        }
    }
    
    @Override
    public void removeSceneListener(ISceneListener listener) {
        listeners.remove(listener);
    }
    
    // === Private Helper Methods ===
    
    /**
     * Parses a scene file and returns scene data.
     * 
     * @param path Path to the scene file
     * @return Parsed scene data
     */
    private SceneData parseSceneFile(String path) {
        // Placeholder for scene file parsing
        // This would read JSON, XML, or binary format
        return new SceneData();
    }
    
    /**
     * Serializes a scene to data format.
     * 
     * @param scene The scene to serialize
     * @return Serialized scene data
     */
    private SceneData serializeScene(SceneImpl scene) {
        SceneData data = new SceneData();
        data.setId(scene.getId());
        data.setName(scene.getName());
        
        // Serialize entities
        for (EntityImpl entity : scene.getAllEntities()) {
            data.addEntity(serializeEntity(entity));
        }
        
        return data;
    }
    
    /**
     * Serializes an entity to data format.
     * 
     * @param entity The entity to serialize
     * @return Serialized entity data
     */
    private EntityData serializeEntity(EntityImpl entity) {
        EntityData data = new EntityData();
        data.setId(entity.getId());
        data.setName(entity.getName());
        
        // Serialize components
        for (Component component : entity.getAllComponents()) {
            data.addComponent(component.serialize());
        }
        
        return data;
    }
    
    /**
     * Loads an entity from data.
     * 
     * @param data The entity data
     * @param parent The parent entity
     * @return Loaded entity
     */
    private EntityImpl loadEntity(EntityData data, EntityImpl parent) {
        EntityImpl entity = new EntityImpl(data.getId(), data.getName(), this);
        
        if (parent != null) {
            entity.setParent(parent);
            parent.addChild(entity);
        }
        
        // Load components
        for (Map<String, Object> componentData : data.getComponents()) {
            String typeId = (String) componentData.get("typeId");
            // Create and deserialize component
            // This would use the component factory
        }
        
        entities.put(entity.getId(), entity);
        
        return entity;
    }
    
    /**
     * Writes a scene file.
     * 
     * @param path Path to write
     * @param data Scene data to write
     */
    private void writeSceneFile(String path, SceneData data) {
        // Placeholder for scene file writing
        // This would write JSON, XML, or binary format
    }
    
    // === Event Firing Methods ===
    
    private void fireSceneLoading(String scenePath, float progress, String message) {
        for (ISceneListener listener : listeners) {
            try {
                listener.onSceneLoading(scenePath);
                listener.onSceneLoadingProgress(scenePath, progress, message);
            } catch (Exception e) {
                logger.warn("Error in scene listener", e);
            }
        }
    }
    
    private void fireSceneLoaded(SceneImpl scene) {
        for (ISceneListener listener : listeners) {
            try {
                listener.onSceneLoaded(scene);
            } catch (Exception e) {
                logger.warn("Error in scene listener", e);
            }
        }
    }
    
    private void fireSceneLoadFailed(String scenePath, Throwable error) {
        for (ISceneListener listener : listeners) {
            try {
                listener.onSceneLoadFailed(scenePath, error);
            } catch (Exception e) {
                logger.warn("Error in scene listener", e);
            }
        }
    }
    
    private void fireSceneCreated(SceneImpl scene) {
        for (ISceneListener listener : listeners) {
            try {
                listener.onSceneCreated(scene);
            } catch (Exception e) {
                logger.warn("Error in scene listener", e);
            }
        }
    }
    
    private void fireSceneUnloading(Scene scene) {
        for (ISceneListener listener : listeners) {
            try {
                listener.onSceneUnloading(scene);
            } catch (Exception e) {
                logger.warn("Error in scene listener", e);
            }
        }
    }
    
    private void fireSceneUnloaded(String sceneId) {
        for (ISceneListener listener : listeners) {
            try {
                listener.onSceneUnloaded(sceneId);
            } catch (Exception e) {
                logger.warn("Error in scene listener", e);
            }
        }
    }
    
    private void fireSceneActivated(Scene scene) {
        for (ISceneListener listener : listeners) {
            try {
                listener.onSceneActivated(scene);
            } catch (Exception e) {
                logger.warn("Error in scene listener", e);
            }
        }
    }
    
    private void fireSceneDeactivated(SceneImpl scene) {
        for (ISceneListener listener : listeners) {
            try {
                listener.onSceneDeactivated(scene);
            } catch (Exception e) {
                logger.warn("Error in scene listener", e);
            }
        }
    }
    
    private void fireEntityCreated(EntityImpl entity) {
        for (ISceneListener listener : listeners) {
            try {
                listener.onEntityCreated(entity);
            } catch (Exception e) {
                logger.warn("Error in scene listener", e);
            }
        }
    }
    
    private void fireEntityDestroyed(EntityImpl entity) {
        for (ISceneListener listener : listeners) {
            try {
                listener.onEntityDestroyed(entity.getId(), 
                    entity.getScene() != null ? entity.getScene().getId() : null);
            } catch (Exception e) {
                logger.warn("Error in scene listener", e);
            }
        }
    }
    
    // === Inner Classes ===
    
    /**
     * Internal scene implementation.
     */
    private static final class SceneImpl implements ISceneManager.Scene {
        private final String id;
        private volatile String name;
        private volatile String sourcePath;
        private final List<EntityImpl> topLevelEntities;
        private final Map<Long, EntityImpl> allEntities;
        private volatile boolean active;
        private volatile boolean dirty;
        
        public SceneImpl(String id, String name, String sourcePath) {
            this.id = id;
            this.name = name;
            this.sourcePath = sourcePath;
            this.topLevelEntities = new CopyOnWriteArrayList<>();
            this.allEntities = new ConcurrentHashMap<>();
            this.active = false;
            this.dirty = false;
        }
        
        @Override
        public String getId() { return id; }
        
        @Override
        public String getName() { return name; }
        
        @Override
        public void setName(String name) { 
            this.name = name; 
            this.dirty = true;
        }
        
        @Override
        public String getSourcePath() { return sourcePath; }
        
        @Override
        public Entity getRootEntity() { return null; }
        
        @Override
        public List<Entity> getTopLevelEntities() {
            return new ArrayList<>(topLevelEntities);
        }
        
        @Override
        public int getEntityCount() { return allEntities.size(); }
        
        @Override
        public boolean isActive() { return active; }
        
        public void setActive(boolean active) { this.active = active; }
        
        @Override
        public boolean isDirty() { return dirty; }
        
        @Override
        public void setDirty() { this.dirty = true; }
        
        @Override
        public void save() {
            // Handled by SceneManagerImpl
        }
        
        @Override
        public void saveAs(String path) {
            // Handled by SceneManagerImpl
        }
        
        @Override
        public void close() {
            topLevelEntities.clear();
            allEntities.clear();
        }
        
        public void addEntity(EntityImpl entity) {
            if (entity.getParent() == null) {
                topLevelEntities.add(entity);
            }
            allEntities.put(entity.getId(), entity);
            dirty = true;
        }
        
        public List<EntityImpl> getAllEntities() {
            return new ArrayList<>(allEntities.values());
        }
    }
    
    /**
     * Internal entity implementation.
     */
    private static final class EntityImpl implements ISceneManager.Entity {
        private final long id;
        private volatile String name;
        private final ISceneManager scene;
        private volatile EntityImpl parent;
        private final List<EntityImpl> children;
        private final Map<Class<? extends Component>, Component> components;
        private final Set<String> tags;
        private volatile boolean enabled;
        
        public EntityImpl(long id, String name, ISceneManager scene) {
            this.id = id;
            this.name = name;
            this.scene = scene;
            this.parent = null;
            this.children = new CopyOnWriteArrayList<>();
            this.components = new ConcurrentHashMap<>();
            this.tags = ConcurrentHashMap.newKeySet();
            this.enabled = true;
        }
        
        @Override
        public long getId() { return id; }
        
        @Override
        public String getName() { return name; }
        
        @Override
        public void setName(String name) { this.name = name; }
        
        @Override
        public Scene getScene() { return null; }
        
        @Override
        public Entity getParent() { return parent; }
        
        public void setParent(EntityImpl parent) { this.parent = parent; }
        
        @Override
        public List<Entity> getChildren() {
            return new ArrayList<>(children);
        }
        
        public void addChild(EntityImpl child) { children.add(child); }
        
        public void removeChild(EntityImpl child) { children.remove(child); }
        
        @Override
        public int getDepth() {
            int depth = 0;
            EntityImpl current = parent;
            while (current != null) {
                depth++;
                current = (EntityImpl) current.getParent();
            }
            return depth;
        }
        
        @Override
        public boolean isDescendantOf(Entity ancestor) {
            EntityImpl current = parent;
            while (current != null) {
                if (current == ancestor) return true;
                current = (EntityImpl) current.getParent();
            }
            return false;
        }
        
        @Override
        public void addTag(String tag) { tags.add(tag); }
        
        @Override
        public void removeTag(String tag) { tags.remove(tag); }
        
        @Override
        public boolean hasTag(String tag) { return tags.contains(tag); }
        
        @Override
        public Set<String> getTags() { return new HashSet<>(tags); }
        
        @Override
        public boolean hasComponent(Class<? extends Component> componentClass) {
            return components.containsKey(componentClass);
        }
        
        @Override
        public <T extends Component> Optional<T> getComponent(Class<T> componentClass) {
            return Optional.ofNullable(componentClass.cast(components.get(componentClass)));
        }
        
        @Override
        public List<Component> getAllComponents() {
            return new ArrayList<>(components.values());
        }
        
        @Override
        public void addComponent(Component component) {
            components.put(component.getClass(), component);
        }
        
        @Override
        public <T extends Component> T removeComponent(Class<T> componentClass) {
            return componentClass.cast(components.remove(componentClass));
        }
        
        @Override
        public void enable() { 
            enabled = true;
            children.forEach(EntityImpl::enable);
        }
        
        @Override
        public void disable() { 
            enabled = false;
            children.forEach(EntityImpl::disable);
        }
        
        @Override
        public boolean isEnabled() { return enabled; }
        
        @Override
        public boolean isEffectivelyEnabled() {
            if (!enabled) return false;
            if (parent != null) return parent.isEffectivelyEnabled();
            return true;
        }
        
        @Override
        public Entity duplicate(String newName) {
            return null; // Handled by SceneManagerImpl
        }
        
        @Override
        public void destroy() {
            // Handled by SceneManagerImpl
        }
        
        @Override
        public Matrix4 getWorldTransform() { return null; }
        
        @Override
        public Matrix4 getLocalTransform() { return null; }
        
        @Override
        public void setPosition(float x, float y, float z) {}
        
        @Override
        public void setRotation(float pitch, float yaw, float roll) {}
        
        @Override
        public void setScale(float x, float y, float z) {}
        
        @Override
        public void translate(float dx, float dy, float dz) {}
        
        @Override
        public void rotate(float pitch, float yaw, float roll) {}
    }
    
    /**
     * Scene data for serialization.
     */
    private static final class SceneData {
        private String id;
        private String name;
        private final List<EntityData> entities = new ArrayList<>();
        
        public String getId() { return id; }
        public void setId(String id) { this.id = id; }
        
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        
        public List<EntityData> getEntities() { return entities; }
        public void addEntity(EntityData entity) { entities.add(entity); }
    }
    
    /**
     * Entity data for serialization.
     */
    private static final class EntityData {
        private long id;
        private String name;
        private final List<Map<String, Object>> components = new ArrayList<>();
        
        public long getId() { return id; }
        public void setId(long id) { this.id = id; }
        
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        
        public List<Map<String, Object>> getComponents() { return components; }
        public void addComponent(Map<String, Object> component) { components.add(component); }
    }
    
    /**
     * Exception for scene loading errors.
     */
    private static class SceneLoadException extends RuntimeException {
        public SceneLoadException(String message) {
            super(message);
        }
        
        public SceneLoadException(String message, String scenePath, Throwable cause) {
            super(message, cause);
        }
    }
    
    /**
     * Exception for scene saving errors.
     */
    private static class SceneSaveException extends RuntimeException {
        public SceneSaveException(String message, String savePath, Throwable cause) {
            super(message, cause);
        }
    }
    
    /**
     * Logger factory for this class.
     */
    private static Logger LoggerFactory.getLogger(Class<?> clazz) {
        return org.slf4j.LoggerFactory.getLogger(clazz);
    }
}
