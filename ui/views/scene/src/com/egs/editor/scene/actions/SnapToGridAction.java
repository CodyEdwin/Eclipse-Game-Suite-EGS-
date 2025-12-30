/*
 * Eclipse Game Suite - Snap to Grid Action
 * Copyright (C) 2025 Eclipse Game Suite Project
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the Eclipse Public License v2.0 with Classpath Exception.
 * You can find a copy of the license at:
 * https://www.eclipse.org/org/documents/epl-v20.html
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
 * SnapToGridAction represents the action for toggling grid snapping in the scene editor.
 * This action is typically invoked from the context menu when the user right-clicks
 * in the scene view and selects "Snap to Grid". It provides a toggle control for
 * enabling or disabling the grid snapping feature during entity positioning and manipulation.
 *
 * <p>When grid snapping is enabled, entity positions are automatically adjusted to
 * align with grid lines, making it easier to create precisely aligned scenes. The
 * grid interval can be configured to suit different needs, from fine detail work
 * to coarse layout positioning.</p>
 *
 * <h2>Grid Snapping Behavior</h2>
 * <ul>
 *   <li><b>Position Snapping</b>: Entity positions are snapped to grid points during
 *       drag operations and manual position entry</li>
 *   <li><b>Multi-Axis Snapping</b>: Snapping works independently on X and Y axes</li>
 *   <li><b>Visual Feedback</b>: Selected entities show grid-aligned position indicators</li>
 *   <li><b>Override Capability</b>: Users can temporarily disable snapping with modifier keys</li>
 * </ul>
 *
 * <h2>Grid Configuration</h2>
 * <p>The grid can be configured with the following parameters:</p>
 * <ul>
 *   <li><b>Interval</b>: The distance between grid lines in scene units</li>
 *   <li><b>Visibility</b>: Whether the grid is visible in the editor</li>
 *   <li><b>Color</b>: The color of the grid lines</li>
 *   <li><b>Subdivisions</b>: Optional subdivision lines for finer visual reference</li>
 * </ul>
 *
 * @author Eclipse Game Suite Development Team
 * @version 3.0.0
 * @since 1.0.0
 */
public class SnapToGridAction extends Action {

    // ============== Constants ==============

    /**
     * The action ID for programmatic identification.
     */
    public static final String ACTION_ID = "com.egs.editor.scene.actions.snapToGrid";

    /**
     * Default text displayed when snapping is enabled.
     */
    public static final String TEXT_ENABLED = "Snap to Grid";

    /**
     * Default text displayed when snapping is disabled.
     */
    public static final String TEXT_DISABLED = "Snap to Grid";

    /**
     * Default tooltip when snapping is enabled.
     */
    public static final String TOOLTIP_ENABLED = "Disable grid snapping";

    /**
     * Default tooltip when snapping is disabled.
     */
    public static final String TOOLTIP_DISABLED = "Enable grid snapping";

    /**
     * Default tooltip description.
     */
    public static final String DESCRIPTION = "Toggle grid snapping for entity positioning";

    /**
     * Default grid snap interval in scene units.
     */
    public static final float DEFAULT_GRID_INTERVAL = 1.0f;

    /**
     * Minimum allowed grid interval.
     */
    public static final float MIN_GRID_INTERVAL = 0.01f;

    /**
     * Maximum allowed grid interval.
     */
    public static final float MAX_GRID_INTERVAL = 100.0f;

    // ============== Instance Variables ==============

    /**
     * Reference to the scene editor view.
     */
    private final SceneEditorView sceneEditorView;

    /**
     * Current snap enabled state.
     */
    private boolean snapEnabled = true;

    /**
     * Current grid interval in scene units.
     */
    private float gridInterval = DEFAULT_GRID_INTERVAL;

    /**
     * Alternate grid interval for quick toggle (Shift+Click).
     */
    private float alternateGridInterval = 0.5f;

    /**
     * Flag to show grid lines in the editor.
     */
    private boolean showGridLines = true;

    /**
     * The grid color as RGB integer values.
     */
    private int[] gridColor = new int[] { 60, 60, 70 };

    // ============== Constructor ==============

