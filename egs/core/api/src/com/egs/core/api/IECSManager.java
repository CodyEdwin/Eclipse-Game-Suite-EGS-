/*
 * Eclipse Game Suite (EGS) - ECS Manager Interface
 * 
 * Defines the contract for Entity Component System operations in EGS.
 * This interface provides access to the data-oriented architecture for
 * high-performance game entity management.
 */
package com.egs.core.api;

/**
 * Service interface for managing the Entity Component System.
 * 
 * <p>The IECSManager provides the core data-oriented architecture for game
 * entities in the Eclipse Game Suite. It implements the Ashley ECS pattern for
 * entity management with immutable components, entity sets, and delta tracking.</p>
 * 
 * <p>ECS Architecture Principles:</p>
 * <ul>
 *   <li>Entities are pure identifiers with no data</li>
 *   <li>Components are immutable data containers</li>
 *   <li>Systems process entity sets based on component requirements</li>
 *   <li>Data layout is optimized for cache efficiency</li>
 * </ul>
 * 
 * <p>Key Features:</p>
 * <ul>
 *   <li>Entity creation and destruction with ID management</li>
 *   <li>Component attachment with automatic entity set updates</li>
 *   <li>Entity queries based on component requirements</li>
 *   <li>Delta tracking for network synchronization</li>
 *   <li>Full persistence and serialization support</li>
 * </ul>
 * 
 * <p>Service Properties:</p>
 * <ul>
 *   <li>OSGi Service Property: com.egs.service.type=ecs-manager</li>
 *   <li>Cardinality: singleton-per-scene</li>
 *   <li>Activation: Automatic per scene load</li>
 * </ul>
 * 
 * @author Eclipse Game Suite Development Team
 * @version 3.0.0
 * @since 1.0.0
 */
public interface IECSManager {
    
    /**
     * Creates a new entity and returns its ID.
     * 
     * @return The new entity ID
     */
    long createEntity();
    
    /**
     * Creates a new entity with the specified components.
     * 
     * @param components Initial components to attach
     * @return The new entity ID
     */
    long createEntityWith(ECSComponent... components);
    
    /**
     * Destroys an entity and removes all its components.
     * 
     * @param entityId The entity to destroy
     */
    void destroyEntity(long entityId);
    
    /**
     * Checks if an entity exists.
     * 
     * @param entityId The entity ID to check
     * @return true if the entity exists
     */
    boolean entityExists(long entityId);
    
    /**
     * Gets the number of active entities.
     * 
     * @return Entity count
     */
    int getEntityCount();
    
    /**
     * Sets a component on an entity, replacing any existing component of the same type.
     * 
     * <p>Components are stored immutably - calling this method creates a new
     * component instance. The entity set is automatically updated.</p>
     * 
     * @param entityId The entity ID
     * @param component The component to set
     * @throws IllegalArgumentException if entity doesn't exist
     */
    void setComponent(long entityId, ECSComponent component);
    
    /**
     * Removes a component from an entity.
     * 
     * @param entityId The entity ID
     * @param componentClass The component class to remove
     * @return The removed component, or null if not found
     */
    ECSComponent removeComponent(long entityId, Class<? extends ECSComponent> componentClass);
    
    /**
     * Gets a component from an entity.
     * 
     * @param entityId The entity ID
     * @param componentClass The component class to get
     * @param <T> Component type
     * @return Optional containing the component
     */
    <T extends ECSComponent> Optional<T> getComponent(long entityId, Class<T> componentClass);
    
    /**
     * Checks if an entity has a specific component.
     * 
     * @param entityId The entity ID
     * @param componentClass The component class
     * @return true if the entity has the component
     */
    boolean hasComponent(long entityId, Class<? extends ECSComponent> componentClass);
    
    /**
     * Gets all components for an entity.
     * 
     * @param entityId The entity ID
     * @return List of all components
     */
    java.util.List<ECSComponent> getComponents(long entityId);
    
    /**
     * Creates a query for entities matching the specified component requirements.
     * 
     * @param required Components that must be present
     * @param excluded Components that must not be present
     * @return EntitySet for iteration
     */
    EntitySet query(Class<? extends ECSComponent>[] required,
                    Class<? extends ECSComponent>[] excluded);
    
