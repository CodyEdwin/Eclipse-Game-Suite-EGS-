/*
 * Eclipse Game Suite (EGS) - ECS Manager Implementation
 * 
 * Implementation of the Entity Component System manager.
 * This class provides the core data-oriented architecture for game entities.
 */
package com.egs.core.impl;

import com.egs.core.api.*;
import com.egs.core.api.events.IECSListener;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

/**
 * Implementation of the IECSManager interface.
 * 
 * <p>This class implements the Ashley ECS pattern for entity management with
 * immutable components, entity sets, and delta tracking. It provides
 * high-performance data-oriented architecture suitable for game logic.</p>
 * 
 * <p>Architecture:</p>
 * <ul>
 *   <li>Entities are pure identifiers with no data</li>
 *   <li>Components are immutable data containers</li>
 *   <li>Systems process entity sets based on component requirements</li>
 *   <li>Data layout is optimized for cache efficiency</li>
 * </ul>
 * 
 * @author Eclipse Game Suite Development Team
 * @version 3.0.0
 * @since 1.0.0
 */
public final class ECSManagerImpl implements IECSManager {
    
    /** Logger instance for this class */
    private static final Logger logger = LoggerFactory.getLogger(ECSManagerImpl.class);
    
    /** Next entity ID counter */
    private final AtomicLong nextEntityId;
    
    /** Active entity IDs */
    private final Set<Long> activeEntities;
    
    /** Entity data storage */
    private final Map<Long, EntityData> entityData;
    
    /** Registered systems */
    private final List<ECSSystemWrapper> systems;
    
    /** Component type registry */
    private final Map<String, ComponentTypeInfo> componentTypes;
    
    /** Entity set caches */
    private final Map<EntitySetKey, EntitySetImpl> entitySetCache;
    
    /** Delta tracking */
    private final AtomicLong sequenceNumber;
    private final List<DeltaRecord> pendingDeltas;
    
    /** Event listeners */
    private final List<IECSListener> listeners;
    
    /** Snapshot listeners */
    private final List<IDeltaSnapshotListener> snapshotListeners;
    
    /**
     * Creates a new ECS manager.
     */
    public ECSManagerImpl() {
        this.nextEntityId = new AtomicLong(1);
        this.activeEntities = ConcurrentHashMap.newKeySet();
        this.entityData = new ConcurrentHashMap<>();
        this.systems = new CopyOnWriteArrayList<>();
        this.componentTypes = new ConcurrentHashMap<>();
        this.entitySetCache = new ConcurrentHashMap<>();
        this.sequenceNumber = new AtomicLong();
        this.pendingDeltas = new CopyOnWriteArrayList<>();
        this.listeners = new CopyOnWriteArrayList<>();
        this.snapshotListeners = new CopyOnWriteArrayList<>();
        
        logger.info("ECSManagerImpl created");
    }
    
    @Override
    public long createEntity() {
        long entityId = nextEntityId.getAndIncrement();
        
        entityData.put(entityId, new EntityData());
        activeEntities.add(entityId);
        
        fireEntityCreated(entityId);
        
        logger.debug("Created entity: {}", entityId);
        return entityId;
    }
    
    @Override
    public long createEntityWith(ECSComponent... components) {
        long entityId = createEntity();
        
        for (ECSComponent component : components) {
            setComponent(entityId, component);
        }
        
        return entityId;
    }
    
    @Override
    public void destroyEntity(long entityId) {
        if (!activeEntities.remove(entityId)) {
            return;
        }
        
        EntityData data = entityData.remove(entityId);
        if (data != null) {
            data.clear();
        }
        
        // Invalidate entity set caches
        invalidateCaches();
        
        fireEntityDestroyed(entityId);
        
        logger.debug("Destroyed entity: {}", entityId);
    }
    
    @Override
    public boolean entityExists(long entityId) {
        return activeEntities.contains(entityId);
    }
    
    @Override
    public int getEntityCount() {
        return activeEntities.size();
    }
    
