/*
 * Eclipse Game Suite (EGS) - Game Editor Perspective
 * 
 * Default perspective for the Game Editor.
 * This class defines the layout and behavior of the main development environment.
 */
package com.egs.ui.app.perspectives;

import org.eclipse.ui.IPageLayout;
import org.eclipse.ui.IPerspectiveFactory;
import org.eclipse.ui.IViewPart;
import org.eclipse.ui.IWorkbenchPage;
import org.eclipse.ui.PartInitException;
import org.eclipse.ui.PlatformUI;

/**
 * Perspective factory for the Game Editor.
 * 
 * <p>This class defines the default layout of views and editors for the
 * main EGS development environment. Users can customize and save their
 * own perspectives based on this definition.</p>
 * 
 * <p>Default Layout:</p>
 * <ul>
 *   <li>Left: Asset Browser (top), Scene Hierarchy (bottom)</li>
 *   <li>Center: Scene Editor (main area)</li>
 *   <li>Right: Properties View</li>
 *   <li>Bottom: Console (left), Profiler (right)</li>
 * </ul>
 * 
 * @author Eclipse Game Suite Development Team
 * @version 3.0.0
 * @since 1.0.0
 */
public class GameEditorPerspective implements IPerspectiveFactory {
    
    /** Perspective ID */
    public static final String PERSPECTIVE_ID = "com.egs.ui.perspectives.gameEditor";
    
    /** View IDs */
    private static final String ASSETS_VIEW_ID = "com.egs.ui.views.assets";
    private static final String HIERARCHY_VIEW_ID = "com.egs.ui.views.hierarchy";
    private static final String PROPERTIES_VIEW_ID = "com.egs.ui.views.properties";
    private static final String PREVIEW_VIEW_ID = "com.egs.ui.views.preview";
    private static final String CONSOLE_VIEW_ID = "com.egs.ui.views.console";
    private static final String PROFILER_VIEW_ID = "com.egs.ui.views.profiler";
    
    /** Editor area ratio */
    private static final float EDITOR_AREA_RATIO = 0.7f;
    
    /**
     * Creates the perspective layout.
     * 
     * @param layout The page layout to configure
     */
    @Override
    public void createInitialLayout(IPageLayout layout) {
        // Get editor area
        String editorArea = layout.getEditorArea();
        
        // Set fixed perspective
        layout.setFixed(false);
        
        // Set initial editor size
        layout.setEditorAreaVisible(true);
        layout.setShellBounds(100, 100, 1280, 800);
        
        // Add left folder (Assets and Hierarchy)
        String leftFolder = layout.createFolder(
            "com.egs.left.folder",
            IPageLayout.LEFT,
            0.2f,
            editorArea
        );
        leftFolder.addView(ASSETS_VIEW_ID);
        leftFolder.addView(HIERARCHY_VIEW_ID);
        leftFolder.addPlaceholder(PREVIEW_VIEW_ID);
        
        // Add right folder (Properties)
        String rightFolder = layout.createFolder(
            "com.egs.right.folder",
            IPageLayout.RIGHT,
            0.25f,
            editorArea
        );
        rightFolder.addView(PROPERTIES_VIEW_ID);
        rightFolder.addPlaceholder("org.eclipse.ui.views.PropertySheet");
        
        // Add bottom folder (Console and Profiler)
        String bottomFolder = layout.createFolder(
            "com.egs.bottom.folder",
            IPageLayout.BOTTOM,
            0.2f,
            editorArea
        );
        bottomFolder.addView(CONSOLE_VIEW_ID);
        bottomFolder.addView(PROFILER_VIEW_ID);
        
        // Add perspective shortcut
        layout.addPerspectiveShortcut(PERSPECTIVE_ID);
        
        // Add view shortcuts
        layout.addShowViewShortcut(ASSETS_VIEW_ID);
        layout.addShowViewShortcut(HIERARCHY_VIEW_ID);
        layout.addShowViewShortcut(PROPERTIES_VIEW_ID);
        layout.addShowViewShortcut(PREVIEW_VIEW_ID);
        layout.addShowViewShortcut(CONSOLE_VIEW_ID);
        layout.addShowViewShortcut(PROFILER_VIEW_ID);
        
        // Add new wizard shortcuts
        layout.addNewWizardShortcut("com.egs.ui.wizards.newProject");
        layout.addNewWizardShortcut("com.egs.ui.wizards.newScene");
        layout.addNewWizardShortcut("com.egs.ui.wizards.newMaterial");
        
        // Add editor shortcuts
        layout.addEditorPerspectiveShortcut("com.egs.ui.editors.scene");
        layout.addEditorPerspectiveShortcut("com.egs.ui.editors.material");
        layout.addEditorPerspectiveShortcut("com.egs.ui.editors.script");
        
        // Configure navigation history
        layout.setHistorySize(8);
        
        // Configure show in
        layout.addShowInPart(ASSETS_VIEW_ID);
        layout.addShowInPart(HIERARCHY_VIEW_ID);
        
        // Register layouts
        registerLayouts();
    }
    
    /**
     * Registers additional layouts.
     */
    private void registerLayouts() {
        // Additional layout configuration can be added here
    }
    
    /**
     * Opens the Game Editor perspective.
     * 
     * @return true if perspective was opened
     */
    public static boolean openPerspective() {
        try {
            IWorkbenchPage page = PlatformUI.getWorkbench()
                .getActiveWorkbenchWindow()
                .getActivePage();
            
            if (page != null) {
                page.openPerspective(PERSPECTIVE_ID, null);
                return true;
            }
        } catch (PartInitException e) {
            org.slf4j.LoggerFactory.getLogger(GameEditorPerspective.class)
                .error("Failed to open perspective", e);
        }
        return false;
    }
    
    /**
     * Resets the perspective to default layout.
     * 
     * @return true if reset was successful
     */
    public static boolean resetPerspective() {
        try {
            IWorkbenchPage page = PlatformUI.getWorkbench()
                .getActiveWorkbenchWindow()
                .getActivePage();
            
            if (page != null) {
                page.resetPerspective();
                return true;
            }
        } catch (Exception e) {
            org.slf4j.LoggerFactory.getLogger(GameEditorPerspective.class)
                .error("Failed to reset perspective", e);
        }
        return false;
    }
    
    /**
     * Saves the current perspective layout.
     * 
     * @param name Name for the saved perspective
     */
    public static void savePerspective(String name) {
        // Would save current layout as a new perspective
    }
}