    /**
     * Creates a query for entities with any of the specified components.
     * 
     * @param any Components that may be present
     * @return EntitySet for iteration
     */
    EntitySet queryAny(Class<? extends ECSComponent>[] any);
    
    /**
     * Creates a query for all entities with all of the specified components.
     * 
     * @param all Components that must all be present
     * @return EntitySet for iteration
     */
    EntitySet queryAll(Class<? extends ECSComponent>[] all);
    
    /**
     * Registers a system to process entities each frame.
     * 
     * @param system The system to register
     */
    void registerSystem(ECSSystem system);
    
    /**
     * Unregisters a system.
     * 
     * @param system The system to unregister
     */
    void unregisterSystem(ECSSystem system);
    
    /**
     * Gets all registered systems.
     * 
     * @return List of all systems
     */
    java.util.List<ECSSystem> getSystems();
    
    /**
     * Executes all registered systems for the current frame.
     * 
     * @param deltaTime Time since last frame in seconds
     */
    void update(float deltaTime);
    
    /**
     * Enables or disables a system.
     * 
     * @param system The system to modify
     * @param enabled true to enable, false to disable
     */
    void setSystemEnabled(ECSSystem system, boolean enabled);
    
    /**
     * Checks if a system is enabled.
     * 
     * @param system The system to check
     * @return true if enabled
     */
    boolean isSystemEnabled(ECSSystem system);
    
    /**
     * Sets the execution order priority for a system.
     * 
     * @param system The system to modify
     * @param priority Execution priority (higher = runs first)
     */
    void setSystemPriority(ECSSystem system, int priority);
    
    /**
     * Gets the execution priority for a system.
     * 
     * @param system The system to check
     * @return Priority value
     */
    int getSystemPriority(ECSSystem system);
    
    /**
     * Creates a delta snapshot for network synchronization.
     * 
     * @return Delta snapshot since last call
     */
    DeltaSnapshot createDeltaSnapshot();
    
    /**
     * Applies a delta snapshot for network synchronization.
     * 
     * @param snapshot The delta snapshot to apply
     */
    void applyDeltaSnapshot(DeltaSnapshot snapshot);
    
    /**
     * Serializes the entire ECS state.
     * 
     * @return Serialized state
     */
    java.util.Map<String, Object> serialize();
    
    * Deserializes the ECS state.
     * 
     * @param data The serialized state
     */
    void deserialize(java.util.Map<String, Object> data);
    
    /**
     * Clears all entities and components.
     */
    void clear();
    
    /**
     * Registers a listener for ECS events.
     * 
     * @param listener The listener to register
     */
    void addECSListener(IECSListener listener);
    
    /**
     * Removes a previously registered ECS listener.
     * 
     * @param listener The listener to remove
     */
    void removeECSListener(IECSListener listener);
    
    /**
     * Base interface for all ECS components.
     * Components are immutable data containers.
     */
    interface ECSComponent {
        
        /**
         * Returns the type identifier for this component.
         * 
         * @return Component type name
         */
        String getTypeName();
        
        /**
         * Returns whether this component is considered active.
         * 
         * @return true if active
         */
        default boolean isActive() { return true; }
        
        /**
         * Creates a copy with updated values.
         * 
         * @param updates Field updates to apply
         * @return New component instance
         */
        ECSComponent with(java.util.Map<String, Object> updates);
    }
    
    /**
     * Interface for systems that process entities.
     */
    interface ECSSystem {
        
        /**
         * Returns the name of this system.
         * 
         * @return System name
         */
        String getName();
        
        /**
         * Returns the component requirements for this system.
         * 
         * @return Required component classes
         */
        Class<? extends ECSComponent>[] getRequiredComponents();
        
        /**
         * Returns components that this system excludes.
         * 
         * @return Excluded component classes
         */
        default Class<? extends ECSComponent>[] getExcludedComponents() {
            return null;
        }
        
        /**
         * Called once when the system is registered.
         */
        default void initialize() {}
        