    @Override
    public void setComponent(long entityId, ECSComponent component) {
        if (!activeEntities.contains(entityId)) {
            throw new IllegalArgumentException("Entity does not exist: " + entityId);
        }
        
        EntityData data = entityData.get(entityId);
        String typeName = component.getTypeName();
        
        // Check if component already exists
        boolean isUpdate = data.components.containsKey(typeName);
        ECSComponent oldComponent = data.components.get(typeName);
        
        // Set the component
        data.components.put(typeName, component);
        
        // Record delta
        recordDelta(entityId, component, isUpdate ? DeltaType.UPDATE : DeltaType.ADD);
        
        // Invalidate caches
        invalidateCaches();
        
        // Fire events
        fireComponentSet(entityId, component);
        
        if (isUpdate) {
            fireComponentChanged(entityId, typeName, oldComponent, component);
        }
    }
    
    @Override
    public ECSComponent removeComponent(long entityId, Class<? extends ECSComponent> componentClass) {
        String typeName = getTypeName(componentClass);
        return removeComponentByName(entityId, typeName);
    }
    
    /**
     * Removes a component by type name.
     * 
     * @param entityId Entity ID
     * @param typeName Component type name
     * @return Removed component or null
     */
    private ECSComponent removeComponentByName(long entityId, String typeName) {
        EntityData data = entityData.get(entityId);
        if (data == null) {
            return null;
        }
        
        ECSComponent removed = data.components.remove(typeName);
        if (removed != null) {
            recordDelta(entityId, removed, DeltaType.REMOVE);
            invalidateCaches();
            fireComponentRemoved(entityId, typeName);
        }
        
        return removed;
    }
    
    @Override
    public <T extends ECSComponent> Optional<T> getComponent(long entityId, Class<T> componentClass) {
        String typeName = getTypeName(componentClass);
        EntityData data = entityData.get(entityId);
        
        if (data == null) {
            return Optional.empty();
        }
        
        return Optional.ofNullable(componentClass.cast(data.components.get(typeName)));
    }
    
    @Override
    public boolean hasComponent(long entityId, Class<? extends ECSComponent> componentClass) {
        String typeName = getTypeName(componentClass);
        EntityData data = entityData.get(entityId);
        
        if (data == null) {
            return false;
        }
        
        return data.components.containsKey(typeName);
    }
    
    @Override
    public List<ECSComponent> getComponents(long entityId) {
        EntityData data = entityData.get(entityId);
        
        if (data == null) {
            return Collections.emptyList();
        }
        
        return new ArrayList<>(data.components.values());
    }
    
    @Override
    public EntitySet query(Class<? extends ECSComponent>[] required,
                           Class<? extends ECSComponent>[] excluded) {
        String[] requiredNames = getTypeNames(required);
        String[] excludedNames = excluded != null ? getTypeNames(excluded) : new String[0];
        
        EntitySetKey key = new EntitySetKey(requiredNames, excludedNames);
        
        return entitySetCache.computeIfAbsent(key, k -> {
            EntitySetImpl set = new EntitySetImpl(requiredNames, excludedNames);
            set.update(this);
            return set;
        });
    }
    
    @Override
    public EntitySet queryAny(Class<? extends ECSComponent>[] any) {
        String[] anyNames = getTypeNames(any);
        EntitySetKey key = new EntitySetKey(anyNames, true);
        
        return entitySetCache.computeIfAbsent(key, k -> {
            EntitySetImpl set = new EntitySetImpl(anyNames, true);
            set.update(this);
            return set;
        });
    }
    
    @Override
    public EntitySet queryAll(Class<? extends ECSComponent>[] all) {
        return query(all, null);
    }
    
    @Override
    public void registerSystem(ECSSystem system) {
        if (!containsSystem(system)) {
            systems.add(new ECSSystemWrapper(system));
            systems.sort(Comparator.comparingInt(s -> -s.priority));
            logger.debug("Registered system: {}", system.getName());
        }
    }
    
    @Override
    public void unregisterSystem(ECSSystem system) {
        systems.removeIf(wrapper -> wrapper.system == system);
        logger.debug("Unregistered system: {}", system.getName());
    }
    
    @Override
    public List<ECSSystem> getSystems() {
        List<ECSSystem> result = new ArrayList<>();
        for (ECSSystemWrapper wrapper : systems) {
            if (wrapper.enabled) {
                result.add(wrapper.system);
            }
        }
        return result;
    }
    
