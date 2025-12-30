/*
 * Eclipse Game Suite - Import Asset Action
 * Copyright (C) 2025 Eclipse Game Suite Project
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the Eclipse Public License v2.0 with Classpath Exception.
 * You can find a copy of the license at:
 * https://www.eclipse.org/org/documents/epl-v20.html
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the license for the specific language governing permissions and
 * limitations under the license.
 */
package com.egs.editor.scene.actions;

import com.egs.editor.scene.SceneEditorView;
import org.eclipse.jface.action.Action;
import org.eclipse.jface.resource.ImageDescriptor;
import org.eclipse.jface.window.Window;
import org.eclipse.swt.widgets.FileDialog;
import org.eclipse.ui.ISharedImages;
import org.eclipse.ui.PlatformUI;
import org.eclipse.ui.dialogs.ElementListSelectionDialog;

import java.io.File;

/**
 * ImportAssetAction represents the action for importing assets into the scene editor.
 * This action is typically invoked from the context menu when the user right-clicks
 * in the scene view and selects "Import Asset". It provides a convenient way to add
 * visual assets such as images, sprites, and models to the current scene.
 *
 * <p>The action opens a file selection dialog that allows the user to browse their
 * file system and select asset files. After selection, the assets are imported into
 * the project's asset registry and can be placed in the scene as entities.</p>
 *
 * <h2>Supported Asset Types</h2>
 * <p>This action supports importing various types of assets:</p>
 * <ul>
 *   <li><b>Images</b>: PNG, JPEG, BMP, GIF, and other common image formats</li>
 *   <li><b>Sprites</b>: Sprite sheets and animation frames</li>
 *   <li><b>Models</b>: OBJ, FBX, GLTF, and other 3D model formats</li>
 *   <li><b>Audio</b>: WAV, MP3, OGG audio files</li>
 *   <li><b>Fonts</b>: TTF and OTF font files</li>
 * </ul>
 *
 * <h2>Import Process</h2>
 * <ol>
 *   <li>User activates the action</li>
 *   <li>File dialog opens showing supported asset files</li>
 *   <li>User selects one or more files to import</li>
 *   <li>Files are copied to the project's asset directory</li>
 *   <li>Asset metadata is registered in the asset registry</li>
 *   <li>New assets become available for use in the scene</li>
 * </ol>
 *
 * @author Eclipse Game Suite Development Team
 * @version 3.0.0
 * @since 1.0.0
 */
public class ImportAssetAction extends Action {

    // ============== Constants ==============

    /**
     * The action ID for programmatic identification.
     */
    public static final String ACTION_ID = "com.egs.editor.scene.actions.importAsset";

    /**
     * Default text displayed in the menu.
     */
    public static final String TEXT = "Import Asset";

    /**
     * Default tooltip description.
     */
    public static final String TOOLTIP = "Import an asset into the scene";

    /**
     * Default accelerator key sequence.
     */
    public static final String ACCELERATOR = "Ctrl+I";

    /**
     * Filter extensions for image files.
     */
    private static final String[] IMAGE_EXTENSIONS = {
        "*.png", "*.jpg", "*.jpeg", "*.bmp", "*.gif", "*.tiff", "*.tif"
    };

    /**
     * Filter extensions for 3D model files.
     */
    private static final String[] MODEL_EXTENSIONS = {
        "*.obj", "*.fbx", "*.gltf", "*.glb", "*.3ds"
    };

    /**
     * Filter extensions for audio files.
     */
    private static final String[] AUDIO_EXTENSIONS = {
        "*.wav", "*.mp3", "*.ogg", "*.flac", "*.aac"
    };

    /**
     * Filter extensions for font files.
     */
    private static final String[] FONT_EXTENSIONS = {
        "*.ttf", "*.otf"
    };

    /**
     * Wildcard pattern for all supported files.
     */
    private static final String ALL_SUPPORTED = "*.png;*.jpg;*.jpeg;*.bmp;*.gif;*.obj;*.fbx;*.gltf;*.wav;*.mp3;*.ttf";

    // ============== Instance Variables ==============

