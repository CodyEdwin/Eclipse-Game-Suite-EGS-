/*
 * Eclipse Game Suite (EGS) - Asset Loader Interface
 * 
 * Defines the contract for custom asset loading implementations.
 */
package com.egs.core.api.services;

import java.io.InputStream;

/**
 * Interface for custom asset loader implementations.
 * 
 * <p>Implement this interface to add support for additional asset formats
 * or custom asset types. Custom loaders are registered with the asset
 * provider and called during asset loading operations.</p>
 * 
 * <p>Implementation Requirements:</p>
 * <ul>
 *   <li>Loaders must be thread-safe for asynchronous loading</li>
 *   <li>Load methods should not block - return CompletableFuture for async</li>
 *   <li>Proper resource cleanup in dispose() method</li>
 *   <li>Handle missing files gracefully with exceptions</li>
 * </ul>
 * 
 * @author Eclipse Game Suite Development Team
 * @version 3.0.0
 * @since 1.0.0
 */
public interface IAssetLoader {
    
    /**
     * Returns the file extensions this loader handles.
     * 
     * @return Array of file extensions (e.g., ".fbx", ".json")
     */
    String[] getFileExtensions();
    
    /**
     * Returns the asset types this loader can produce.
     * 
     * @return Array of asset class types
     */
    Class<?>[] getAssetTypes();
    
    /**
     * Returns the priority of this loader.
     * 
     * <p>Higher priority loaders are checked first. Default loaders
     * have priority 0. Use higher values for overriding loaders.</p>
     * 
     * @return Priority value
     */
    default int getPriority() {
        return 0;
    }
    
    /**
     * Checks if this loader can handle the given asset.
     * 
     * @param assetPath Path to the asset
     * @param assetType Expected asset type
     * @return true if this loader can handle the asset
     */
    default boolean canLoad(String assetPath, Class<?> assetType) {
        String extension = getExtension(assetPath);
        for (String ext : getFileExtensions()) {
            if (ext.equalsIgnoreCase(extension)) {
                if (canLoadType(assetType)) {
                    return true;
                }
            }
        }
        return false;
    }
    
