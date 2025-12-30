/*
 * Eclipse Game Suite (EGS) - Asset Loading Exceptions
 * 
 * Exception classes for asset loading operations.
 */
package com.egs.core.api.exceptions;

/**
 * Exception thrown when asset loading fails.
 * 
 * <p>This exception is thrown when an asset cannot be loaded due to file
 * not found, invalid format, corrupted data, or other loading errors.</p>
 * 
 * @author Eclipse Game Suite Development Team
 * @version 3.0.0
 * @since 1.0.0
 */
public class AssetLoadException extends EGSException {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * Asset path that failed to load.
     */
    private final String assetPath;
    
    /**
     * Creates a new exception with a message.
     * 
     * @param message Exception message
     */
    public AssetLoadException(String message) {
        super(message, ErrorCodes.ASSET_LOAD_FAILED);
        this.assetPath = null;
    }
    
    /**
     * Creates a new exception with a message and path.
     * 
     * @param message Exception message
     * @param assetPath Path of the asset that failed
     */
    public AssetLoadException(String message, String assetPath) {
        super(message, ErrorCodes.ASSET_LOAD_FAILED);
        this.assetPath = assetPath;
    }
    
    /**
     * Creates a new exception with a message, path, and cause.
     * 
     * @param message Exception message
     * @param assetPath Path of the asset that failed
     * @param cause The underlying cause
     */
    public AssetLoadException(String message, String assetPath, Throwable cause) {
        super(message, ErrorCodes.ASSET_LOAD_FAILED, cause);
        this.assetPath = assetPath;
    }
    
    /**
     * Creates a new exception for file not found.
     * 
     * @param assetPath Path that was not found
     * @return New exception instance
     */
    public static AssetLoadException fileNotFound(String assetPath) {
        return new AssetLoadException(
            "Asset file not found: " + assetPath,
            assetPath
        );
    }
    
    /**
     * Creates a new exception for invalid format.
     * 
     * @param assetPath Path of the invalid file
     * @param expectedFormat Expected format description
     * @return New exception instance
     */
    public static AssetLoadException invalidFormat(String assetPath, String expectedFormat) {
        return new AssetLoadException(
            "Invalid asset format for " + assetPath + ". Expected: " + expectedFormat,
            assetPath
        );
    }
    
    /**
     * Creates a new exception for corrupted data.
     * 
     * @param assetPath Path of the corrupted file
     * @param details Details about the corruption
     * @return New exception instance
     */
    public static AssetLoadException corruptedData(String assetPath, String details) {
        return new AssetLoadException(
            "Asset data is corrupted: " + assetPath + " - " + details,
            assetPath
        );
    }
    
    /**
     * Creates a new exception for unsupported format.
     * 
     * @param assetPath Path of the unsupported file
     * @param loaderName Name of the loader that failed
     * @return New exception instance
     */
    public static AssetLoadException unsupportedFormat(String assetPath, String loaderName) {
        return new AssetLoadException(
            "Unsupported asset format: " + assetPath + " (Loader: " + loaderName + ")",
            assetPath
        );
    }
    
    /**
     * Returns the asset path that failed to load.
     * 
     * @return Asset path or null if not available
     */
    public String getAssetPath() {
        return assetPath;
    }
    
    @Override
    public ErrorCategory getCategory() {
        return ErrorCategory.ASSET_LOADING;
    }
    
    /**
     * Common error codes for asset loading.
     */
    public static class ErrorCodes {
        public static final int ASSET_LOAD_FAILED = 1000;
        public static final int FILE_NOT_FOUND = 1001;
        public static final int INVALID_FORMAT = 1002;
        public static final int CORRUPTED_DATA = 1003;
        public static final int UNSUPPORTED_FORMAT = 1004;
        public static final int PERMISSION_DENIED = 1005;
        public static final int DISK_IO_ERROR = 1006;
        public static final int OUT_OF_MEMORY = 1007;
        public static final int ASSET_ALREADY_LOADED = 1008;
        public static final int UNLOAD_FAILED = 1009;
    }
}

/**
 * Exception thrown when scene loading fails.
 * 
 * <p>This exception is thrown when a scene cannot be loaded due to missing
 * files, invalid format, or other scene-specific errors.</p>
 * 
 * @author Eclipse Game Suite Development Team
 * @version 3.0.0
 * @since 1.0.0
 */
class SceneLoadException extends EGSException {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * Scene path that failed to load.
     */
    private final String scenePath;
    
    /**
     * Creates a new exception with a message.
     * 
     * @param message Exception message
     */
    public SceneLoadException(String message) {
        super(message, ErrorCodes.SCENE_LOAD_FAILED);
        this.scenePath = null;
    }
    
    /**
     * Creates a new exception with a message and path.
     * 
     * @param message Exception message
     * @param scenePath Path of the scene that failed
     */
    public SceneLoadException(String message, String scenePath) {
        super(message, ErrorCodes.SCENE_LOAD_FAILED);
        this.scenePath = scenePath;
    }
    
    /**
     * Creates a new exception with a message, path, and cause.
     * 
     * @param message Exception message
     * @param scenePath Path of the scene that failed
     * @param cause The underlying cause
     */
    public SceneLoadException(String message, String scenePath, Throwable cause) {
        super(message, ErrorCodes.SCENE_LOAD_FAILED, cause);
        this.scenePath = scenePath;
    }
    
    /**
     * Returns the scene path that failed to load.
     * 
     * @return Scene path or null if not available
     */
    public String getScenePath() {
        return scenePath;
    }
    
    @Override
    public ErrorCategory getCategory() {
        return ErrorCategory.SCENE_MANAGEMENT;
    }
}

/**
 * Exception thrown when scene saving fails.
 * 
 * <p>This exception is thrown when a scene cannot be saved due to file
 * permission issues, disk full, or serialization errors.</p>
 * 
 * @author Eclipse Game Suite Development Team
 * @version 3.0.0
 * @since 1.0.0
 */
class SceneSaveException extends EGSException {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * Destination path for the scene save.
     */
    private final String savePath;
    
    /**
     * Creates a new exception with a message.
     * 
     * @param message Exception message
     */
    public SceneSaveException(String message) {
        super(message, ErrorCodes.SCENE_SAVE_FAILED);
        this.savePath = null;
    }
    
    /**
     * Creates a new exception with a message and path.
     * 
     * @param message Exception message
     * @param savePath Path where save was attempted
     */
    public SceneSaveException(String message, String savePath) {
        super(message, ErrorCodes.SCENE_SAVE_FAILED);
        this.savePath = savePath;
    }
    
    /**
     * Creates a new exception with a message, path, and cause.
     * 
     * @param message Exception message
     * @param savePath Path where save was attempted
     * @param cause The underlying cause
     */
    public SceneSaveException(String message, String savePath, Throwable cause) {
        super(message, ErrorCodes.SCENE_SAVE_FAILED, cause);
        this.savePath = savePath;
    }
    
    /**
     * Returns the save path.
     * 
     * @return Save path or null if not available
     */
    public String getSavePath() {
        return savePath;
    }
    
    @Override
    public ErrorCategory getCategory() {
        return ErrorCategory.SCENE_MANAGEMENT;
    }
}
