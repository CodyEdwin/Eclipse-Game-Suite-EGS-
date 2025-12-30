/*
 * Eclipse Game Suite - Create Entity Action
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
import org.eclipse.ui.ISharedImages;
import org.eclipse.ui.PlatformUI;

/**
 * CreateEntityAction represents the action for creating a new entity in the scene editor.
 * This action is typically invoked from the context menu when the user right-clicks
 * in the scene view and selects "Create Entity". It provides a convenient way to add
 * new entities to the current scene at the mouse cursor position.
 *
 * <p>The action triggers a dialog or wizard that allows the user to select the entity
 * type and configure initial properties before the entity is actually created and
 * added to the scene.</p>
 *
 * <h2>Behavior</h2>
 * <ul>
 *   <li>When activated, this action opens an entity creation dialog</li>
 *   <li>The dialog displays available entity templates and types</li>
 *   <li>User can configure initial properties (name, position, etc.)</li>
 *   <li>Upon confirmation, a new entity is created at the specified location</li>
 *   <li>The newly created entity is automatically selected</li>
 * </ul>
 *
 * <h2>Integration with Scene Editor</h2>
 * <p>This action is designed to work with the SceneEditorView and provides
 * seamless integration with other editor components:</p>
 * <ul>
 *   <li>Uses the view's input handler to determine the creation position</li>
 *   <li>Notifies the scene editor listener about the new entity</li>
 *   <li>Works with the hierarchy view to show the new entity</li>
 *   <li>Coordinates with the properties view to display entity properties</li>
 * </ul>
 *
 * @author Eclipse Game Suite Development Team
 * @version 3.0.0
 * @since 1.0.0
 */
public class CreateEntityAction extends Action {

    // ============== Constants ==============

    /**
     * The action ID for programmatic identification.
     */
    public static final String ACTION_ID = "com.egs.editor.scene.actions.createEntity";

    /**
     * Default text displayed in the menu.
     */
    public static final String TEXT = "Create Entity";

    /**
     * Default tooltip description.
     */
    public static final String TOOLTIP = "Create a new entity in the scene";

    /**
     * Default accelerator key sequence.
     */
    public static final String ACCELERATOR = "Ctrl+E";

    // ============== Instance Variables ==============

    /**
     * Reference to the scene editor view.
     * Used to access scene state and perform the creation operation.
     */
    private final SceneEditorView sceneEditorView;

    /**
     * The entity type to create.
     * If null, a selection dialog will be shown.
     */
    private String preferredEntityType;

    /**
     * Flag to automatically open properties after creation.
     */
    private boolean openPropertiesOnCreate = true;

    // ============== Constructor ==============

    /**
     * Creates a new CreateEntityAction for the specified scene editor view.
     *
     * @param sceneEditorView The scene editor view to operate on
     */
    public CreateEntityAction(SceneEditorView sceneEditorView) {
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

        // Enable by default
        setEnabled(true);
    }

    /**
     * Creates an image descriptor for this action.
     *
     * @return The image descriptor, or null if unavailable
     */
    private ImageDescriptor createImageDescriptor() {
        // Try to use shared Eclipse images first
        ISharedImages sharedImages = PlatformUI.getWorkbench().getSharedImages();

        // Use the "new" image as a fallback
        ImageDescriptor descriptor = sharedImages.getImageDescriptor(ISharedImages.IMG_OBJ_ADD);
        if (descriptor != null) {
            return descriptor;
        }

        // Fallback to a custom icon if shared images are unavailable
        return null;
    }

    // ============== Action Implementation ==============

    /**
     * Executes the entity creation action.
     * This method is called when the action is activated through the menu,
     * toolbar, or keyboard shortcut.
     */
    @Override
    public void run() {
        if (!isEnabled() || sceneEditorView == null) {
            return;
        }

        try {
            // Determine creation position
            float createX = 0;
            float createY = 0;

            // Get cursor position from input handler
            if (sceneEditorView.getInputHandler() != null) {
                createX = sceneEditorView.getInputHandler().getCursorPosition().x;
                createY = sceneEditorView.getInputHandler().getCursorPosition().y;
            }

            // Create the entity
            createEntityAtPosition(createX, createY);

        } catch (Exception e) {
            handleError("Failed to create entity", e);
        }
    }