    /**
     * Reference to the scene editor view.
     */
    private final SceneEditorView sceneEditorView;

    /**
     * Flag to allow importing multiple files at once.
     */
    private boolean allowMultiSelect = true;

    /**
     * Target asset type for filtering.
     * If null, all types are shown.
     */
    private AssetType targetAssetType;

    /**
     * Destination path within the asset directory.
     * If null, assets are placed at the root.
     */
    private String destinationPath;

    // ============== Constructor ==============

    /**
     * Creates a new ImportAssetAction for the specified scene editor view.
     *
     * @param sceneEditorView The scene editor view to operate on
     */
    public ImportAssetAction(SceneEditorView sceneEditorView) {
        if (sceneEditorView == null) {
            throw new IllegalArgumentException("Scene editor view cannot be null");
        }

        this.sceneEditorView = sceneEditorView;

        // Configure action properties
        setText(TEXT);
        setToolTipText(TOOLTIP);
        setId(ACTION_ID);
        setActionDefinitionId(ACCELERATOR);

        // Set up image
        ImageDescriptor imageDescriptor = createImageDescriptor();
        if (imageDescriptor != null) {
            setImageDescriptor(imageDescriptor);
        }

        // Configure as check action for toggle behavior
        setChecked(false);

        // Enable by default
        setEnabled(true);
    }

    /**
     * Creates an image descriptor for this action.
     *
     * @return The image descriptor, or null if unavailable
     */
    private ImageDescriptor createImageDescriptor() {
        ISharedImages sharedImages = PlatformUI.getWorkbench().getSharedImages();

        ImageDescriptor descriptor = sharedImages.getImageDescriptor(ISharedImages.IMG_OBJ_FILE);
        if (descriptor != null) {
            return descriptor;
        }

        return null;
    }

    // ============== Action Implementation ==============

    /**
     * Executes the import asset action.
     * This method opens the file dialog and processes the selected files.
     */
    @Override
    public void run() {
        if (!isEnabled() || sceneEditorView == null) {
            return;
        }

        try {
            // Open the file dialog
            String[] selectedFiles = showFileDialog();

            if (selectedFiles == null || selectedFiles.length == 0) {
                // User cancelled
                return;
            }

            // Import each selected file
            int successCount = 0;
            for (String filePath : selectedFiles) {
                if (importAsset(filePath)) {
                    successCount++;
                }
            }

            // Report results
            reportImportResults(successCount, selectedFiles.length);

        } catch (Exception e) {
            handleError("Failed to import assets", e);
        }
    }

    /**
     * Shows the file selection dialog.
     *
     * @return Array of selected file paths, or null if cancelled
     */
    private String[] showFileDialog() {
        FileDialog dialog = new FileDialog(sceneEditorView.getSite().getShell());

        // Configure dialog
        dialog.setText("Import Assets");
        dialog.setFilterPath(getDefaultImportDirectory());

        // Set filter based on target asset type
        String[] filterExtensions = getFilterExtensions();
        if (filterExtensions != null && filterExtensions.length > 0) {
            dialog.setFilterExtensions(filterExtensions);
        }

        // Enable multi-select if allowed
        dialog.setMultipleSelection(allowMultiSelect);

        // Open dialog and return result
        String result = dialog.open();
        if (result == null) {
            return null;
        }

        return dialog.getFileNames();
    }

    /**
     * Gets the filter extensions based on target asset type.
     *
     * @return Array of filter extensions, or null for all files
     */
    private String[] getFilterExtensions() {
        if (targetAssetType != null) {
            switch (targetAssetType) {
                case IMAGE:
                    return IMAGE_EXTENSIONS;
                case MODEL:
                    return MODEL_EXTENSIONS;
                case AUDIO:
                    return AUDIO_EXTENSIONS;
                case FONT:
                    return FONT_EXTENSIONS;
            }
        }

        // Return combined extensions
        return new String[] { ALL_SUPPORTED };
    }

    /**
     * Gets the default import directory.
     *
     * @return The default directory path
     */
    private String getDefaultImportDirectory() {
        // Use the user's home directory as default
        return System.getProperty("user.home");
    }