    @Override
    public void update(float deltaTime) {
        for (ECSSystemWrapper wrapper : systems) {
            if (!wrapper.enabled) continue;
            
            try {
                long startTime = System.nanoTime();
                
                // Get the entity set for this system
                EntitySet entitySet = query(
                    wrapper.system.getRequiredComponents(),
                    wrapper.system.getExcludedComponents()
                );
                
                // Update the entity set
                entitySet.update(this);
                
                // Execute the system
                wrapper.system.update(entitySet, deltaTime);
                
                long duration = System.nanoTime() - startTime;
                wrapper.lastExecutionTime = duration;
                
            } catch (Exception e) {
                logger.error("Error in system: {}", wrapper.system.getName(), e);
            }
        }
    }
    
    @Override
    public void setSystemEnabled(ECSSystem system, boolean enabled) {
        for (ECSSystemWrapper wrapper : systems) {
            if (wrapper.system == system) {
                wrapper.enabled = enabled;
                break;
            }
        }
    }
    
    @Override
    public boolean isSystemEnabled(ECSSystem system) {
        for (ECSSystemWrapper wrapper : systems) {
            if (wrapper.system == system) {
                return wrapper.enabled;
            }
        }
        return false;
    }
    
    @Override
    public void setSystemPriority(ECSSystem system, int priority) {
        for (ECSSystemWrapper wrapper : systems) {
            if (wrapper.system == system) {
                wrapper.priority = priority;
                systems.sort(Comparator.comparingInt(s -> -s.priority));
                break;
            }
        }
    }
    
    @Override
    public int getSystemPriority(ECSSystem system) {
        for (ECSSystemWrapper wrapper : systems) {
            if (wrapper.system == system) {
                return wrapper.priority;
            }
        }
        return 0;
    }
    
    @Override
    public DeltaSnapshot createDeltaSnapshot() {
        long seq = sequenceNumber.incrementAndGet();
        List<DeltaRecord> deltas = new ArrayList<>(pendingDeltas);
        pendingDeltas.clear();
        
        DeltaSnapshotImpl snapshot = new DeltaSnapshotImpl(seq, deltas);
        
        for (IDeltaSnapshotListener listener : snapshotListeners) {
            try {
                listener.onSnapshotCreated(snapshot);
            } catch (Exception e) {
                logger.warn("Error in snapshot listener", e);
            }
        }
        
        return snapshot;
    }
    
    @Override
    public void applyDeltaSnapshot(DeltaSnapshot snapshot) {
        DeltaSnapshotImpl impl = (DeltaSnapshotImpl) snapshot;
        
        for (DeltaRecord record : impl.records) {
            switch (record.type) {
                case ADD:
                    if (!activeEntities.contains(record.entityId)) {
                        activeEntities.add(record.entityId);
                        entityData.put(record.entityId, new EntityData());
                    }
                    entityData.get(record.entityId).components.put(
                        record.component.getTypeName(), record.component);
                    break;
                    
                case UPDATE:
                    if (activeEntities.contains(record.entityId)) {
                        entityData.get(record.entityId).components.put(
                            record.component.getTypeName(), record.component);
                    }
                    break;
                    
                case REMOVE:
                    if (activeEntities.contains(record.entityId)) {
                        entityData.get(record.entityId).components.remove(
                            record.component.getTypeName());
                    }
                    break;
            }
        }
        
        invalidateCaches();
        
        for (IDeltaSnapshotListener listener : snapshotListeners) {
            try {
                listener.onSnapshotApplied(snapshot);
            } catch (Exception e) {
                logger.warn("Error in snapshot listener", e);
            }
        }
    }
    
    @Override
    public Map<String, Object> serialize() {
        Map<String, Object> data = new LinkedHashMap<>();
        
        List<Map<String, Object>> entities = new ArrayList<>();
        for (long entityId : activeEntities) {
            EntityData ed = entityData.get(entityId);
            if (ed != null) {
                Map<String, Object> entityMap = new LinkedHashMap<>();
                entityMap.put("id", entityId);
                
                List<Map<String, Object>> components = new ArrayList<>();
                for (ECSComponent comp : ed.components.values()) {
                    Map<String, Object> compData = new LinkedHashMap<>();
                    compData.put("type", comp.getTypeName());
                    compData.put("data", comp.serialize());
                    components.add(compData);
                }
                entityMap.put("components", components);
                entities.add(entityMap);
            }
        }
        data.put("entities", entities);
        data.put("nextEntityId", nextEntityId.get());
        
        return data;
    }
    
