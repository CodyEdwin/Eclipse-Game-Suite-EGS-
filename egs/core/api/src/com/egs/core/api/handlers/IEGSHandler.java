/*
 * Eclipse Game Suite (EGS) - Handler Interfaces
 * 
 * Defines the contract for command handler implementations.
 */
package com.egs.core.api.handlers;

/**
 * Base interface for all EGS command handlers.
 * 
 * <p>This interface provides common functionality for all command handlers
 * in the Eclipse Game Suite. Handlers are executed in response to menu
 * selections, toolbar clicks, and keyboard shortcuts.</p>
 * 
 * @author Eclipse Game Suite Development Team
 * @version 3.0.0
 * @since 1.0.0
 */
public interface IEGSHandler {
    
    /**
     * Executes the handler logic.
     * 
     * <p>This method is called when the associated command is invoked.
     * All handler logic should be contained within this method.</p>
     * 
     * @param executionContext Context containing execution details
     */
    void execute(HandlerExecutionContext executionContext);
    
    /**
     * Checks whether the handler can be executed.
     * 
     * <p>This method is called to determine if the handler should be
     * enabled in the UI. It should perform lightweight checks only.</p>
     * 
     * @param evaluationContext Context for evaluation
     * @return true if the handler can be executed
     */
    boolean isEnabled(HandlerEvaluationContext evaluationContext);
    
    /**
     * Checks whether the handler should be visible.
     * 
     * <p>This method determines if the handler should appear in menus
     * and toolbars based on the current context.</p>
     * 
     * @param evaluationContext Context for evaluation
     * @return true if the handler should be visible
     */
    default boolean isVisible(HandlerEvaluationContext evaluationContext) {
        return true;
    }
    
    /**
     * Called when the handler is about to be disposed.
     */
    default void dispose() {}
    
    /**
     * Context for handler execution.
     */
    interface HandlerExecutionContext {
        /**
         * Returns the current selection.
         * 
         * @return Current selection or null
         */
        Object getSelection();
        
        /**
         * Returns a named property.
         * 
         * @param name Property name
         * @return Property value or null
         */
        Object getProperty(String name);
        
        /**
         * Returns the active part.
         * 
         * @return Active workbench part or null
         */
        Object getActivePart();
        
        /**
         * Returns the active editor.
         * 
         * @return Active editor or null
         */
        Object getActiveEditor();
        
        /**
         * Returns parameters passed to the handler.
         * 
         * @return Parameters map
         */
        java.util.Map<String, Object> getParameters();
        
        /**
         * Returns a parameter value.
         * 
         * @param name Parameter name
         * @return Parameter value or null
         */
        default Object getParameter(String name) {
            return getParameters().get(name);
        }
        
        /**
         * Returns a string parameter.
         * 
         * @param name Parameter name
         * @return Parameter value or null
         */
        default String getStringParameter(String name) {
            Object value = getParameter(name);
            return value != null ? value.toString() : null;
        }
        
        /**
         * Returns whether this is a parameterized invocation.
         * 
         * @return true if parameters were provided
         */
        default boolean hasParameters() {
            return !getParameters().isEmpty();
        }
    }
    
    /**
     * Context for handler evaluation.
     */
    interface HandlerEvaluationContext {
        /**
         * Returns the current selection.
         * 
         * @return Current selection or null
         */
        Object getSelection();
        
        /**
         * Returns the active part.
         * 
         * @return Active workbench part or null
         */
        Object getActivePart();
        
        /**
         * Returns the active editor.
         * 
         * @return Active editor or null
         */
        Object getActiveEditor();
        
        /**
         * Returns the current active perspective ID.
         * 
         * @return Perspective ID or null
         */
        String getActivePerspectiveId();
        
        /**
         * Returns a named variable value.
         * 
         * @param name Variable name
         * @return Variable value or null
         */
        Object getVariable(String name);
    }
}

/**
 * Handler for creating new game projects.
 * 
 * <p>This handler is invoked when the user selects File > New > Game Project.
 * It opens the project wizard and creates a new game project structure.</p>
 * 
 * @author Eclipse Game Suite Development Team
 * @version 3.0.0
 * @since 1.0.0
 */
public interface NewProjectHandler extends IEGSHandler {
    
    /**
     * Opens the new project wizard.
     * 
     * @param context Execution context
     * @return Project path if created, null if cancelled
     */
    String openWizard(HandlerExecutionContext context);
    