    /**
     * Imports a single asset file.
     *
     * @param filePath The path to the file to import
     * @return true if import was successful
     */
    private boolean importAsset(String filePath) {
        try {
            // Validate the file
            File sourceFile = new File(filePath);
            if (!sourceFile.exists() || !sourceFile.isFile()) {
                logWarning("File not found or not a file: " + filePath);
                return false;
            }

            // Determine asset type from file extension
            AssetType assetType = determineAssetType(filePath);
            if (assetType == null) {
                logWarning("Unsupported file type: " + filePath);
                return false;
            }

            // Copy file to asset directory
            String destination = copyToAssetDirectory(sourceFile, assetType);
            if (destination == null) {
                return false;
            }

            // Register asset in registry
            registerAsset(destination, assetType);

            logInfo("Successfully imported: " + filePath);
            return true;

        } catch (Exception e) {
            logError("Failed to import: " + filePath, e);
            return false;
        }
    }

    /**
     * Determines the asset type from file extension.
     *
     * @param filePath The file path to analyze
     * @return The determined asset type, or null if unknown
     */
    private AssetType determineAssetType(String filePath) {
        String lowerPath = filePath.toLowerCase();

        if (endsWithAny(lowerPath, IMAGE_EXTENSIONS)) {
            return AssetType.IMAGE;
        }
        if (endsWithAny(lowerPath, MODEL_EXTENSIONS)) {
            return AssetType.MODEL;
        }
        if (endsWithAny(lowerPath, AUDIO_EXTENSIONS)) {
            return AssetType.AUDIO;
        }
        if (endsWithAny(lowerPath, FONT_EXTENSIONS)) {
            return AssetType.FONT;
        }

        return null;
    }

    /**
     * Checks if a string ends with any of the given suffixes.
     *
     * @param str The string to check
     * @param suffixes The suffixes to check for
     * @return true if the string ends with any suffix
     */
    private boolean endsWithAny(String str, String[] suffixes) {
        for (String suffix : suffixes) {
            if (str.endsWith(suffix.replace("*", ""))) {
                return true;
            }
        }
        return false;
    }

    /**
     * Copies the source file to the project's asset directory.
     *
     * @param sourceFile The source file to copy
     * @param assetType The type of asset being imported
     * @return The destination path, or null if copy failed
     */
    private String copyToAssetDirectory(File sourceFile, AssetType assetType) {
        // Determine destination path
        String assetFolder = getAssetFolderForType(assetType);
        String destinationFolder = getAssetDirectory() + "/" + assetFolder;

        // Create destination directory if needed
        File destDir = new File(destinationFolder);
        if (!destDir.exists()) {
            destDir.mkdirs();
        }

        // Create destination file
        String fileName = sourceFile.getName();
        File destinationFile = new File(destinationFolder, fileName);

        // Handle duplicate names
        int counter = 1;
        while (destinationFile.exists()) {
            String baseName = getBaseName(fileName);
            String extension = getExtension(fileName);
            String newName = baseName + "_" + counter + "." + extension;
            destinationFile = new File(destinationFolder, newName);
            counter++;
        }

        // Copy the file
        try {
            copyFile(sourceFile, destinationFile);
            return destinationFile.getAbsolutePath();
        } catch (Exception e) {
            logError("Failed to copy file", e);
            return null;
        }
    }

    /**
     * Gets the asset folder name for a given asset type.
     *
     * @param assetType The asset type
     * @return The folder name
     */
    private String getAssetFolderForType(AssetType assetType) {
        if (assetType != null) {
            switch (assetType) {
                case IMAGE: return "textures";
                case MODEL: return "models";
                case AUDIO: return "audio";
                case FONT: return "fonts";
            }
        }
        return "misc";
    }

    /**
     * Gets the project's asset directory path.
     *
     * @return The asset directory path
     */
    private String getAssetDirectory() {
        // This would be obtained from the project configuration
        return "assets";
    }

    /**
     * Gets the base name of a file without extension.
     *
     * @param fileName The file name
     * @return The base name
     */
    private String getBaseName(String fileName) {
        int dotIndex = fileName.lastIndexOf('.');
        if (dotIndex > 0) {
            return fileName.substring(0, dotIndex);
        }
        return fileName;
    }