        /**
         * Called once when the system is unregistered.
         */
        default void dispose() {}
        
        /**
         * Called each frame to process matching entities.
         * 
         * @param entitySet Set of matching entities
         * @param deltaTime Time since last frame in seconds
         */
        void update(EntitySet entitySet, float deltaTime);
        
        /**
         * Called when an entity matching this system is created.
         * 
         * @param entityId The new entity ID
         */
        default void onEntityCreated(long entityId) {}
        
        /**
         * Called when a matching entity is destroyed.
         * 
         * @param entityId The destroyed entity ID
         */
        default void onEntityDestroyed(long entityId) {}
    }
    
    /**
     * Represents a set of entities matching query criteria.
     */
    interface EntitySet extends java.lang.Iterable<Long> {
        
        /**
         * Returns the number of entities in this set.
         * 
         * @return Entity count
         */
        int size();
        
        /**
         * Checks if the set is empty.
         * 
         * @return true if empty
         */
        boolean isEmpty();
        
        /**
         * Gets the iterator for entity IDs.
         * 
         * @return Entity ID iterator
         */
        @Override
        java.util.Iterator<Long> iterator();
        
        /**
         * Applies an action to all entities in the set.
         * 
         * @param action Action to apply
         */
        void forEach(java.util.function.Consumer<Long> action);
        
        /**
         * Creates a stream of entity IDs.
         * 
         * @return Entity ID stream
         */
        java.util.stream.LongStream stream();
        
        /**
         * Returns the number of entities that were added since last iteration.
         * 
         * @return Added count
         */
        int getAddedCount();
        
        /**
         * Returns the number of entities that were removed since last iteration.
         * 
         * @return Removed count
         */
        int getRemovedCount();
        
        /**
         * Returns the list of added entity IDs since last iteration.
         * 
         * @return List of added IDs
         */
        java.util.List<Long> getAddedEntities();
        
        /**
         * Returns the list of removed entity IDs since last iteration.
         * 
         * @return List of removed IDs
         */
        java.util.List<Long> getRemovedEntities();
    }
    
    /**
     * Delta snapshot for network synchronization.
     */
    interface DeltaSnapshot {
        
        /**
         * Returns the sequence number of this snapshot.
         * 
         * @return Sequence number
         */
        long getSequenceNumber();
        
        /**
         * Returns the timestamp of this snapshot.
         * 
         * @return Timestamp in milliseconds
         */
        long getTimestamp();
        
        /**
         * Returns the entity creations in this snapshot.
         * 
         * @return List of new entity IDs
         */
        java.util.List<Long> getCreatedEntities();
        
        /**
         * Returns the entity destructions in this snapshot.
         * 
         * @return List of destroyed entity IDs
         */
        java.util.List<Long> getDestroyedEntities();
        
        /**
         * Returns component changes for entities.
         * 
         * @return Map of entity ID to component changes
         */
        java.util.Map<Long, java.util.List<ECSComponent>> getComponentChanges();
        
        /**
         * Checks if this snapshot contains changes for an entity.
         * 
         * @param entityId The entity ID
         * @return true if changes exist
         */
        boolean hasChangesFor(long entityId);
    }
    
    /**
     * Interface for receiving ECS events.
     */
    interface IECSListener {
        
        /**
         * Called when an entity is created.
         * 
         * @param entityId The new entity ID
         */
        default void entityCreated(long entityId) {}
        
        /**
         * Called when an entity is destroyed.
         * 
         * @param entityId The destroyed entity ID
         */
        default void entityDestroyed(long entityId) {}
        
        /**
         * Called when a component is set on an entity.
         * 
         * @param entityId The entity ID
         * @param component The component that was set
         */
        default void componentSet(long entityId, ECSComponent component) {}
        
        /**
         * Called when a component is removed from an entity.
         * 
         * @param entityId The entity ID
         * @param componentClass The component class that was removed
         */
        default void componentRemoved(long entityId, Class<? extends ECSComponent> componentClass) {}
        
        /**
         * Called when the ECS is cleared.
         */
        default void cleared() {}
    }
}