    /**
     * Creates an entity at the specified position.
     *
     * @param x The X position in scene coordinates
     * @param y The Y position in scene coordinates
     */
    private void createEntityAtPosition(float x, float y) {
        // Determine entity type
        String entityType = preferredEntityType;
        if (entityType == null) {
            // Show entity type selection dialog
            entityType = showEntityTypeDialog();
            if (entityType == null) {
                // User cancelled
                return;
            }
        }

        // Apply grid snapping if enabled
        if (sceneEditorView.isGridSnappingEnabled()) {
            float snapInterval = sceneEditorView.getGridSnapInterval();
            x = Math.round(x / snapInterval) * snapInterval;
            y = Math.round(y / snapInterval) * snapInterval;
        }

        // Create the entity
        // This would call into the IECSManager or ISceneManager
        String entityId = performEntityCreation(entityType, x, y);

        if (entityId != null) {
            onEntityCreated(entityId, entityType);
        }
    }

    /**
     * Shows the entity type selection dialog.
     *
     * @return The selected entity type, or null if cancelled
     */
    private String showEntityTypeDialog() {
        // This would open a dialog with entity templates
        // For now, return a default type
        return "EmptyEntity";
    }

    /**
     * Performs the actual entity creation.
     *
     * @param entityType The type of entity to create
     * @param x The X position
     * @param y The Y position
     * @return The ID of the created entity, or null if creation failed
     */
    private String performEntityCreation(String entityType, float x, float y) {
        // Entity creation would be delegated to the scene manager
        // Example implementation:
        // IEntity newEntity = ecsManager.createEntity();
        // newEntity.setPosition(x, y);
        // sceneManager.addEntity(newEntity);
        // return newEntity.getId();

        return "entity_" + System.currentTimeMillis();
    }

    /**
     * Called after successful entity creation.
     *
     * @param entityId The ID of the created entity
     * @param entityType The type of entity created
     */
    private void onEntityCreated(String entityId, String entityType) {
        // Notify listeners
        if (sceneEditorView.getSceneRenderer() != null) {
            // Trigger any post-creation rendering updates
        }

        // Open properties view if configured
        if (openPropertiesOnCreate) {
            openPropertiesForEntity(entityId);
        }
    }

    /**
     * Opens the properties view for the specified entity.
     *
     * @param entityId The entity to show properties for
     */
    private void openPropertiesForEntity(String entityId) {
        // This would open the properties view and select the entity
    }

    /**
     * Handles an error during action execution.
     *
     * @param message The error message
     * @param exception The exception that occurred
     */
    private void handleError(String message, Exception exception) {
        // Log the error
        System.err.println("[ERROR] CreateEntityAction: " + message);
        if (exception != null) {
            exception.printStackTrace();
        }

        // Notify user through a dialog
        // MessageDialog.openError(getShell(), "Entity Creation Error", message);
    }

    // ============== Configuration Methods ==============

    /**
     * Sets the preferred entity type for creation.
     * When set, this type will be used without showing the selection dialog.
     *
     * @param entityType The entity type to create
     */
    public void setPreferredEntityType(String entityType) {
        this.preferredEntityType = entityType;
    }

    /**
     * Gets the preferred entity type.
     *
     * @return The preferred entity type, or null if using default behavior
     */
    public String getPreferredEntityType() {
        return preferredEntityType;
    }

    /**
     * Sets whether to automatically open properties after creation.
     *
     * @param open true to open properties view after creation
     */
    public void setOpenPropertiesOnCreate(boolean open) {
        this.openPropertiesOnCreate = open;
    }

    /**
     * Checks if properties view opens after creation.
     *
     * @return true if properties view opens after creation
     */
    public boolean isOpenPropertiesOnCreate() {
        return openPropertiesOnCreate;
    }

    // ============== Action State ==============

    /**
     * Updates the enabled state of this action.
     * This method is called to refresh the action state based on current conditions.
     */
    public void updateState() {
        // The action is enabled when:
        // 1. The scene editor view is available
        // 2. The view is not disposed
        // 3. The scene is not currently playing (optional constraint)
        setEnabled(sceneEditorView != null &&
                   !sceneEditorView.isDisposed() &&
                   !sceneEditorView.isPlaying());
    }
}