    /**
     * Creates a new SnapToGridAction for the specified scene editor view.
     *
     * @param sceneEditorView The scene editor view to operate on
     */
    public SnapToGridAction(SceneEditorView sceneEditorView) {
        if (sceneEditorView == null) {
            throw new IllegalArgumentException("Scene editor view cannot be null");
        }

        this.sceneEditorView = sceneEditorView;

        // Initialize state from view
        this.snapEnabled = sceneEditorView.isGridSnappingEnabled();
        this.gridInterval = sceneEditorView.getGridSnapInterval();

        // Configure action as check action
        setChecked(snapEnabled);
        setText(snapEnabled ? TEXT_ENABLED : TEXT_DISABLED);
        setToolTipText(snapEnabled ? TOOLTIP_ENABLED : TOOLTIP_DISABLED);
        setDescription(DESCRIPTION);
        setId(ACTION_ID);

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
        ISharedImages sharedImages = PlatformUI.getWorkbench().getSharedImages();

        // Use a grid or alignment image
        ImageDescriptor descriptor = sharedImages.getImageDescriptor(ISharedImages.IMG_DEF_VIEW);
        if (descriptor != null) {
            return descriptor;
        }

        return null;
    }

    // ============== Action Implementation ==============

    /**
     * Executes the snap to grid toggle action.
     * This method is called when the action is activated through the menu,
     * toolbar, or keyboard shortcut.
     */
    @Override
    public void run() {
        if (!isEnabled() || sceneEditorView == null) {
            return;
        }

        try {
            // Toggle the snap state
            toggleSnapState();

        } catch (Exception e) {
            handleError("Failed to toggle grid snapping", e);
        }
    }

    /**
     * Toggles the grid snapping state.
     */
    private void toggleSnapState() {
        snapEnabled = !snapEnabled;

        // Update the scene editor view
        sceneEditorView.setGridSnappingEnabled(snapEnabled);

        // Update action presentation
        updateActionState();

        // Log the state change
        logInfo("Grid snapping " + (snapEnabled ? "enabled" : "disabled"));
    }

    /**
     * Updates the action's visual state based on current settings.
     */
    private void updateActionState() {
        setChecked(snapEnabled);
        setText(snapEnabled ? TEXT_ENABLED : TEXT_DISABLED);
        setToolTipText(snapEnabled ? TOOLTIP_ENABLED : TOOLTIP_DISABLED);
    }

    // ============== Grid Snapping Methods ==============

    /**
     * Snaps a value to the grid.
     *
     * @param value The value to snap
     * @return The snapped value
     */
    public float snapToGrid(float value) {
        if (!snapEnabled || gridInterval <= 0) {
            return value;
        }

        return Math.round(value / gridInterval) * gridInterval;
    }

    /**
     * Snaps a position to the grid.
     *
     * @param x The X coordinate
     * @param y The Y coordinate
     * @return Array containing snapped [x, y] values
     */
    public float[] snapToGrid(float x, float y) {
        return new float[] {
            snapToGrid(x),
            snapToGrid(y)
        };
    }

    /**
     * Checks if a position is on a grid line.
     *
     * @param position The position to check
     * @param tolerance The tolerance for the check
     * @return true if the position is on a grid line
     */
    public boolean isOnGridLine(float position, float tolerance) {
        if (gridInterval <= 0) {
            return true;
        }

        float snapped = snapToGrid(position);
        return Math.abs(snapped - position) <= tolerance;
    }

    /**
     * Gets the nearest grid point to a position.
     *
     * @param x The X coordinate
     * @param y The Y coordinate
     * @return Array containing nearest grid point [x, y]
     */
    public float[] getNearestGridPoint(float x, float y) {
        return snapToGrid(x, y);
    }

    /**
     * Calculates the number of grid cells between two points.
     *
     * @param from The starting point
     * @param to The ending point
     * @return The number of grid cells
     */
    public int getGridCellsBetween(float[] from, float[] to) {
        float dx = Math.abs(to[0] - from[0]);
        float dy = Math.abs(to[1] - from[1]);

        int cellsX = (int) (dx / gridInterval);
        int cellsY = (int) (dy / gridInterval);

        return Math.max(cellsX, cellsY);
    }

    // ============== Configuration Methods ==============

    /**
     * Enables or disables grid snapping.
     *
     * @param enabled true to enable snapping
     */
    public void setSnapEnabled(boolean enabled) {
        if (this.snapEnabled != enabled) {
            this.snapEnabled = enabled;
            sceneEditorView.setGridSnappingEnabled(enabled);
            updateActionState();
        }
    }

    /**
     * Checks if grid snapping is enabled.
     *
     * @return true if snapping is enabled
     */
    public boolean isSnapEnabled() {
        return snapEnabled;
    }

    /**
     * Sets the grid interval.
     *
     * @param interval The interval in scene units
     */
    public void setGridInterval(float interval) {
        // Clamp to valid range
        this.gridInterval = Math.max(MIN_GRID_INTERVAL, Math.min(MAX_GRID_INTERVAL, interval));
        sceneEditorView.setGridSnapInterval(this.gridInterval);
    }

