/*
 * Eclipse Game Suite (EGS) - Asset Listener Interface
 * 
 * Defines the contract for receiving asset-related events.
 */
package com.egs.core.api.events;

import com.egs.core.api.IAssetProvider;

/**
 * Interface for receiving asset loading events.
 * 
 * <p>Implement this interface to react to asset lifecycle events including
 * loading progress, completion, failure, and hot-reload notifications.</p>
 * 
 * @author Eclipse Game Suite Development Team
 * @version 3.0.0
 * @since 1.0.0
 */
public interface IAssetListener {
    
    /**
     * Called when asset loading begins.
     * 
     * @param assetPath Path of the asset being loaded
     * @param assetType Expected type of the asset
     */
    default void onAssetLoading(String assetPath, Class<?> assetType) {}
    
    /**
     * Called during asset loading progress.
     * 
     * @param assetPath Path of the asset being loaded
     * @param progress Progress from 0.0 to 1.0
     * @param currentBytes Bytes loaded so far
     * @param totalBytes Total bytes to load
     */
    default void onAssetLoadingProgress(String assetPath, float progress, 
                                         long currentBytes, long totalBytes) {}
    
    /**
     * Called when an asset is successfully loaded.
     * 
     * @param assetPath Path of the loaded asset
     * @param asset The loaded asset instance
     */
    default void onAssetLoaded(String assetPath, Object asset) {}
    
    /**
     * Called when asset loading fails.
     * 
     * @param assetPath Path of the asset that failed
     * @param error The error that occurred
     */
    default void onAssetLoadFailed(String assetPath, Throwable error) {}
    
    /**
     * Called when an asset is unloaded.
     * 
     * @param assetPath Path of the unloaded asset
     */
    default void onAssetUnloaded(String assetPath) {}
    
    /**
     * Called when an asset is reloaded (hot-reload).
     * 
     * @param assetPath Path of the reloaded asset
     * @param oldAsset The previous asset instance
     * @param newAsset The new asset instance
     */
    default void onAssetReloaded(String assetPath, Object oldAsset, Object newAsset) {}
    
    /**
     * Called when a file change is detected for hot-reload.
     * 
     * @param assetPath Path of the changed file
     */
    default void onFileChanged(String assetPath) {}
    
    /**
     * Called when batch loading begins.
     * 
     * @param totalCount Total number of assets to load
     */
    default void onBatchLoadingStarted(int totalCount) {}
    
    /**
     * Called during batch loading progress.
     * 
     * @param currentIndex Current asset index
     * @param totalCount Total assets
     * @param currentAssetPath Path of current asset
     */
    default void onBatchLoadingProgress(int currentIndex, int totalCount, String currentAssetPath) {}
    
    /**
     * Called when batch loading completes.
     * 
     * @param loadedCount Number of assets successfully loaded
     * @param failedCount Number of assets that failed
     * @param totalTimeMs Total loading time in milliseconds
     */
    default void onBatchLoadingCompleted(int loadedCount, int failedCount, long totalTimeMs) {}
    
    /**
     * Called when an asset is referenced (used by another asset or entity).
     * 
     * @param assetPath Path of the referenced asset
     * @param referrer Path of the asset referencing this one
     */
    default void onAssetReferenced(String assetPath, String referrer) {}
    
    /**
     * Called when an asset reference is released.
     * 
     * @param assetPath Path of the asset
     * @param referrer Path of the asset that released the reference
     */
    default void onAssetReferenceReleased(String assetPath, String referrer) {}
    
    /**
     * Called when memory pressure requires asset eviction.
     * 
     * @param evictedAssets Paths of evicted assets
     * @param freedMemoryBytes Bytes of memory freed
     */
    default void onMemoryPressure(String[] evictedAssets, long freedMemoryBytes) {}
    
    /**
     * Called when asset statistics are updated.
     * 
     * @param statistics Current asset statistics
     */
    default void onStatisticsUpdated(IAssetProvider.AssetStatistics statistics) {}
}
