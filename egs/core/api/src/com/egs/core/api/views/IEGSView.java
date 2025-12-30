/*
 * Eclipse Game Suite (EGS) - UI View Interfaces
 * 
 * Defines the contract for editor view implementations.
 */
package com.egs.core.api.views;

/**
 * Base interface for all EGS views.
 * 
 * <p>This interface provides common functionality for all editor views
 * in the Eclipse Game Suite. All view implementations should extend
 * from the Eclipse ViewPart class and implement this interface.</p>
 * 
 * @author Eclipse Game Suite Development Team
 * @version 3.0.0
 * @since 1.0.0
 */
public interface IEGSView {
    
    /**
     * Returns the unique view ID.
     * 
     * @return View identifier matching plugin.xml extension
     */
    String getViewId();
    
    /**
     * Called when the view is created.
     * 
     * <p>Perform one-time initialization here including control creation,
     * service registration, and event listener setup.</p>
     */
    void onCreate();
    
    /**
     * Called when the view is being disposed.
     * 
     * <p>Release resources, unregister listeners, and save state.</p>
     */
    void onDispose();
    
    /**
     * Called when the view receives focus.
     */
    void onFocus();
    
    /**
     * Called when the view loses focus.
     */
    void onBlur();
    
    /**
     * Called when the active selection changes.
     * 
     * @param selection The new selection
     */
    void onSelectionChanged(Object selection);
    
    /**
     * Called when the workbench part input changes.
     * 
     * @param input The new input
     */
    void onInputChanged(Object input);
    
    /**
     * Refreshes the view contents.
     */
    void refresh();
    
    /**
     * Saves the view state.
     */
    void saveState();
    
    /**
     * Restores the view state.
     * 
     * @param state Previously saved state
     */
    void restoreState(Object state);
}

/**
 * Interface for the Scene Hierarchy view.
 * 
 * <p>The Scene Hierarchy view displays the entity hierarchy of the active
 * scene in a tree structure. Users can select, rename, and reorganize
 * entities through this view.</p>
 * 
 * @author Eclipse Game Suite Development Team
 * @version 3.0.0
 * @since 1.0.0
 */
public interface SceneHierarchyView extends IEGSView {
    
    /**
     * Returns the tree control for external access.
     * 
     * @return Tree widget
     */
    Object getTreeControl();
    
    /**
     * Selects an entity in the hierarchy.
     * 
     * @param entityId ID of the entity to select
     */
    void selectEntity(long entityId);
    
    /**
     * Expands an entity to show its children.
     * 
     * @param entityId ID of the entity to expand
     */
    void expandEntity(long entityId);
    
    /**
     * Collapses an entity to hide its children.
     * 
     * @param entityId ID of the entity to collapse
     */
    void collapseEntity(long entityId);
    
    /**
     * Refreshes a specific entity and its children.
     * 
     * @param entityId ID of the entity to refresh
     */
    void refreshEntity(long entityId);
    
    /**
     * Scrolls to make an entity visible.
     * 
     * @param entityId ID of the entity to reveal
     */
    void scrollToEntity(long entityId);
}

/**
 * Interface for the Properties view.
 * 
 * <p>The Properties view displays and allows editing of component properties
 * for the currently selected entity. It provides property editors appropriate
 * for each data type.</p>
 * 
 * @author Eclipse Game Suite Development Team
 * @version 3.0.0
 * @since 1.0.0
 */
public interface PropertiesView extends IEGSView {
    
    /**
     * Sets the entity whose properties are being edited.
     * 
     * @param entityId ID of the entity
     */
    void setEntity(long entityId);
    
    /**
     * Clears the property display.
     */
    void clear();
    
    /**
     * Forces a refresh of all property values.
     */
    void refreshValues();
    
    /**
     * Returns the currently edited property name.
     * 
     * @return Property name or null if no selection
     */
    String getSelectedProperty();
    
    /**
     * Checks if a property is being edited.
     * 
     * @param propertyName Name of the property
     * @return true if being edited
     */
    boolean isPropertyEditing(String propertyName);
    
    /**
     * Begins inline editing of a property.
     * 
     * @param propertyName Name of the property
     */
    void beginEditing(String propertyName);
    
    /**
     * Ends the current editing session.
     * 
     * @param applyChanges true to apply changes, false to cancel
     */
    void endEditing(boolean applyChanges);
}

/**
 * Interface for the Asset Browser view.
 * 
 * <p>The Asset Browser view displays the project asset hierarchy and
 * provides quick access to import, organize, and preview assets.</p>
 * 
 * @author Eclipse Game Suite Development Team
 * @version 3.0.0
 * @since 1.0.0
 */
