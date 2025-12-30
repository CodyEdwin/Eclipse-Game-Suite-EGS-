/*
 * Eclipse Game Suite - Scene Editor Listener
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
package com.egs.editor.scene.listeners;

import com.egs.editor.scene.SceneEditorView;

/**
 * SceneEditorListener defines the callback interface for receiving notifications
 * about scene editor events and state changes. Implementations of this interface
 * can respond to scene changes, playback state changes, and other significant
 * events occurring within the SceneEditorView.
 *
 * <p>This listener pattern allows decoupled communication between the scene editor
 * and other parts of the Eclipse Game Suite, such as the hierarchy view, properties
 * view, or external plugins that need to react to scene modifications.</p>
 *
 * <h2>Event Categories</h2>
 * <p>The listener methods are organized into several categories:</p>
 * <ul>
 *   <li><b>State Changes</b>: Notifications about playback state transitions
 *       (playing, paused, stopped)</li>
 *   <li><b>Scene Changes</b>: Notifications about scene loading, clearing, or modification</li>
 *   <li><b>Selection Changes</b>: Notifications about entity selection changes</li>
 *   <li><b>Editor Events</b>: Notifications about undo/redo, copy/paste, and other editor operations</li>
 * </ul>
 *
 * <h2>Usage Example</h2>
 * <pre>{@code
 * // Implementing the listener interface
 * public class MySceneListener implements SceneEditorListener {
 *     @Override
 *     public void onSceneStateChanged(SceneEditorView.ScenePlaybackState newState) {
 *         switch (newState) {
 *             case PLAYING:
 *                 // Scene started playing
 *                 break;
 *             case PAUSED:
 *                 // Scene was paused
 *                 break;
 *             case STOPPED:
 *                 // Scene was stopped
 *                 break;
 *         }
 *     }
 *
 *     @Override
 *     public void onSceneChanged(String scenePath) {
 *         // Handle scene change
 *     }
 * }
 *
 * // Registering the listener
 * sceneEditorView.setSceneEditorListener(myListener);
 * }</pre>
 *
 * @author Eclipse Game Suite Development Team
 * @version 3.0.0
 * @since 1.0.0
 */
public interface SceneEditorListener {

    /**
     * Called when the scene playback state changes.
     * This method is invoked whenever the scene transitions between playing,
     * paused, and stopped states.
     *
     * @param newState The new playback state
     */
    void onSceneStateChanged(SceneEditorView.ScenePlaybackState newState);

    /**
     * Called when the current scene changes.
     * This method is invoked when a new scene is loaded or the current scene
     * is cleared.
     *
     * @param scenePath The path to the new scene, or null if cleared
     */
    void onSceneChanged(String scenePath);

    /**
     * Called when the scene is saved.
     * This method is invoked after a successful scene save operation.
     *
     * @param savePath The path where the scene was saved
     */
    void onSceneSaved(String savePath);

    /**
     * Called when an entity is selected in the scene editor.
     * This method is invoked when the user selects one or more entities
     * through clicking, marquee selection, or programmatic selection.
     *
     * @param entityIds Array of selected entity IDs, or empty array if none
     */
    void onEntitySelected(String[] entityIds);

    /**
     * Called when an entity is deselected in the scene editor.
     * This method is invoked when entities are removed from the selection.
     *
     * @param entityIds Array of deselected entity IDs
     */
    void onEntityDeselected(String[] entityIds);

    /**
     * Called when the selection is cleared.
     * This method is invoked when all entities are deselected at once.
     */
    void onSelectionCleared();

    /**
     * Called when an entity is created in the scene.
     * This method is invoked when a new entity is added to the scene.
     *
     * @param entityId The ID of the newly created entity
     * @param entityType The type/class of the entity created
     */
    void onEntityCreated(String entityId, String entityType);

    /**
     * Called when an entity is deleted from the scene.
     * This method is invoked when an entity is removed from the scene.
     *
     * @param entityId The ID of the deleted entity
     */
    void onEntityDeleted(String entityId);

    /**
     * Called when an entity's transform is modified.
     * This method is invoked when an entity is moved, rotated, or scaled.
     *
     * @param entityId The ID of the modified entity
     * @param transformType The type of transform (position, rotation, scale)
     */
    void onEntityTransformed(String entityId, TransformType transformType);

    /**
     * Called when a component is added to an entity.
     * This method is invoked when a component is attached to an entity.
     *
     * @param entityId The ID of the entity
     * @param componentType The type of component added
     */
    void onComponentAdded(String entityId, String componentType);

    /**
     * Called when a component is removed from an entity.
     * This method is invoked when a component is detached from an entity.
     *
     * @param entityId The ID of the entity
     * @param componentType The type of component removed
     */
    void onComponentRemoved(String entityId, String componentType);

    /**
     * Called when an undo operation occurs.
     * This method is invoked after an undo action successfully completes.
     *
     * @param actionDescription Description of the undone action
     */
    void onUndo(String actionDescription);

    /**
     * Called when a redo operation occurs.
     * This method is invoked after a redo action successfully completes.
     *
     * @param actionDescription Description of the redone action
     */
    void onRedo(String actionDescription);

    /**
     * Called when an error occurs in the scene editor.
     * This method is invoked when an error condition is encountered
     * that may require user attention.
     *
     * @param errorType The type of error that occurred
     * @param message The error message
     * @param recoverable true if the error was handled and recovery occurred
     */
    void onError(ErrorType errorType, String message, boolean recoverable);

    /**
     * Called when the view gains focus.
     * This method is invoked when the scene editor view becomes the active view.
     */
    void onFocusGained();

    /**
     * Called when the view loses focus.
     * This method is invoked when the scene editor view is no longer the active view.
     */
    void onFocusLost();

    // ============== Inner Classes ==============

    /**
     * Enumeration of transform types for entity transformation events.
     */
    enum TransformType {
        /** Position transformation (translation) */
        POSITION,
        /** Rotation transformation */
        ROTATION,
        /** Scale transformation */
        SCALE,
        /** Uniform scale transformation */
        UNIFORM_SCALE,
        /** All transform components changed */
        ALL
    }

    /**
     * Enumeration of error types for error notification events.
     */
    enum ErrorType {
        /** General runtime error */
        RUNTIME_ERROR,
        /** Scene loading error */
        SCENE_LOAD_ERROR,
        /** Scene saving error */
        SCENE_SAVE_ERROR,
        /** Asset loading error */
        ASSET_LOAD_ERROR,
        /** Compilation error (shaders, scripts) */
        COMPILATION_ERROR,
        /** Rendering error */
        RENDERING_ERROR,
        /** Input handling error */
        INPUT_ERROR,
        /** Resource limit exceeded */
        RESOURCE_LIMIT,
        /** Unknown error */
        UNKNOWN
    }
}
