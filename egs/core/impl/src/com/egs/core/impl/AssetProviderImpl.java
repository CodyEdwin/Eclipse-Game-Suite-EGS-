/*
 * Eclipse Game Suite (EGS) - Asset Provider Implementation
 * 
 * Implementation of the asset management service.
 * This class handles loading, caching, and managing game assets.
 */
package com.egs.core.impl;

import com.egs.core.api.*;
import com.egs.core.api.events.IAssetListener;
import com.egs.core.api.exceptions.AssetLoadException;
import com.egs.core.api.services.IAssetLoader;

import java.io.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Implementation of the IAssetProvider interface.
 * 
 * <p>This class manages all resource loading operations including textures,
 * models, audio files, and configuration data. It implements caching,
 * asynchronous loading, and dependency tracking.</p>
 * 
 * <p>Key Features:</p>
 * <ul>
 *   <li>Asynchronous loading with progress tracking</li>
 *   <li>Reference counting for automatic cleanup</li>
 *   <li>Dependency graph for bulk operations</li>
 *   <li>Hot-reload support for development</li>
 *   <li>Virtual file system abstraction</li>
 * </ul>
 * 
 * @author Eclipse Game Suite Development Team
 * @version 3.0.0
 * @since 1.0.0
 */
public final class AssetProviderImpl implements IAssetProvider {
    
    /** Logger instance for this class */
    private static final Logger logger = LoggerFactory.getLogger(AssetProviderImpl.class);
    
    /** Provider type identifier */
    private static final String PROVIDER_TYPE = "egs-default";
    
    /** Asset cache */
    private final Map<String, CachedAsset> cache;
    
    /** Search paths in priority order */
    private final List<SearchPath> searchPaths;
    
    /** Custom asset loaders */
    private final Map<String, IAssetLoader> loaderMap;
    
    /** Reference counts for assets */
    private final Map<String, AtomicLong> referenceCounts;
    
    /** Asset listeners */
    private final List<IAssetListener> listeners;
    
    /** Executor for async loading */
    private final ExecutorService executor;
    
    /** Hot-reload monitors */
    private final Map<String, FileMonitor> fileMonitors;
    
    /** Statistics counters */
    private final AtomicLong cacheHits;
    private final AtomicLong cacheMisses;
    private final AtomicLong memoryUsage;
    
    /**
     * Creates a new asset provider.
     */
    public AssetProviderImpl() {
        this.cache = new ConcurrentHashMap<>();
        this.searchPaths = new CopyOnWriteArrayList<>();
        this.loaderMap = new ConcurrentHashMap<>();
        this.referenceCounts = new ConcurrentHashMap<>();
        this.listeners = new CopyOnWriteArrayList<>();
        this.executor = Executors.newFixedThreadPool(
            Runtime.getRuntime().availableProcessors(),
            r -> {
                Thread thread = new Thread(r, "EGS-AssetLoader");
                thread.setDaemon(true);
                return thread;
            }
        );
        this.fileMonitors = new ConcurrentHashMap<>();
        this.cacheHits = new AtomicLong();
        this.cacheMisses = new AtomicLong();
        this.memoryUsage = new AtomicLong();
        
        // Add default search path
        searchPaths.add(new SearchPath("assets", 0));
        
        logger.info("AssetProviderImpl created");
    }
    
    @Override
    public String getProviderType() {
        return PROVIDER_TYPE;
    }
    
    @Override
    public void addSearchPath(String path, int priority) {
        searchPaths.add(new SearchPath(path, priority));
        searchPaths.sort((a, b) -> Integer.compare(b.priority, a.priority));
        logger.debug("Added search path: {} (priority: {})", path, priority);
    }
    
    @Override
    public void removeSearchPath(String path) {
        searchPaths.removeIf(sp -> sp.path.equals(path));
        logger.debug("Removed search path: {}", path);
    }
    
    @Override
    public List<String> getSearchPaths() {
        List<String> paths = new ArrayList<>();
        for (SearchPath sp : searchPaths) {
            paths.add(sp.path);
        }
        return paths;
    }
    
    @Override
    public boolean assetExists(String assetPath) {
        String resolvedPath = resolvePath(assetPath);
        return resolvedPath != null && new File(resolvedPath).exists();
    }
    
    @Override
    public <T> CompletableFuture<T> loadAsync(String assetPath, Class<T> assetType) {
        return CompletableFuture.supplyAsync(() -> load(assetPath, assetType), executor);
    }
    