public interface AssetBrowserView extends IEGSView {
    
    /**
     * Sets the root folder to display.
     * 
     * @param path Path to the root folder
     */
    void setRootPath(String path);
    
    /**
     * Navigates to a specific path.
     * 
     * @param path Path to navigate to
     */
    void navigateTo(String path);
    
    /**
     * Navigates up one folder level.
     */
    void navigateUp();
    
    /**
     * Refreshes the asset list.
     */
    void refreshAssets();
    
    /**
     * Selects an asset in the browser.
     * 
     * @param assetPath Path of the asset to select
     */
    void selectAsset(String assetPath);
    
    /**
     * Previews an asset in the thumbnail pane.
     * 
     * @param assetPath Path of the asset to preview
     */
    void previewAsset(String assetPath);
    
    /**
     * Imports a new asset.
     * 
     * @param sourcePath Path to the source file
     * @param destPath Destination path in the project
     */
    void importAsset(String sourcePath, String destPath);
    
    /**
     * Deletes an asset.
     * 
     * @param assetPath Path of the asset to delete
     */
    void deleteAsset(String assetPath);
    
    /**
     * Renames an asset.
     * 
     * @param assetPath Current path
     * @param newName New name (without path)
     */
    void renameAsset(String assetPath, String newName);
    
    /**
     * Creates a new folder.
     * 
     * @param parentPath Parent folder path
     * @param folderName Name of the new folder
     */
    void createFolder(String parentPath, String folderName);
}

/**
 * Interface for the Scene Preview view.
 * 
 * <p>The Scene Preview view provides a real-time preview of the active
 * scene with full rendering capabilities. It supports navigation,
 * gizmos, and various editing modes.</p>
 * 
 * @author Eclipse Game Suite Development Team
 * @version 3.0.0
 * @since 1.0.0
 */
public interface ScenePreviewView extends IEGSView {
    
    /**
     * Sets the navigation mode for the preview.
     * 
     * @param mode Navigation mode
     */
    void setNavigationMode(NavigationMode mode);
    
    /**
     * Sets the gizmo mode for entity manipulation.
     * 
     * @param mode Gizmo mode
     */
    void setGizmoMode(GizmoMode mode);
    
    /**
     * Sets the gizmo space (world or local).
     * 
     * @param space Gizmo space
     */
    void setGizmoSpace(GizmoSpace space);
    
    /**
     * Focuses the camera on an entity.
     * 
     * @param entityId ID of the entity to focus on
     */
    void focusOnEntity(long entityId);
    
    /**
     * Resets the camera to the default position.
     */
    void resetCamera();
    
    /**
     * Saves a camera position as a bookmark.
     * 
     * @param name Bookmark name
     * @param index Index to save at (-1 for next available)
     */
    void saveCameraBookmark(String name, int index);
    
    /**
     * Moves the camera to a bookmarked position.
     * 
     * @param index Bookmark index
     */
    void useCameraBookmark(int index);
    
    /**
     * Takes a screenshot of the preview.
     * 
     * @param savePath Path to save the screenshot
     */
    void takeScreenshot(String savePath);
    
    /**
     * Toggles visibility of grid.
     * 
     * @param visible true to show grid
     */
    void setGridVisible(boolean visible);
    
    /**
     * Toggles visibility of axes.
     * 
     * @param visible true to show axes
     */
    void setAxesVisible(boolean visible);
    
    /**
     * Toggles bounded selection box.
     * 
     * @param visible true to show selection box
     */
    void setSelectionBoxVisible(boolean visible);
    
    /**
     * Sets the viewport render mode.
     * 
     * @param mode Render mode
     */
    void setRenderMode(RenderMode mode);
    
    /**
     * Navigation modes for the preview.
     */
    enum NavigationMode {
        ORBIT,
        PAN,
        ZOOM,
        FIRST_PERSON,
        FREE_CAMERA
    }
    
    /**
     * Gizmo modes for entity manipulation.
     */
    enum GizmoMode {
        NONE,
        TRANSLATE,
        ROTATE,
        SCALE,
        UNIVERSAL
    }
    
    /**
     * Gizmo coordinate spaces.
     */
    enum GizmoSpace {
        WORLD,
        LOCAL
    }
    
    /**
     * Viewport render modes.
     */
    enum RenderMode {
        LIT,
        UNLIT,
        WIREFRAME,
        WIREFRAME_OVERLAY,
        ALBEDO,
        NORMAL,
        METALLIC,
        ROUGHNESS,
        AO,
        DEPTH,
        SEGMENTATION
    }
}
