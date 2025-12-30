/*
 * Eclipse Game Suite (EGS) - Asset Provider Interface
 * 
 * Defines the contract for asset management operations in EGS.
 * This interface provides comprehensive control over resource loading,
 * caching, dependency tracking, and asset transformation.
 */
package com.egs.core.api;

import java.io.InputStream;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

/**
 * Service interface for loading, managing, and caching game assets.
 * 
 * <p>The IAssetProvider is responsible for all resource management operations
 * in the Eclipse Game Suite. It handles loading textures, models, audio files,
 * materials, shaders, and other game resources with efficient caching and
 * asynchronous loading capabilities.</p>
 * 
 * <p>Asset Types Supported:</p>
 * <ul>
 *   <li>Textures: PNG, JPG, DDS, KTX, HDR, TGA</li>
 *   <li>Models: FBX, OBJ, GLTF, GLB, Blend</li>
 *   <li>Audio: WAV, MP3, OGG, FLAC</li>
 *   <li>Materials: EGS material format, PBR definitions</li>
 *   <li>Shaders: GLSL, HLSL source and compiled</li>
 *   <li>Scenes: EGS scene format</li>
 *   <li>Config: JSON, YAML, XML, properties</li>
 * </ul>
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
 * <p>Service Properties:</p>
 * <ul>
 *   <li>OSGi Service Property: com.egs.service.type=asset-provider</li>
 *   <li>Cardinality: singleton-global</li>
 *   <li>Activation: Automatic via Declarative Services</li>
 * </ul>
 * 
 * @author Eclipse Game Suite Development Team
 * @version 3.0.0
 * @since 1.0.0
 */
public interface IAssetProvider {
    
    /**
     * Retrieves the type identifier for this asset provider.
     * 
     * @return A string identifying the provider implementation
     */
    String getProviderType();
    
    /**
     * Adds a search path to the asset resolver.
     * 
     * <p>Search paths are checked in order when resolving asset references.
     * Earlier paths take precedence, allowing for asset overrides via mod
     * directories or development folders.</p>
     * 
     * @param path The directory path to add
     * @param priority Priority order (higher = checked first)
     */
    void addSearchPath(String path, int priority);
    
    /**
     * Removes a search path from the asset resolver.
     * 
     * @param path The directory path to remove
     */
    void removeSearchPath(String path);
    
    /**
     * Returns all registered search paths.
     * 
     * @return List of search paths in priority order
     */
    List<String> getSearchPaths();
    
    /**
     * Checks if an asset exists at the specified location.
     * 
     * @param assetPath The asset path to check
     * @return true if the asset exists
     */
    boolean assetExists(String assetPath);
    
    /**
     * Loads an asset asynchronously and returns a future.
     * 
     * <p>This method initiates an asynchronous load operation, allowing the
     * game to continue running while assets are loaded in the background.
     * Progress events are fired to update listeners.</p>
     * 
     * <p>Loading Process:</p>
     * <ol>
     *   <li>Resolve the asset path to an actual file</li>
     *   <li>Check cache for existing loaded asset</li>
     *   <li>Load asset data from file</li>
     *   <li>Process and convert to runtime format</li>
     *   <li>Cache the processed asset</li>
     *   <li>Fire load complete event</li>
     * </ol>
     * 
     * @param <T> The expected asset type
     * @param assetPath The path to the asset
     * @param assetType The expected class type
     * @return CompletableFuture containing the loaded asset
     */
    <T> CompletableFuture<T> loadAsync(String assetPath, Class<T> assetType);
    
    /**
     * Loads an asset synchronously.
     * 
     * <p>This method blocks until the asset is fully loaded. For better
     * performance and user experience, prefer asynchronous loading via
     * {@link #loadAsync(String, Class)} for non-critical assets.</p>
     * 
     * @param <T> The asset type
     * @param assetPath The path to the asset
     * @param assetType The expected class type
     * @return The loaded asset
     * @throws AssetLoadException if loading fails
     */
    <T> T load(String assetPath, Class<T> assetType);
    
    /**
     * Preloads a batch of assets for future use.
     * 
     * <p>This method initiates loading for multiple assets without immediately
     * blocking. The assets are cached and ready for instant access when needed.
     * Progress is tracked per-asset and overall.</p>
     * 
     * @param assetDescriptors List of asset specifications
     * @return CompletableFuture that completes when all assets are loaded
     */
    CompletableFuture<Void> preloadBatch(List<AssetDescriptor> assetDescriptors);
    
    /**
     * Retrieves a previously loaded asset from cache.
     * 
     * <p>This method returns cached assets without reloading. If the asset
     * has not been loaded, it returns Optional.empty(). Use load() to trigger
     * loading if needed.</p>
     * 
     * @param <T> The asset type
     * @param assetPath The asset path
     * @param assetType The expected class type
     * @return Optional containing the cached asset
     */
    <T> Optional<T> getIfLoaded(String assetPath, Class<T> assetType);
    
    /**
     * Unloads a specific asset from the cache.
     * 
     * <p>This method removes the asset from the cache and releases associated
     * resources. The asset will be reloaded if accessed again. Use reference
     * counting to automatically manage unloading.</p>
     * 
     * @param assetPath The asset path to unload
     */
    void unload(String assetPath);
    
    /**
     * Unloads all assets that are no longer referenced.
     * 
     * <p>This method scans the cache for assets with zero references and
     * releases their resources. Useful for memory management during gameplay
     * or scene transitions.</p>
     */
    void collectGarbage();
    