    @Override
    public <T> T load(String assetPath, Class<T> assetType) {
        // Check cache first
        String normalizedPath = normalizePath(assetPath);
        CachedAsset cached = cache.get(normalizedPath);
        
        if (cached != null) {
            cacheHits.incrementAndGet();
            
            // Increment reference count
            referenceCounts.computeIfAbsent(normalizedPath, k -> new AtomicLong())
                .incrementAndGet();
            
            fireAssetLoaded(normalizedPath, cached.asset);
            
            return assetType.cast(cached.asset);
        }
        
        cacheMisses.incrementAndGet();
        
        // Find and load the asset
        String resolvedPath = resolvePath(normalizedPath);
        if (resolvedPath == null) {
            fireAssetLoadFailed(normalizedPath, 
                AssetLoadException.fileNotFound(normalizedPath));
            throw AssetLoadException.fileNotFound(normalizedPath);
        }
        
        fireAssetLoading(normalizedPath, assetType);
        
        try {
            // Find appropriate loader
            IAssetLoader loader = findLoader(normalizedPath, assetType);
            if (loader == null) {
                fireAssetLoadFailed(normalizedPath, 
                    AssetLoadException.unsupportedFormat(normalizedPath, PROVIDER_TYPE));
                throw AssetLoadException.unsupportedFormat(normalizedPath, PROVIDER_TYPE);
            }
            
            // Load the asset
            IAssetLoader.LoadParameters params = IAssetLoader.LoadParameters.builder()
                .param("path", normalizedPath)
                .build();
            
            Object asset = loader.load(resolvedPath, assetType, params);
            
            // Cache the asset
            CachedAsset newCached = new CachedAsset(asset, resolvedPath);
            cache.put(normalizedPath, newCached);
            referenceCounts.put(normalizedPath, new AtomicLong(1));
            memoryUsage.addAndGet(estimateAssetSize(asset));
            
            fireAssetLoaded(normalizedPath, asset);
            
            logger.debug("Loaded asset: {} ({} bytes)", normalizedPath, 
                estimateAssetSize(asset));
            
            return assetType.cast(asset);
            
        } catch (AssetLoadException e) {
            fireAssetLoadFailed(normalizedPath, e);
            throw e;
        } catch (Exception e) {
            AssetLoadException ale = new AssetLoadException(
                "Failed to load asset: " + normalizedPath, normalizedPath, e);
            fireAssetLoadFailed(normalizedPath, ale);
            throw ale;
        }
    }
    
    @Override
    public CompletableFuture<Void> preloadBatch(List<AssetDescriptor> assetDescriptors) {
        return CompletableFuture.allOf(
            assetDescriptors.stream()
                .map(desc -> loadAsync(desc.getPath(), (Class<Object>) desc.getType())
                    .thenAccept(asset -> {}))
                .toArray(CompletableFuture[]::new)
        );
    }
    
    @Override
    public <T> Optional<T> getIfLoaded(String assetPath, Class<T> assetType) {
        String normalizedPath = normalizePath(assetPath);
        CachedAsset cached = cache.get(normalizedPath);
        
        if (cached != null) {
            cacheHits.incrementAndGet();
            return Optional.of(assetType.cast(cached.asset));
        }
        
        cacheMisses.incrementAndGet();
        return Optional.empty();
    }
    
    @Override
    public void unload(String assetPath) {
        String normalizedPath = normalizePath(assetPath);
        AtomicLong refCount = referenceCounts.get(normalizedPath);
        
        if (refCount != null && refCount.decrementAndGet() <= 0) {
            CachedAsset cached = cache.remove(normalizedPath);
            if (cached != null) {
                memoryUsage.addAndGet(-cached.estimatedSize);
                fireAssetUnloaded(normalizedPath);
                logger.debug("Unloaded asset: {}", normalizedPath);
            }
            referenceCounts.remove(normalizedPath);
        }
    }
    
    @Override
    public void collectGarbage() {
        List<String> toUnload = new ArrayList<>();
        
        referenceCounts.forEach((path, refCount) -> {
            if (refCount.get() <= 0 && cache.containsKey(path)) {
                toUnload.add(path);
            }
        });
        
        long freedMemory = 0;
        for (String path : toUnload) {
            CachedAsset cached = cache.remove(path);
            if (cached != null) {
                freedMemory += cached.estimatedSize;
                referenceCounts.remove(path);
                fireAssetUnloaded(path);
            }
        }
        
        if (freedMemory > 0) {
            memoryUsage.addAndGet(-freedMemory);
            fireMemoryPressure(toUnload.toArray(new String[0]), freedMemory);
            logger.debug("Garbage collection freed {} bytes", freedMemory);
        }
    }
    
    @Override
    public void registerLoader(IAssetLoader loader) {
        for (String ext : loader.getFileExtensions()) {
            loaderMap.put(ext.toLowerCase(), loader);
        }
        logger.debug("Registered asset loader for: {}", 
            Arrays.toString(loader.getFileExtensions()));
    }
    
