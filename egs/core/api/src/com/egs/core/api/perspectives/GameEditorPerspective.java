/*
 * Eclipse Game Suite (EGS) - Perspective and Contribution Interfaces
 * 
 * Defines the contract for editor perspectives and workbench contributions.
 */
package com.egs.core.api.perspectives;

/**
 * Interface for the Game Editor perspective.
 * 
 * <p>The Game Editor perspective defines the default layout for the EGS
 * development environment, including the arrangement of views, editors,
 * and toolbars. Users can customize and save their own perspectives
 * based on this definition.</p>
 * 
 * <p>Default Layout:</p>
 * <ul>
 *   <li>Left: Asset Browser, Scene Hierarchy</li>
 *   <li>Center: Scene Editor, Material Editor</li>
 *   <li>Right: Properties View</li>
 *   <li>Bottom: Console, Animation Timeline, Profiler</li>
 * </ul>
 * 
 * @author Eclipse Game Suite Development Team
 * @version 3.0.0
 * @since 1.0.0
 */
public interface GameEditorPerspective {
    
    /**
     * Returns the unique perspective ID.
     * 
     * @return Perspective identifier
     */
    String getPerspectiveId();
    
    /**
     * Returns the display name for the perspective.
     * 
     * @return Display name
     */
    String getDisplayName();
    
    /**
     * Returns the path to the perspective icon.
     * 
     * @return Icon path or null for default
     */
    default String getIconPath() {
        return null;
    }
    
    /**
     * Returns the default layout definition.
     * 
     * @return Perspective layout
     */
    PerspectiveLayout getDefaultLayout();
    
    /**
     * Called when the perspective is created.
     * 
     * @param layout The perspective layout
     */
    default void onCreate(PerspectiveLayout layout) {}
    
    /**
     * Called when the perspective is reset to defaults.
     */
    default void onReset() {}
    
    /**
     * Called when the perspective is being saved.
     * 
     * @param layout The perspective layout to save
     */
    default void onSave(PerspectiveLayout layout) {}
    
    /**
     * Perspective layout definition.
     */
    interface PerspectiveLayout {
        /**
         * Returns the folder definitions.
         * 
         * @return List of folder definitions
         */
        java.util.List<FolderDefinition> getFolders();
        
        /**
         * Returns the fast view definitions.
         * 
         * @return List of fast view definitions
         */
        java.util.List<FastViewDefinition> getFastViews();
        
        /**
         * Returns the editor area ratio.
         * 
         * @return Editor area ratio (0.0 to 1.0)
         */
        float getEditorAreaRatio();
        
        /**
         * Returns whether this is the default perspective.
         * 
         * @return true if default
         */
        boolean isDefault();
    }
    
    /**
     * Folder definition for view arrangement.
     */
    interface FolderDefinition {
        /**
         * Returns the folder ID.
         * 
         * @return Folder ID
         */
        String getId();
        
        /**
         * Returns the folder ratio.
         * 
         * @return Ratio value
         */
        float getRatio();
        
        /**
         * Returns the views in this folder.
         * 
         * @return List of view references
         */
        java.util.List<ViewReference> getViews();
        
        /**
         * Returns the region (TOP, LEFT, RIGHT, BOTTOM).
         * 
         * @return Region enumeration
         */
        Region getRegion();
        
        /**
         * Returns whether this is the editor area.
         * 
         * @return true if editor area
         */
        boolean isEditorArea();
    }
    
    /**
     * View reference within a folder.
     */
    interface ViewReference {
        /**
         * Returns the view ID.
         * 
         * @return View ID
         */
        String getViewId();
        
        /**
         * Returns the view title.
         * 
         * @return View title
         */
        String getTitle();
        
        /**
         * Returns the weight for stacking order.
         * 
         * @return Weight value
         */
        int getWeight();
        
        /**
         * Returns whether this is the active view.
         * 
         * @return true if active
         */
        boolean isActive();
    }
    
    /**
     * Fast view definition for quick access.
     */
    interface FastViewDefinition {
        /**
         * Returns the view ID.
         * 
         * @return View ID
         */
        String getViewId();
        
        /**
         * Returns the fast view handler.
         * 
         * @return Handler class name
         */
        String getHandler();
    }
    
    /**
     * Perspective regions.
     */
    enum Region {
        LEFT,
        RIGHT,
        TOP,
        BOTTOM,
        EDITOR
    }
    
    /**
     * Creates a new perspective layout.
     * 
     * @return Layout builder
     */
    static LayoutBuilder builder() {
        return new LayoutBuilder();
    }
    
    /**
     * Builder for perspective layouts.
     */
    class LayoutBuilder {
        private final java.util.List<FolderDefinition> folders = new java.util.ArrayList<>();
        private final java.util.List<FastViewDefinition> fastViews = new java.util.ArrayList<>();
        private float editorAreaRatio = 0.8f;
        private boolean isDefault = false;
        
        public LayoutBuilder folder(FolderDefinition folder) {
            folders.add(folder);
            return this;
        }
        
        public LayoutBuilder fastView(FastViewDefinition fastView) {
            fastViews.add(fastView);
            return this;
        }
        
        public LayoutBuilder editorAreaRatio(float ratio) {
            this.editorAreaRatio = ratio;
            return this;
        }
        
        public LayoutBuilder defaultPerspective(boolean isDefault) {
            this.isDefault = isDefault;
            return this;
        }
        
        public PerspectiveLayout build() {
            return new PerspectiveLayout() {
                @Override
                public java.util.List<FolderDefinition> getFolders() {
                    return java.util.Collections.unmodifiableList(folders);
                }
                
                @Override
                public java.util.List<FastViewDefinition> getFastViews() {
                    return java.util.Collections.unmodifiableList(fastViews);
                }
                
                @Override
                public float getEditorAreaRatio() {
                    return editorAreaRatio;
                }
                
                @Override
                public boolean isDefault() {
                    return isDefault;
                }
            };
        }
    }
}