    /**
     * Gets the grid interval.
     *
     * @return The interval in scene units
     */
    public float getGridInterval() {
        return gridInterval;
    }

    /**
     * Sets the alternate grid interval for quick toggle.
     *
     * @param interval The alternate interval in scene units
     */
    public void setAlternateGridInterval(float interval) {
        this.alternateGridInterval = Math.max(MIN_GRID_INTERVAL, Math.min(MAX_GRID_INTERVAL, interval));
    }

    /**
     * Gets the alternate grid interval.
     *
     * @return The alternate interval in scene units
     */
    public float getAlternateGridInterval() {
        return alternateGridInterval;
    }

    /**
     * Enables or disables grid line visibility.
     *
     * @param show true to show grid lines
     */
    public void setShowGridLines(boolean show) {
        this.showGridLines = show;
    }

    /**
     * Checks if grid lines are visible.
     *
     * @return true if grid lines are visible
     */
    public boolean isShowGridLines() {
        return showGridLines;
    }

    /**
     * Sets the grid color.
     *
     * @param red Red component (0-255)
     * @param green Green component (0-255)
     * @param blue Blue component (0-255)
     */
    public void setGridColor(int red, int green, int blue) {
        this.gridColor = new int[] {
            Math.max(0, Math.min(255, red)),
            Math.max(0, Math.min(255, green)),
            Math.max(0, Math.min(255, blue))
        };
    }

    /**
     * Gets the grid color.
     *
     * @return Array containing [red, green, blue] values (0-255)
     */
    public int[] getGridColor() {
        return gridColor.clone();
    }

    /**
     * Toggles to the alternate grid interval.
     * Useful for quick switching between precision and rough positioning.
     */
    public void toggleToAlternateInterval() {
        float current = gridInterval;
        float alternate = alternateGridInterval;

        // Swap intervals
        setGridInterval(alternate);
        alternateGridInterval = current;
    }

    // ============== Utility Methods ==============

    /**
     * Gets the next grid line position in a direction.
     *
     * @param position The starting position
     * @param direction The direction (1 for positive, -1 for negative)
     * @return The position of the next grid line
     */
    public float getNextGridLine(float position, int direction) {
        if (gridInterval <= 0) {
            return position;
        }

        float snapped = snapToGrid(position);

        if (direction > 0) {
            return snapped + gridInterval;
        } else if (direction < 0) {
            return snapped - gridInterval;
        }

        return snapped;
    }

    /**
     * Calculates the distance to the nearest grid line.
     *
     * @param position The position to check
     * @return The distance to the nearest grid line
     */
    public float getDistanceToGridLine(float position) {
        if (gridInterval <= 0) {
            return 0;
        }

        float snapped = snapToGrid(position);
        return Math.abs(position - snapped);
    }

    /**
     * Gets the grid line positions within a range.
     *
     * @param start The start of the range
     * @param end The end of the range
     * @return Array of grid line positions
     */
    public float[] getGridLinesInRange(float start, float end) {
        if (gridInterval <= 0 || start >= end) {
            return new float[0];
        }

        float snappedStart = snapToGrid(start);
        float snappedEnd = snapToGrid(end);

        // Ensure we cover the full range
        snappedStart -= gridInterval;
        snappedEnd += gridInterval;

        int count = (int) ((snappedEnd - snappedStart) / gridInterval) + 1;
        float[] lines = new float[count];

        for (int i = 0; i < count; i++) {
            lines[i] = snappedStart + (i * gridInterval);
        }

        return lines;
    }

    // ============== Error Handling ==============

    /**
     * Handles an error during action execution.
     *
     * @param message The error message
     * @param exception The exception that occurred
     */
    private void handleError(String message, Exception exception) {
        System.err.println("[ERROR] SnapToGridAction: " + message);
        if (exception != null) {
            exception.printStackTrace();
        }
    }

    /**
     * Logs an info message.
     *
     * @param message The message to log
     */
    private void logInfo(String message) {
        System.out.println("[INFO] SnapToGridAction: " + message);
    }

    // ============== State Management ==============

    /**
     * Synchronizes action state with the scene editor view.
     * Call this method when the view's state changes externally.
     */
    public void syncWithView() {
        this.snapEnabled = sceneEditorView.isGridSnappingEnabled();
        this.gridInterval = sceneEditorView.getGridSnapInterval();
        updateActionState();
    }

    /**
     * Updates the enabled state of this action.
     */
    public void updateState() {
        setEnabled(sceneEditorView != null && !sceneEditorView.isDisposed());
    }
}