    @Override
    public void deserialize(Map<String, Object> data) {
        clear();
        
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> entities = (List<Map<String, Object>>) data.get("entities");
        
        for (Map<String, Object> entityMap : entities) {
            long entityId = ((Number) entityMap.get("id")).longValue();
            
            // Ensure entity ID is valid
            while (nextEntityId.get() <= entityId) {
                nextEntityId.incrementAndGet();
            }
            
            activeEntities.add(entityId);
            entityData.put(entityId, new EntityData());
            
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> components = 
                (List<Map<String, Object>>) entityMap.get("components");
            
            for (Map<String, Object> compData : components) {
                String type = (String) compData.get("type");
                @SuppressWarnings("unchecked")
                Map<String, Object> compValues = (Map<String, Object>) compData.get("data");
                
                // Create and deserialize component
                ComponentTypeInfo typeInfo = componentTypes.get(type);
                if (typeInfo != null) {
                    ECSComponent component = typeInfo.factory.create();
                    component.deserialize(compValues);
                    entityData.get(entityId).components.put(type, component);
                }
            }
        }
        
        logger.info("Deserialized {} entities", entities.size());
    }
    
    @Override
    public void clear() {
        activeEntities.clear();
        entityData.clear();
        pendingDeltas.clear();
        invalidateCaches();
        fireCleared();
        
        logger.info("ECS cleared");
    }
    
    @Override
    public void addECSListener(IECSListener listener) {
        if (listener != null) {
            listeners.add(listener);
        }
    }
    
    @Override
    public void removeECSListener(IECSListener listener) {
        listeners.remove(listener);
    }
    
    // === Private Helper Methods ===
    
    /**
     * Gets the type name from a component class.
     */
    private String getTypeName(Class<? extends ECSComponent> componentClass) {
        ComponentTypeInfo typeInfo = componentTypes.get(componentClass.getName());
        if (typeInfo != null) {
            return typeInfo.typeName;
        }
        return componentClass.getName();
    }
    
    /**
     * Gets type names from component classes.
     */
    private String[] getTypeNames(Class<? extends ECSComponent>[] classes) {
        String[] names = new String[classes.length];
        for (int i = 0; i < classes.length; i++) {
            names[i] = getTypeName(classes[i]);
        }
        return names;
    }
    