    /**
     * Gets the extension of a file.
     *
     * @param fileName The file name
     * @return The extension without the dot
     */
    private String getExtension(String fileName) {
        int dotIndex = fileName.lastIndexOf('.');
        if (dotIndex > 0) {
            return fileName.substring(dotIndex + 1);
        }
        return "";
    }

    /**
     * Copies a file from source to destination.
     *
     * @param source The source file
     * @param destination The destination file
     * @throws Exception if copy fails
     */
    private void copyFile(File source, File destination) throws Exception {
        // Using Java NIO for file copy
        java.nio.file.Files.copy(
            source.toPath(),
            destination.toPath(),
            java.nio.file.StandardCopyOption.REPLACE_EXISTING
        );
    }

    /**
     * Registers the imported asset in the asset registry.
     *
     * @param assetPath The path to the asset
     * @param assetType The type of asset
     */
    private void registerAsset(String assetPath, AssetType assetType) {
        // Asset registration would be delegated to the asset registry
        // assetRegistry.register(new AssetMetadata(assetPath, assetType));
    }

    /**
     * Reports the results of the import operation.
     *
     * @param successCount Number of successfully imported files
     * @param totalCount Total number of files attempted
     */
    private void reportImportResults(int successCount, int totalCount) {
        if (successCount == totalCount) {
            logInfo("Successfully imported " + successCount + " asset(s)");
        } else if (successCount > 0) {
            logWarning("Imported " + successCount + " of " + totalCount + " assets");
        } else {
            logWarning("Failed to import any assets");
        }
    }

    // ============== Error Handling ==============

    /**
     * Handles an error during action execution.
     *
     * @param message The error message
     * @param exception The exception that occurred
     */
    private void handleError(String message, Exception exception) {
        System.err.println("[ERROR] ImportAssetAction: " + message);
        if (exception != null) {
            exception.printStackTrace();
        }
    }

    /**
     * Logs a warning message.
     *
     * @param message The message to log
     */
    private void logWarning(String message) {
        System.out.println("[WARNING] ImportAssetAction: " + message);
    }

    /**
     * Logs an info message.
     *
     * @param message The message to log
     */
    private void logInfo(String message) {
        System.out.println("[INFO] ImportAssetAction: " + message);
    }

    /**
     * Logs an error message with exception.
     *
     * @param message The error message
     * @param exception The exception
     */
    private void logError(String message, Exception exception) {
        System.err.println("[ERROR] ImportAssetAction: " + message);
        if (exception != null) {
            exception.printStackTrace();
        }
    }

    // ============== Configuration Methods ==============

    /**
     * Sets whether multi-file selection is allowed.
     *
     * @param allow true to allow selecting multiple files
     */
    public void setAllowMultiSelect(boolean allow) {
        this.allowMultiSelect = allow;
    }

    /**
     * Checks if multi-file selection is allowed.
     *
     * @return true if multi-select is allowed
     */
    public boolean isAllowMultiSelect() {
        return allowMultiSelect;
    }

    /**
     * Sets the target asset type for filtering.
     *
     * @param assetType The asset type to filter for, or null for all
     */
    public void setTargetAssetType(AssetType assetType) {
        this.targetAssetType = assetType;
    }

    /**
     * Gets the target asset type.
     *
     * @return The target asset type, or null for all types
     */
    public AssetType getTargetAssetType() {
        return targetAssetType;
    }

    /**
     * Sets the destination path within the asset directory.
     *
     * @param path The destination path, or null for root
     */
    public void setDestinationPath(String path) {
        this.destinationPath = path;
    }

    /**
     * Gets the destination path.
     *
     * @return The destination path, or null for root
     */
    public String getDestinationPath() {
        return destinationPath;
    }

    // ============== Inner Classes ==============

    /**
     * Enumeration of supported asset types.
     */
    public enum AssetType {
        /** Image assets (textures, sprites) */
        IMAGE,
        /** 3D model assets */
        MODEL,
        /** Audio assets */
        AUDIO,
        /** Font assets */
        FONT
    }
}