    /**
     * Checks if this loader can produce the given type.
     * 
     * @param assetType Asset class to check
     * @return true if this loader can produce the type
     */
    default boolean canLoadType(Class<?> assetType) {
        for (Class<?> type : getAssetTypes()) {
            if (type.isAssignableFrom(assetType)) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * Synchronously loads an asset.
     * 
     * <p>This method blocks until the asset is fully loaded. For better
     * performance, implement async loading in loadAsync().</p>
     * 
     * @param assetPath Path to the asset
     * @param assetType Expected type
     * @param parameters Additional loading parameters
     * @return The loaded asset
     * @throws AssetLoadException if loading fails
     */
    Object load(String assetPath, Class<?> assetType, LoadParameters parameters) 
        throws AssetLoadException;
    
    /**
     * Returns metadata about an asset without loading it fully.
     * 
     * @param assetPath Path to the asset
     * @return Asset metadata
     * @throws AssetLoadException if metadata cannot be read
     */
    default AssetMetadata getMetadata(String assetPath) throws AssetLoadException {
        return null;
    }
    
    /**
     * Validates that an asset file is readable and valid.
     * 
     * @param assetPath Path to the asset
     * @return true if the asset is valid
     */
    default boolean validate(String assetPath) {
        try {
            Object asset = load(assetPath, getAssetTypes()[0], null);
            return asset != null;
        } catch (AssetLoadException e) {
            return false;
        }
    }
    
    /**
     * Called when the loader is registered.
     * 
     * @param assetProvider The asset provider registering this loader
     */
    default void initialize(IAssetProvider assetProvider) {}
    
    /**
     * Called when the loader is unregistered.
     */
    default void dispose() {}
    
    /**
     * Extracts the file extension from a path.
     * 
     * @param path File path
     * @return Extension including dot (e.g., ".fbx")
     */
    static String getExtension(String path) {
        int lastDot = path.lastIndexOf('.');
        if (lastDot >= 0 && lastDot < path.length() - 1) {
            return path.substring(lastDot);
        }
        return "";
    }
    
    /**
     * Asset loading parameters.
     */
    interface LoadParameters {
        /**
         * Returns a parameter value.
         * 
         * @param key Parameter key
         * @return Parameter value or null
         */
        Object get(String key);
        
        /**
         * Returns a parameter value with default.
         * 
         * @param key Parameter key
         * @param defaultValue Default value
         * @return Parameter value or default
         */
        default Object get(String key, Object defaultValue) {
            Object value = get(key);
            return value != null ? value : defaultValue;
        }
        
        /**
         * Returns a string parameter.
         * 
         * @param key Parameter key
         * @return String value or null
         */
        default String getString(String key) {
            Object value = get(key);
            return value != null ? value.toString() : null;
        }
        
        /**
         * Returns an integer parameter.
         * 
         * @param key Parameter key
         * @param defaultValue Default value
         * @return Integer value or default
         */
        default int getInt(String key, int defaultValue) {
            Object value = get(key);
            if (value instanceof Number) {
                return ((Number) value).intValue();
            }
            if (value instanceof String) {
                try {
                    return Integer.parseInt((String) value);
                } catch (NumberFormatException e) {
                    return defaultValue;
                }
            }
            return defaultValue;
        }
        
        /**
         * Returns a boolean parameter.
         * 
         * @param key Parameter key
         * @param defaultValue Default value
         * @return Boolean value or default
         */
        default boolean getBoolean(String key, boolean defaultValue) {
            Object value = get(key);
            if (value instanceof Boolean) {
                return (Boolean) value;
            }
            if (value instanceof String) {
                return Boolean.parseBoolean((String) value);
            }
            return defaultValue;
        }
        
        /**
         * Creates a new parameters instance.
         * 
         * @return New parameters builder
         */
        static Builder builder() {
            return new Builder();
        }
        
        /**
         * Builder for load parameters.
         */
        class Builder {
            private final java.util.Map<String, Object> params = new java.util.HashMap<>();
            
            public Builder param(String key, Object value) {
                params.put(key, value);
                return this;
            }
            
            public Builder string(String key, String value) {
                params.put(key, value);
                return this;
            }
            
            public Builder integer(String key, int value) {
                params.put(key, value);
                return this;
            }
            
            public Builder booleanParam(String key, boolean value) {
                params.put(key, value);
                return this;
            }
            
            public LoadParameters build() {
                return new LoadParameters() {
                    @Override
                    public Object get(String key) {
                        return params.get(key);
                    }
                };
            }
        }
    }
    
    /**
     * Asset metadata for preview and information display.
     */
    interface AssetMetadata {
        /**
         * Returns the asset dimensions if applicable.
         * 
         * @return Width, height, depth array or null
         */
        default int[] getDimensions() { return null; }
        
        /**
         * Returns the file size in bytes.
         * 
         * @return File size
         */
        default long getFileSize() { return 0; }
        
        /**
         * Returns the last modified timestamp.
         * 
         * @return Timestamp in milliseconds
         */
        default long getLastModified() { return 0; }
        
        /**
         * Returns the format or encoding used.
         * 
         * @return Format string or null
         */
        default String getFormat() { return null; }
        
        /**
         * Returns additional metadata as key-value pairs.
         * 
         * @return Metadata map
         */
        default java.util.Map<String, Object> getAdditionalInfo() {
            return java.util.Collections.emptyMap();
        }
        
        /**
         * Creates metadata with dimensions.
         * 
         * @param width Width
         * @param height Height
         * @return Asset metadata
         */
        static AssetMetadata withDimensions(int width, int height) {
            return new AssetMetadata() {
                @Override
                public int[] getDimensions() { return new int[]{width, height, 0}; }
            };
        }
        
        /**
         * Creates metadata with dimensions and format.
         * 
         * @param width Width
         * @param height Height
         * @param format Format string
         * @return Asset metadata
         */
        static AssetMetadata withDimensionsAndFormat(int width, int height, String format) {
            return new AssetMetadata() {
                @Override
                public int[] getDimensions() { return new int[]{width, height, 0}; }
                @Override
                public String getFormat() { return format; }
            };
        }
    }
}
