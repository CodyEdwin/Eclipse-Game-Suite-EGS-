/*
 * Eclipse Game Suite (EGS) - Editor Interfaces
 * 
 * Defines the contract for editor implementations.
 */
package com.egs.core.api.editors;

/**
 * Base interface for all EGS editors.
 * 
 * <p>This interface provides common functionality for all editor parts
 * in the Eclipse Game Suite. All editor implementations should extend
 * from the Eclipse EditorPart class and implement this interface.</p>
 * 
 * @author Eclipse Game Suite Development Team
 * @version 3.0.0
 * @since 1.0.0
 */
public interface IEGSEditor {
    
    /**
     * Returns the unique editor ID.
     * 
     * @return Editor identifier matching plugin.xml extension
     */
    String getEditorId();
    
    /**
     * Returns whether the editor has unsaved changes.
     * 
     * @return true if dirty
     */
    boolean isDirty();
    
    /**
     * Called when the editor is created.
     * 
     * <p>Perform one-time initialization here.</p>
     */
    void onCreate();
    
    /**
     * Called when the editor is being disposed.
     */
    void onDispose();
    
    /**
     * Called when the editor input changes.
     * 
     * @param oldInput The previous input
     * @param newInput The new input
     */
    void onInputChanged(Object oldInput, Object newInput);
    
    /**
     * Saves the editor contents.
     * 
     * @param overwrite true to overwrite existing file
     */
    void doSave(boolean overwrite);
    
    /**
     * Saves the editor contents to a specific location.
     * 
     * @param path Path to save to
     */
    void doSaveAs(String path);
    
    /**
     * Reverts to the last saved state.
     */
    void doRevert();
    
    /**
     * Undoes the last edit operation.
     */
    void undo();
    
    /**
     * Redoes the last undone operation.
     */
    void redo();
    
    /**
     * Returns whether undo is available.
     * 
     * @return true if undo is possible
     */
    boolean canUndo();
    
    /**
     * Returns whether redo is available.
     * 
     * @return true if redo is possible
     */
    boolean canRedo();
    
    /**
     * Cuts the current selection to the clipboard.
     */
    void cut();
    
    /**
     * Copies the current selection to the clipboard.
     */
    void copy();
    
    /**
     * Pastes from the clipboard.
     */
    void paste();
    
    /**
     * Selects all content.
     */
    void selectAll();
    
    /**
     * Deselects all content.
     */
    void deselectAll();
    
    /**
     * Finds text or content.
     * 
     * @param searchString String to find
     * @param replaceString String to replace with (null for find only)
     * @param options Search options
     * @return true if found/replaced
     */
    boolean findReplace(String searchString, String replaceString, FindReplaceOptions options);
    
    /**
     * Search options for find/replace.
     */
    interface FindReplaceOptions {
        boolean matchCase();
        boolean matchWholeWord();
        boolean searchBackwards();
        boolean wrapSearch();
        boolean useRegularExpressions();
    }
}

/**
 * Interface for the Scene Editor.
 * 
 * <p>The Scene Editor provides a visual interface for editing scene
 * contents, entity properties, and component configurations.</p>
 * 
 * @author Eclipse Game Suite Development Team
 * @version 3.0.0
 * @since 1.0.0
 */
public interface SceneEditor extends IEGSEditor {
    
    /**
     * Returns the scene being edited.
     * 
     * @return Scene instance
     */
    Object getScene();
    
    /**
     * Sets the scene to edit.
     * 
     * @param sceneId ID of the scene to edit
     */
    void setScene(String sceneId);
    
    /**
     * Creates a new entity at the specified location.
     * 
     * @param x X position
     * @param y Y position
     * @param z Z position
     * @param entityType Type of entity to create
     * @return ID of the created entity
     */
    long createEntityAt(float x, float y, float z, String entityType);
    
    /**
     * Deletes the selected entities.
     */
    void deleteSelected();
    
    /**
     * Duplicates the selected entities.
     */
    void duplicateSelected();
    
    /**
     * Groups selected entities under a new parent.
     * 
     * @param groupName Name for the group entity
     */
    void groupSelected(String groupName);
    
    /**
     * Ungroups selected entities.
     */
    void ungroupSelected();
    
    /**
     * Aligns selected entities.
     * 
     * @param alignment Alignment type
     * @param axis Axis to align on
     */
    void alignSelection(AlignmentType alignment, Axis axis);
    
    /**
     * Distributes selected entities evenly.
     * 
     * @param distribution Distribution type
     * @param axis Axis to distribute on
     */
    void distributeSelection(DistributionType distribution, Axis axis);
    
    /**
     * Snaps selected entities to grid.
     * 
     * @param gridSize Grid size
     */
    void snapToGrid(float gridSize);
    
    /**
     * Opens the component browser for adding components.
     */
    void showComponentBrowser();
    
    /**
     * Alignment types.
     */
    enum AlignmentType {
        MIN,
        CENTER,
        MAX
    }
    
    /**
     * Distribution types.
     */
    enum DistributionType {
        SPACING,
        POSITION,
        BOUNDS
    }
    
    /**
     * Coordinate axes.
     */
    enum Axis {
        X,
        Y,
        Z,
        ALL
    }
}

/**
 * Interface for the Material Editor.
 * 
 * <p>The Material Editor provides a visual interface for creating and
 * editing material properties, textures, and shader parameters.</p>
 * 
 * @author Eclipse Game Suite Development Team
 * @version 3.0.0
 * @since 1.0.0
 */
public interface MaterialEditor extends IEGSEditor {
    
    /**
     * Returns the material being edited.
     * 
     * @return Material instance
     */
    Object getMaterial();
    
    /**
     * Sets the material to edit.
     * 
     * @param materialPath Path to the material
     */
    void setMaterial(String materialPath);
    
    /**
     * Creates a new material based on a template.
     * 
     * @param templateName Name of the template
     * @param materialName Name for the new material
     * @return Path to the created material
     */
    String createFromTemplate(String templateName, String materialName);
    
    /**
     * Imports a texture into the material.
     * 
     * @param texturePath Path to the texture
     * @param slotName Name of the texture slot
     */
    void importTexture(String texturePath, String slotName);
    
    /**
     * Removes a texture from a slot.
     * 
     * @param slotName Name of the texture slot
     */
    void removeTexture(String slotName);
    
    /**
     * Sets a shader parameter value.
     * 
     * @param paramName Parameter name
     * @param value Value to set
     */
    void setParameter(String paramName, Object value);
    
    /**
     * Compiles the material shader.
     * 
     * @return true if compilation successful
     */
    boolean compileMaterial();
    
    /**
     * Gets the last compile error.
     * 
     * @return Error message or null
     */
    String getCompileError();
    
    /**
     * Previews the material on a shape.
     * 
     * @param shapeType Shape type for preview
     */
    void previewOnShape(PreviewShape shapeType);
    
    /**
     * Preview shapes for material editor.
     */
    enum PreviewShape {
        PLANE,
        SPHERE,
        CUBE,
        CAPSULE,
        CYLINDER,
        TORUS,
        TEAPOT
    }
}