    /**
     * Creates the project structure.
     * 
     * @param projectName Name of the project
     * @param location Path to create the project
     * @param template Template to use
     * @param settings Project settings
     * @return Project path if successful
     */
    String createProject(String projectName, String location, 
                         ProjectTemplate template, ProjectSettings settings);
    
    /**
     * Project templates available for new projects.
     */
    enum ProjectTemplate {
        EMPTY("Empty Project"),
        BLANK_2D("Blank 2D Game"),
        BLANK_3D("Blank 3D Game"),
        PLATFORMER("Platformer Template"),
        TOP_DOWN("Top-Down Template"),
        FIRST_PERSON("First Person Template"),
        PUZZLE("Puzzle Game Template"),
        RTS("RTS Template");
        
        private final String displayName;
        
        ProjectTemplate(String displayName) {
            this.displayName = displayName;
        }
        
        public String getDisplayName() {
            return displayName;
        }
    }
    
    /**
     * Project settings for new projects.
     */
    interface ProjectSettings {
        String getGameTitle();
        String getVersion();
        String getCompanyName();
        String getDescription();
        String getIconPath();
        String getMainScene();
        int getWidth();
        int getHeight();
        boolean getFullscreen();
        String getTargetPlatform();
        String getPhysicsEngine();
        String getGraphicsAPI();
    }
}

/**
 * Handler for saving the current work.
 * 
 * <p>This handler is invoked when the user selects File > Save or presses
 * Ctrl+S. It saves the current editor or project state.</p>
 * 
 * @author Eclipse Game Suite Development Team
 * @version 3.0.0
 * @since 1.0.0
 */
public interface SaveHandler extends IEGSHandler {
    
    /**
     * Saves the current editor.
     * 
     * @param context Execution context
     * @return true if save was successful
     */
    boolean saveEditor(HandlerExecutionContext context);
    
    /**
     * Saves the active project.
     * 
     * @param context Execution context
     * @return true if save was successful
     */
    boolean saveProject(HandlerExecutionContext context);
    
    /**
     * Saves all modified editors.
     * 
     * @param context Execution context
     * @return Number of editors saved
     */
    int saveAll(HandlerExecutionContext context);
    
    /**
     * Shows the save-as dialog for the active editor.
     * 
     * @param context Execution context
     * @return true if save-as was performed
     */
    boolean saveAs(HandlerExecutionContext context);
    
    /**
     * Returns whether any editors have unsaved changes.
     * 
     * @return true if any editor is dirty
     */
    boolean hasUnsavedChanges();
    
    /**
     * Returns the list of unsaved editors.
     * 
     * @return List of dirty editor paths
     */
    java.util.List<String> getUnsavedEditors();
}

/**
 * Handler for undo operations.
 * 
 * @author Eclipse Game Suite Development Team
 * @version 3.0.0
 * @since 1.0.0
 */
public interface UndoHandler extends IEGSHandler {
    
    /**
     * Performs undo on the active editor.
     * 
     * @param context Execution context
     * @return true if undo was performed
     */
    boolean undo(HandlerExecutionContext context);
    
    /**
     * Returns the name of the next undo action.
     * 
     * @return Action name or null if nothing to undo
     */
    String getUndoName();
}

/**
 * Handler for redo operations.
 * 
 * @author Eclipse Game Suite Development Team
 * @version 3.0.0
 * @since 1.0.0
 */
public interface RedoHandler extends IEGSHandler {
    
    /**
     * Performs redo on the active editor.
     * 
     * @param context Execution context
     * @return true if redo was performed
     */
    boolean redo(HandlerExecutionContext context);
    
    /**
     * Returns the name of the next redo action.
     * 
     * @return Action name or null if nothing to redo
     */
    String getRedoName();
}

/**
 * Handler for running the game.
 * 
 * @author Eclipse Game Suite Development Team
 * @version 3.0.0
 * @since 1.0.0
 */
public interface RunGameHandler extends IEGSHandler {
    
    /**
     * Launches the game in play mode.
     * 
     * @param context Execution context
     * @return true if launch was successful
     */
    boolean launch(HandlerExecutionContext context);
    
    /**
     * Stops the running game.
     * 
     * @param context Execution context
     */
    void stop(HandlerExecutionContext context);
    
    /**
     * Pauses the running game.
     * 
     * @param context Execution context
     */
    void pause(HandlerExecutionContext context);
    
    /**
     * Resumes a paused game.
     * 
     * @param context Execution context
     */
    void resume(HandlerExecutionContext context);
    
    /**
     * Steps the game forward by one frame.
     * 
     * @param context Execution context
     */
    void stepFrame(HandlerExecutionContext context);
}