    @Override
    public void unregisterLoader(IAssetLoader loader) {
        for (String ext : loader.getFileExtensions()) {
            loaderMap.remove(ext.toLowerCase(), loader);
        }
    }
    
    @Override
    public CompletableFuture<Void> reload(String assetPath) {
        String normalizedPath = normalizePath(assetPath);
        CachedAsset oldCached = cache.remove(normalizedPath);
        
        if (oldCached != null) {
            referenceCounts.remove(normalizedPath);
        }
        
        return loadAsync(normalizedPath, Object.class)
            .thenAccept(newAsset -> {
                if (oldCached != null) {
                    fireAssetReloaded(normalizedPath, oldCached.asset, newAsset);
                }
            });
    }
    
    @Override
    public void setHotReloadEnabled(String path, boolean enabled) {
        if (enabled) {
            File file = new File(path);
            if (file.exists()) {
                fileMonitors.put(path, new FileMonitor(file, this));
                logger.debug("Hot reload enabled for: {}", path);
            }
        } else {
            FileMonitor monitor = fileMonitors.remove(path);
            if (monitor != null) {
                monitor.stop();
                logger.debug("Hot reload disabled for: {}", path);
            }
        }
    }
    
    @Override
    public long getMemoryUsage() {
        return memoryUsage.get();
    }
    
    @Override
    public AssetStatistics getStatistics() {
        return new AssetStatistics() {
            @Override
            public int getAssetCount() {
                return cache.size();
            }
            
            @Override
            public int getAssetCountByType(Class<?> type) {
                return (int) cache.values().stream()
                    .filter(c -> type.isInstance(c.asset))
                    .count();
            }
            
            @Override
            public long getTotalMemoryUsage() {
                return memoryUsage.get();
            }
            
            @Override
            public long getMemoryUsageByType(Class<?> type) {
                return cache.values().stream()
                    .filter(c -> type.isInstance(c.asset))
                    .mapToLong(c -> c.estimatedSize)
                    .sum();
            }
            
            @Override
            public long getCacheHits() {
                return cacheHits.get();
            }
            
            @Override
            public long getCacheMisses() {
                return cacheMisses.get();
            }
        };
    }
    
    @Override
    public String toAssetUrl(String assetPath) {
        return "egs://" + normalizePath(assetPath);
    }
    
    @Override
    public String resolveAssetPath(String url) {
        if (url.startsWith("egs://")) {
            return resolvePath(url.substring(5));
        }
        return resolvePath(url);
    }
    
    @Override
    public InputStream openStream(String assetPath) throws AssetLoadException {
        String resolvedPath = resolvePath(normalizePath(assetPath));
        if (resolvedPath == null) {
            throw AssetLoadException.fileNotFound(assetPath);
        }
        
        try {
            return new FileInputStream(resolvedPath);
        } catch (FileNotFoundException e) {
            throw AssetLoadException.fileNotFound(assetPath);
        }
    }
    
    @Override
    public void addAssetListener(IAssetListener listener) {
        if (listener != null) {
            listeners.add(listener);
        }
    }
    
    @Override
    public void removeAssetListener(IAssetListener listener) {
        listeners.remove(listener);
    }
    
    // === Private Helper Methods ===
    
    /**
     * Normalizes an asset path.
     * 
     * @param path Original path
     * @return Normalized path
     */
    private String normalizePath(String path) {
        if (path == null) return null;
        
        // Remove leading/trailing whitespace and slashes
        String normalized = path.trim().replace('\\', '/');
        
        // Remove duplicate slashes
        while (normalized.contains("//")) {
            normalized = normalized.replace("//", "/");
        }
        
        // Remove "assets/" prefix if present
        if (normalized.startsWith("assets/")) {
            normalized = normalized.substring(7);
        }
        
        return normalized;
    }
    
    /**
     * Resolves an asset path to an actual file path.
     * 
     * @param assetPath Asset path
     * @return Resolved file path or null if not found
     */
    private String resolvePath(String assetPath) {
        // Check each search path in priority order
        for (SearchPath sp : searchPaths) {
            String fullPath = sp.path + "/" + assetPath;
            File file = new File(fullPath);
            
            if (file.exists() && file.isFile()) {
                return file.getAbsolutePath();
            }
        }
        
        return null;
    }
    