    /**
     * Checks if a system is already registered.
     */
    private boolean containsSystem(ECSSystem system) {
        for (ECSSystemWrapper wrapper : systems) {
            if (wrapper.system == system) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * Invalidates all entity set caches.
     */
    private void invalidateCaches() {
        entitySetCache.clear();
    }
    
    /**
     * Records a delta for synchronization.
     */
    private void recordDelta(long entityId, ECSComponent component, DeltaType type) {
        pendingDeltas.add(new DeltaRecord(entityId, component, type));
    }
    
    // === Event Firing Methods ===
    
    private void fireEntityCreated(long entityId) {
        for (IECSListener listener : listeners) {
            try {
                listener.entityCreated(entityId);
            } catch (Exception e) {
                logger.warn("Error in ECS listener", e);
            }
        }
    }
    
    private void fireEntityDestroyed(long entityId) {
        for (IECSListener listener : listeners) {
            try {
                listener.entityDestroyed(entityId);
            } catch (Exception e) {
                logger.warn("Error in ECS listener", e);
            }
        }
    }
    
    private void fireComponentSet(long entityId, ECSComponent component) {
        for (IECSListener listener : listeners) {
            try {
                listener.componentSet(entityId, component);
            } catch (Exception e) {
                logger.warn("Error in ECS listener", e);
            }
        }
    }
    
    private void fireComponentRemoved(long entityId, Class<? extends ECSComponent> componentClass) {
        for (IECSListener listener : listeners) {
            try {
                listener.componentRemoved(entityId, componentClass);
            } catch (Exception e) {
                logger.warn("Error in ECS listener", e);
            }
        }
    }
    
    private void fireComponentChanged(long entityId, String typeName, 
                                       ECSComponent oldComp, ECSComponent newComp) {
        for (IECSListener listener : listeners) {
            try {
                // Could fire a more detailed event here
            } catch (Exception e) {
                logger.warn("Error in ECS listener", e);
            }
        }
    }
    
    private void fireCleared() {
        for (IECSListener listener : listeners) {
            try {
                listener.cleared();
            } catch (Exception e) {
                logger.warn("Error in ECS listener", e);
            }
        }
    }
    
    // === Inner Classes ===
    
    /**
     * Internal entity data storage.
     */
    private static final class EntityData {
        final Map<String, ECSComponent> components = new ConcurrentHashMap<>();
        
        void clear() {
            components.clear();
        }
    }
    
    /**
     * Wrapper for registered systems with metadata.
     */
    private static final class ECSSystemWrapper {
        final ECSSystem system;
        int priority;
        boolean enabled;
        long lastExecutionTime;
        
        ECSSystemWrapper(ECSSystem system) {
            this.system = system;
            this.priority = 0;
            this.enabled = true;
            this.lastExecutionTime = 0;
        }
    }
    
    /**
     * Key for entity set cache.
     */
    private static final class EntitySetKey {
        final String[] required;
        final String[] excluded;
        final boolean any;
        final int hash;
        
        EntitySetKey(String[] required, String[] excluded) {
            this.required = required.clone();
            this.excluded = excluded != null ? excluded.clone() : new String[0];
            this.any = false;
            this.hash = calculateHash();
        }
        
        EntitySetKey(String[] any, boolean isAny) {
            this.required = any.clone();
            this.excluded = new String[0];
            this.any = true;
            this.hash = calculateHash();
        }
        
        private int calculateHash() {
            int hash = 1;
            for (String s : required) hash = hash * 31 + s.hashCode();
            hash = hash * 31 + (any ? 1 : 0);
            for (String s : excluded) hash = hash * 31 + s.hashCode();
            return hash;
        }
        
        @Override
        public boolean equals(Object obj) {
            if (!(obj instanceof EntitySetKey)) return false;
            EntitySetKey other = (EntitySetKey) obj;
            return Arrays.equals(required, other.required) &&
                   Arrays.equals(excluded, other.excluded) &&
                   any == other.any;
        }
        
        @Override
        public int hashCode() {
            return hash;
        }
    }
    
    /**
     * Entity set implementation.
     */
    private static final class EntitySetImpl implements EntitySet {
        private final Set<Long> entities;
        private final Set<Long> previousEntities;
        private final String[] required;
        private final String[] excluded;
        private final boolean any;
        
        EntitySetImpl(String[] required, String[] excluded) {
            this.required = required;
            this.excluded = excluded;
            this.any = false;
            this.entities = new CopyOnWriteArraySet<>();
            this.previousEntities = new CopyOnWriteArraySet<>();
        }
        
        EntitySetImpl(String[] any, boolean isAny) {
            this.required = any;
            this.excluded = new String[0];
            this.any = true;
            this.entities = new CopyOnWriteArraySet<>();
            this.previousEntities = new CopyOnWriteArraySet<>();
        }
        
        void update(ECSManagerImpl manager) {
            previousEntities.clear();
            previousEntities.addAll(entities);
            entities.clear();
            
            for (long entityId : manager.activeEntities) {
                EntityData data = manager.entityData.get(entityId);
                if (data == null) continue;
                
                boolean matches = false;
                
                if (any) {
                    // Match if entity has ANY of the required components
                    for (String type : required) {
                        if (data.components.containsKey(type)) {
                            matches = true;
                            break;
                        }
                    }
                } else {
                    // Match if entity has ALL required and NO excluded
                    matches = true;
                    for (String type : required) {
                        if (!data.components.containsKey(type)) {
                            matches = false;
                            break;
                        }
                    }
                    if (matches) {
                        for (String type : excluded) {
                            if (data.components.containsKey(type)) {
                                matches = false;
                                break;
                            }
                        }
                    }
                }
                
                if (matches) {
                    entities.add(entityId);
                }
            }
        }
        
        @Override
        public int size() {
            return entities.size();
        }
        
        @Override
        public boolean isEmpty() {
            return entities.isEmpty();
        }
        
        @Override
        public Iterator<Long> iterator() {
            return entities.iterator();
        }
        
        @Override
        public void forEach(java.util.function.Consumer<Long> action) {
            entities.forEach(action);
        }
        
        @Override
        public java.util.stream.LongStream stream() {
            return entities.stream().mapToLong(Long::longValue);
        }
        
        public int getAddedCount() {
            int count = 0;
            for (long entity : entities) {
                if (!previousEntities.contains(entity)) {
                    count++;
                }
            }
            return count;
        }
        
        public int getRemovedCount() {
            int count = 0;
            for (long entity : previousEntities) {
                if (!entities.contains(entity)) {
                    count++;
                }
            }
            return count;
        }
        
        public List<Long> getAddedEntities() {
            List<Long> added = new ArrayList<>();
            for (long entity : entities) {
                if (!previousEntities.contains(entity)) {
                    added.add(entity);
                }
            }
            return added;
        }
        
        public List<Long> getRemovedEntities() {
            List<Long> removed = new ArrayList<>();
            for (long entity : previousEntities) {
                if (!entities.contains(entity)) {
                    removed.add(entity);
                }
            }
            return removed;
        }
    }
    
    /**
     * Delta record for synchronization.
     */
    private static final class DeltaRecord {
        final long entityId;
        final ECSComponent component;
        final DeltaType type;
        
        DeltaRecord(long entityId, ECSComponent component, DeltaType type) {
            this.entityId = entityId;
            this.component = component;
            this.type = type;
        }
    }
    
    /**
     * Delta types.
     */
    private enum DeltaType {
        ADD, UPDATE, REMOVE
    }
    
    /**
     * Delta snapshot implementation.
     */
    private static final class DeltaSnapshotImpl implements DeltaSnapshot {
        final long sequenceNumber;
        final long timestamp;
        final List<DeltaRecord> records;
        final Set<Long> created;
        final Set<Long> destroyed;
        final Map<Long, List<ECSComponent>> changes;
        
        DeltaSnapshotImpl(long sequenceNumber, List<DeltaRecord> records) {
            this.sequenceNumber = sequenceNumber;
            this.timestamp = System.currentTimeMillis();
            this.records = records;
            this.created = new HashSet<>();
            this.destroyed = new HashSet<>();
            this.changes = new HashMap<>();
            
            // Analyze records
            for (DeltaRecord record : records) {
                switch (record.type) {
                    case ADD:
                        created.add(record.entityId);
                        changes.computeIfAbsent(record.entityId, k -> new ArrayList<>())
                            .add(record.component);
                        break;
                    case UPDATE:
                        changes.computeIfAbsent(record.entityId, k -> new ArrayList<>())
                            .add(record.component);
                        break;
                    case REMOVE:
                        destroyed.add(record.entityId);
                        break;
                }
            }
        }
        
        @Override
        public long getSequenceNumber() {
            return sequenceNumber;
        }
        
        @Override
        public long getTimestamp() {
            return timestamp;
        }
        
        @Override
        public List<Long> getCreatedEntities() {
            return new ArrayList<>(created);
        }
        
        @Override
        public List<Long> getDestroyedEntities() {
            return new ArrayList<>(destroyed);
        }
        
        @Override
        public Map<Long, List<ECSComponent>> getComponentChanges() {
            return new HashMap<>(changes);
        }
        
        @Override
        public boolean hasChangesFor(long entityId) {
            return created.contains(entityId) || 
                   destroyed.contains(entityId) || 
                   changes.containsKey(entityId);
        }
    }
    
    /**
     * Component type information.
     */
    private static final class ComponentTypeInfo {
        final String typeName;
        final ComponentFactory factory;
        
        ComponentTypeInfo(String typeName, ComponentFactory factory) {
            this.typeName = typeName;
            this.factory = factory;
        }
    }
    
    /**
     * Component factory interface.
     */
    private interface ComponentFactory {
        ECSComponent create();
    }
    
    /**
     * Listener for delta snapshot events.
     */
    public interface IDeltaSnapshotListener {
        void onSnapshotCreated(DeltaSnapshot snapshot);
        void onSnapshotApplied(DeltaSnapshot snapshot);
    }
    
    /**
     * Logger factory for this class.
     */
    private static Logger LoggerFactory.getLogger(Class<?> clazz) {
        return org.slf4j.LoggerFactory.getLogger(clazz);
    }
}