    /**
     * Registers a custom asset loader for specific types or extensions.
     * 
     * <p>This method allows extension of the asset loading system to support
     * additional file formats or custom asset types. Custom loaders are
     * checked before default loaders.</p>
     * 
     * @param loader The custom asset loader to register
     */
    void registerLoader(IAssetLoader loader);
    
    /**
     * Unregisters a custom asset loader.
     * 
     * @param loader The custom loader to remove
     */
    void unregisterLoader(IAssetLoader loader);
    
    /**
     * Reloads an asset from disk, useful for hot-reload during development.
     * 
     * <p>This method invalidates the cached asset and reloads from disk,
     * replacing the existing version. The asset reference is updated
     * atomically to prevent flickering.</p>
     * 
     * @param assetPath The asset path to reload
     * @return CompletableFuture containing the reloaded asset
     */
    CompletableFuture<Void> reload(String assetPath);
    
    /**
     * Enables or disables hot-reload monitoring for a path.
     * 
     * <p>When enabled, changes to files in the specified path will trigger
     * automatic asset reloading. This is intended for development use only
     * and has performance implications.</p>
     * 
     * @param path The path to monitor
     * @param enabled true to enable monitoring
     */
    void setHotReloadEnabled(String path, boolean enabled);
    
    /**
     * Returns the current memory usage for loaded assets.
     * 
     * @return Memory used in bytes
     */
    long getMemoryUsage();
    
    /**
     * Returns statistics about loaded assets.
     * 
     * @return Asset statistics including counts and sizes
     */
    AssetStatistics getStatistics();
    
    /**
     * Creates an asset URL for external reference.
     * 
     * @param assetPath The asset path
     * @return A URL string for the asset
     */
    String toAssetUrl(String assetPath);
    
    /**
     * Resolves an asset URL to an actual file path.
     * 
     * @param url The asset URL
     * @return The resolved file path
     */
    String resolveAssetPath(String url);
    
    /**
     * Opens a stream to read asset data directly.
     * 
     * <p>This method bypasses caching and loading pipelines, providing
     * direct access to raw asset data. The caller is responsible for
     * closing the stream.</p>
     * 
     * @param assetPath The asset path
     * @return InputStream for reading asset data
     * @throws AssetLoadException if the asset cannot be found
     */
    InputStream openStream(String assetPath);
    
    /**
     * Registers a listener for asset loading events.
     * 
     * @param listener The listener to register
     */
    void addAssetListener(IAssetListener listener);
    
    /**
     * Removes a previously registered asset listener.
     * 
     * @param listener The listener to remove
     */
    void removeAssetListener(IAssetListener listener);
    
    /**
     * Describes an asset for batch loading operations.
     */
    interface AssetDescriptor {
        
        /**
         * Returns the path to the asset.
         * 
         * @return Asset path
         */
        String getPath();
        
        /**
         * Returns the expected type of the asset.
         * 
         * @return Asset class type
         */
        Class<?> getType();
        
        /**
         * Returns whether to load this asset synchronously.
         * 
         * @return true for synchronous loading
         */
        boolean isSynchronous();
        
        /**
         * Returns priority for loading order.
         * 
         * @return Priority value (higher = loaded first)
         */
        int getPriority();
        
        /**
         * Creates a new descriptor for an asset.
         * 
         * @param path Asset path
         * @param type Expected type
         * @return New descriptor
         */
        static AssetDescriptor of(String path, Class<?> type) {
            return new AssetDescriptor() {
                @Override
                public String getPath() { return path; }
                @Override
                public Class<?> getType() { return type; }
                @Override
                public boolean isSynchronous() { return false; }
                @Override
                public int getPriority() { return 0; }
            };
        }
        
        /**
         * Creates a synchronous descriptor.
         * 
         * @param path Asset path
         * @param type Expected type
         * @param priority Loading priority
         * @return New descriptor
         */
        static AssetDescriptor synchronous(String path, Class<?> type, int priority) {
            return new AssetDescriptor() {
                @Override
                public String getPath() { return path; }
                @Override
                public Class<?> getType() { return type; }
                @Override
                public boolean isSynchronous() { return true; }
                @Override
                public int getPriority() { return priority; }
            };
        }
    }
    
    /**
     * Statistics about loaded assets.
     */
    interface AssetStatistics {
        
        /**
         * Returns the total number of loaded assets.
         * 
         * @return Asset count
         */
        int getAssetCount();
        
        /**
         * Returns the number of assets by type.
         * 
         * @param type Asset class
         * @return Count of assets of that type
         */
        int getAssetCountByType(Class<?> type);
        
        /**
         * Returns total memory used by assets.
         * 
         * @return Memory in bytes
         */
        long getTotalMemoryUsage();
        
        /**
         * Returns memory used by a specific type.
         * 
         * @param type Asset class
         * @return Memory in bytes
         */
        long getMemoryUsageByType(Class<?> type);
        
        /**
         * Returns the number of cache hits.
         * 
         * @return Cache hit count
         */
        long getCacheHits();
        
        /**
         * Returns the number of cache misses.
         * 
         * @return Cache miss count
         */
        long getCacheMisses();
        
        /**
         * Returns the cache hit ratio.
         * 
         * @return Ratio as a double (0.0 to 1.0)
         */
        default double getCacheHitRatio() {
            long hits = getCacheHits();
            long misses = getCacheMisses();
            double total = hits + misses;
            return total > 0 ? hits / total : 0.0;
        }
    }
}