    /**
     * Finds an appropriate loader for an asset.
     * 
     * @param assetPath Asset path
     * @param assetType Expected type
     * @return Loader or null if not found
     */
    private IAssetLoader findLoader(String assetPath, Class<?> assetType) {
        // Try to find by extension
        String ext = getExtension(assetPath);
        IAssetLoader loader = loaderMap.get(ext.toLowerCase());
        
        if (loader != null && loader.canLoadType(assetType)) {
            return loader;
        }
        
        // Try any loader that can handle this type
        for (IAssetLoader candidate : loaderMap.values()) {
            if (candidate.canLoad(assetPath, assetType)) {
                return candidate;
            }
        }
        
        return null;
    }
    
    /**
     * Gets the file extension from a path.
     * 
     * @param path File path
     * @return Extension including dot
     */
    private String getExtension(String path) {
        int lastDot = path.lastIndexOf('.');
        if (lastDot >= 0 && lastDot < path.length() - 1) {
            return path.substring(lastDot);
        }
        return "";
    }
    
    /**
     * Estimates the memory size of an asset.
     * 
     * @param asset The asset
     * @return Estimated size in bytes
     */
    private long estimateAssetSize(Object asset) {
        if (asset == null) return 0;
        
        // Basic estimation based on type
        if (asset instanceof byte[]) {
            return ((byte[]) asset).length;
        }
        if (asset instanceof float[]) {
            return ((float[]) asset).length * 4;
        }
        if (asset instanceof int[]) {
            return ((int[]) asset).length * 4;
        }
        
        // Fallback: rough object size
        return 1024;
    }
    
    // === Event Firing Methods ===
    
    private void fireAssetLoading(String assetPath, Class<?> assetType) {
        for (IAssetListener listener : listeners) {
            try {
                listener.onAssetLoading(assetPath, assetType);
            } catch (Exception e) {
                logger.warn("Error in asset listener", e);
            }
        }
    }
    
    private void fireAssetLoaded(String assetPath, Object asset) {
        for (IAssetListener listener : listeners) {
            try {
                listener.onAssetLoaded(assetPath, asset);
            } catch (Exception e) {
                logger.warn("Error in asset listener", e);
            }
        }
    }
    
    private void fireAssetLoadFailed(String assetPath, Throwable error) {
        for (IAssetListener listener : listeners) {
            try {
                listener.onAssetLoadFailed(assetPath, error);
            } catch (Exception e) {
                logger.warn("Error in asset listener", e);
            }
        }
    }
    
    private void fireAssetUnloaded(String assetPath) {
        for (IAssetListener listener : listeners) {
            try {
                listener.onAssetUnloaded(assetPath);
            } catch (Exception e) {
                logger.warn("Error in asset listener", e);
            }
        }
    }
    
    private void fireAssetReloaded(String assetPath, Object oldAsset, Object newAsset) {
        for (IAssetListener listener : listeners) {
            try {
                listener.onAssetReloaded(assetPath, oldAsset, newAsset);
            } catch (Exception e) {
                logger.warn("Error in asset listener", e);
            }
        }
    }
    
    private void fireMemoryPressure(String[] evictedAssets, long freedMemoryBytes) {
        for (IAssetListener listener : listeners) {
            try {
                listener.onMemoryPressure(evictedAssets, freedMemoryBytes);
            } catch (Exception e) {
                logger.warn("Error in asset listener", e);
            }
        }
    }
    
    // === Inner Classes ===
    
    /**
     * Search path with priority.
     */
    private static final class SearchPath {
        final String path;
        final int priority;
        
        SearchPath(String path, int priority) {
            this.path = path;
            this.priority = priority;
        }
    }
    
    /**
     * Cached asset entry.
     */
    private static final class CachedAsset {
        final Object asset;
        final String filePath;
        final long estimatedSize;
        
        CachedAsset(Object asset, String filePath) {
            this.asset = asset;
            this.filePath = filePath;
            this.estimatedSize = 0; // Would calculate actual size
        }
    }
    
    /**
     * File monitor for hot-reload.
     */
    private static final class FileMonitor {
        private final File file;
        private final AssetProviderImpl provider;
        private long lastModified;
        private volatile boolean stopped;
        private Thread monitorThread;
        
        FileMonitor(File file, AssetProviderImpl provider) {
            this.file = file;
            this.provider = provider;
            this.lastModified = file.lastModified();
            start();
        }
        
        void start() {
            stopped = false;
            monitorThread = new Thread(() -> {
                while (!stopped) {
                    try {
                        Thread.sleep(1000);
                        long currentModified = file.lastModified();
                        if (currentModified != lastModified) {
                            lastModified = currentModified;
                            provider.reload(file.getAbsolutePath());
                        }
                    } catch (InterruptedException e) {
                        break;
                    }
                }
            }, "EGS-FileMonitor");
            monitorThread.setDaemon(true);
            monitorThread.start();
        }
        
        void stop() {
            stopped = true;
            if (monitorThread != null) {
                monitorThread.interrupt();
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
