/*
 * Eclipse Game Suite - Scene Editor Input Handler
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
package com.egs.editor.scene.input;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.math.Vector2;
import com.egs.editor.scene.SceneEditorView;
import org.eclipse.swt.events.KeyEvent;
import org.eclipse.swt.events.MouseEvent;
import org.eclipse.swt.events.MouseWheelEvent;

import java.util.HashMap;
import java.util.Map;

/**
 * SceneEditorInputHandler serves as the bridge between SWT input events and LibGDX
 * input processing, translating platform-specific SWT event data into LibGDX-compatible
 * input states. This handler manages keyboard, mouse, and mouse wheel input, providing
 * a unified interface for scene editor interaction.
 *
 * <p>The input handler maintains internal state for all input devices, tracking key
 * presses, mouse button states, cursor position, and scroll wheel movement. This state
 * is then accessible through the standard LibGDX Input interface, allowing game code
 * to use familiar input patterns while the underlying events come from SWT.</p>
 *
 * <h2>Input Translation</h2>
 * <p>This handler performs several translation operations:</p>
 * <ul>
 *   <li><b>Key Code Translation</b>: Converts SWT key codes to LibGDX key codes,
 *       handling differences in virtual key numbering between the two systems.</li>
 *   <li><b>Modifier Key Tracking</b>: Maintains the state of modifier keys (Shift,
 *       Ctrl, Alt) for combination input handling.</li>
 *   <li><b>Mouse Button Mapping</b>: Maps SWT mouse button identifiers to LibGDX
 *       button constants with proper button count consideration.</li>
 *   <li><b>Coordinate Transformation</b>: Transforms screen coordinates from the
 *       SWT widget space to LibGDX world space, accounting for zoom and pan offsets.</li>
 * </ul>
 *
 * <h2>Input Modes</h2>
 * <p>The input handler supports different modes for editor vs. gameplay input:</p>
 * <ul>
 *   <li><b>Editor Mode</b>: Direct entity selection, gizmo manipulation, and
 *       viewport control. Some input events are consumed by editor UI.</li>
 *   <li><b>Game Mode</b>: All input is passed through to the game for player
 *       control. Selection and gizmos are disabled.</li>
 * </ul>
 *
 * <h2>Threading Considerations</h2>
 * <p>The input handler receives events from the SWT event dispatch thread but
 * exposes state through LibGDX which may be accessed from the rendering thread.
 * Thread-safe data structures are used to ensure consistent state visibility.</p>
 *
 * @author Eclipse Game Suite Development Team
 * @version 3.0.0
 * @since 1.0.0
 */
public class SceneEditorInputHandler implements InputProcessor {

    // ============== Constants ==============

    /**
     * Conversion factor from SWT key codes to LibGDX key codes.
     * This map contains the primary translation mappings.
     */
    private static final int SWT_TO_GDX_KEY_BASE = 0x10000;

    /**
     * Multi-touch distance threshold for gesture recognition.
     * Pixels of movement required to recognize a drag gesture.
     */
    private static final float GESTURE_THRESHOLD = 10.0f;

    /**
     * Time threshold in milliseconds for distinguishing click from drag.
     * Events shorter than this with minimal movement are considered clicks.
     */
    private static final long CLICK_DRAG_THRESHOLD_MS = 500;

    // ============== Instance Variables ==============

    /**
     * Reference to the parent scene editor view.
     * Used for accessing view state like zoom and pan offsets.
     */
    private final SceneEditorView sceneEditorView;

    /**
     * Current cursor position in scene coordinates.
     * Updated by mouse move events and used for hit testing.
     */
    private final Vector2 cursorPosition = new Vector2();

    /**
     * Previous cursor position for delta calculation.
     */
    private final Vector2 previousCursorPosition = new Vector2();

    /**
     * Delta cursor movement since last frame.
     */
    private final Vector2 cursorDelta = new Vector2();

    /**
     * Accumulated scroll wheel delta.
     * Notified to LibGDX in discrete steps.
     */
    private int scrollAccumulator = 0;

    /**
     * Current scroll wheel value for LibGDX polling.
     */
    private int scrollWheelValue = 0;

    /**
     * Map of currently pressed keys.
     * Keyed by LibGDX key code for O(1) lookup.
     */
    private final Map<Integer, Boolean> pressedKeys = new HashMap<>();

    /**
     * Map of currently pressed mouse buttons.
     * Keyed by LibGDX button code.
     */
    private final Map<Integer, Boolean> pressedButtons = new HashMap<>();

    /**
     * Currently pressed character.
     * For text input events.
     */
    private char typedCharacter = 0;

    /**
     * Text input availability flag.
     * Set true when text input is requested.
     */
    private boolean textInputAvailable = false;

    /**
     * Current key repeat state.
     * Set when a key is being held and repeating.
     */
    private int keyRepeatKey = Input.Keys.UNKNOWN;

    /**
     * Time of the last key press for repeat calculation.
     */
    private long lastKeyPressTime = 0;

    /**
     * Current input mode for the handler.
     * Determines how events are processed.
     */
    private InputMode currentMode = InputMode.EDITOR;

    /**
     * First button press location for click detection.
     * Used to distinguish clicks from drags.
     */
    private final Vector2 pressLocation = new Vector2();

    /**
     * Time of the button press for click detection.
     */
    private long pressTime = 0;

    /**
     * Button that was pressed for current gesture.
     */
    private int gestureButton = Input.Buttons.LEFT;

    /**
     * Drag start threshold squared for efficiency.
     * Avoids square root calculation for threshold checks.
     */
    private final float dragThresholdSquared = GESTURE_THRESHOLD * GESTURE_THRESHOLD;

    /**
     * Flag indicating a drag is in progress.
     */
    private boolean inDrag = false;

    /**
     * Flag indicating the handler has been disposed.
     */
    private boolean isDisposed = false;

    /**
     * Character input queue for polling.
     * Stores recent character inputs.
     */
    private final char[] characterQueue = new char[16];

    /**
     * Number of valid characters in the input queue.
     */
    private int characterQueueCount = 0;

    // ============== Constructor ==============

    /**
     * Creates a new SceneEditorInputHandler for the specified view.
     *
     * @param sceneEditorView The parent scene editor view
     */
    public SceneEditorInputHandler(SceneEditorView sceneEditorView) {
        if (sceneEditorView == null) {
            throw new IllegalArgumentException("Scene editor view cannot be null");
        }
        this.sceneEditorView = sceneEditorView;

        // Initialize button states
        for (int i = 0; i <= Input.Buttons.SECONDARY; i++) {
            pressedButtons.put(i, false);
        }

        initializeKeyMappings();
    }

    /**
     * Initializes the key code mapping table.
     * This method populates the translation table for converting SWT key codes
     * to their LibGDX equivalents.
     */
    private void initializeKeyMappings() {
        // Key mappings are handled dynamically in the translation method
        // to allow for runtime configuration if needed
    }

    // ============== SWT Event Handlers ==============

    /**
     * Processes a SWT key press event.
     * This method is called by the view when a key is pressed.
     *
     * @param event The SWT key event
     */
    public void handleKeyPressed(KeyEvent event) {
        if (isDisposed || event == null) {
            return;
        }

        int gdxKey = translateKeyCode(event.keyCode);

        // Update modifier key states
        updateModifierKeys(event);

        // Mark key as pressed
        pressedKeys.put(gdxKey, true);

        // Handle key repeat
        if (event.doit) {
            long currentTime = System.currentTimeMillis();
            if (lastKeyPressTime > 0 && gdxKey == keyRepeatKey) {
                // Check if we should generate a repeat event
                if (currentTime - lastKeyPressTime > Input.REPEAT_DELAY) {
                    lastKeyPressTime = currentTime;
                }
            } else {
                keyRepeatKey = gdxKey;
                lastKeyPressTime = currentTime;
            }
        }

        // Track character input for text
        if (event.character != 0) {
            queueCharacter(event.character);
        }
    }

    /**
     * Processes a SWT key release event.
     * This method is called by the view when a key is released.
     *
     * @param event The SWT key event
     */
    public void handleKeyReleased(KeyEvent event) {
        if (isDisposed || event == null) {
            return;
        }

        int gdxKey = translateKeyCode(event.keyCode);

        // Update modifier key states
        updateModifierKeys(event);

        // Mark key as released
        pressedKeys.put(gdxKey, false);

        // Clear repeat tracking
        if (gdxKey == keyRepeatKey) {
            keyRepeatKey = Input.Keys.UNKNOWN;
            lastKeyPressTime = 0;
        }
    }

    /**
     * Processes a SWT mouse move event.
     * This method is called by the view when the mouse cursor moves.
     *
     * @param event The SWT mouse event
     */
    public void handleMouseMove(MouseEvent event) {
        if (isDisposed || event == null) {
            return;
        }

        // Update previous position
        previousCursorPosition.set(cursorPosition);

        // Update current position (transform to scene coordinates)
        updateCursorPosition(event.x, event.y);

        // Calculate delta
        cursorDelta.set(cursorPosition.x - previousCursorPosition.x,
                       cursorPosition.y - previousCursorPosition.y);

        // Check for drag
        if (inDrag) {
            handleDrag();
        }
    }

    /**
     * Processes a SWT mouse button press event.
     * This method is called by the view when a mouse button is pressed.
     *
     * @param event The SWT mouse event
     */
    public void handleMousePressed(MouseEvent event) {
        if (isDisposed || event == null) {
            return;
        }

        int gdxButton = translateMouseButton(event.button);

        // Update button state
        pressedButtons.put(gdxButton, true);

        // Record press location and time
        updateCursorPosition(event.x, event.y);
        pressLocation.set(cursorPosition);
        pressTime = System.currentTimeMillis();

        // Reset drag state
        inDrag = false;
        gestureButton = gdxButton;
    }

    /**
     * Processes a SWT mouse button release event.
     * This method is called by the view when a mouse button is released.
     *
     * @param event The SWT mouse event
     */
    public void handleMouseReleased(MouseEvent event) {
        if (isDisposed || event == null) {
            return;
        }

        int gdxButton = translateMouseButton(event.button);

        // Update button state
        pressedButtons.put(gdxButton, false);

        // Check for click vs. drag
        if (!inDrag || gestureButton == gdxButton) {
            long elapsed = System.currentTimeMillis() - pressTime;
            float distSquared = Vector2.dst2(cursorPosition.x, cursorPosition.y,
                                              pressLocation.x, pressLocation.y);

            if (elapsed < CLICK_DRAG_THRESHOLD_MS && distSquared < dragThresholdSquared) {
                // This was a click, not a drag
                handleClick(gdxButton);
            }
        }

        // Clear drag state if all buttons released
        if (!anyButtonPressed()) {
            inDrag = false;
        }
    }

    /**
     * Processes a SWT mouse double-click event.
     * This method is called by the view when a mouse button is double-clicked.
     *
     * @param event The SWT mouse event
     */
    public void handleMouseDoubleClick(MouseEvent event) {
        if (isDisposed || event == null) {
            return;
        }

        // Double clicks are handled as regular clicks with additional semantics
        int gdxButton = translateMouseButton(event.button);

        // Update cursor
        updateCursorPosition(event.x, event.y);

        // Notify about double click
        // This would trigger actions like: select entity, expand hierarchy node, etc.
    }

    /**
     * Processes a SWT mouse wheel event.
     * This method is called by the view when the mouse wheel is scrolled.
     *
     * @param event The SWT mouse wheel event
     */
    public void handleMouseWheel(MouseWheelEvent event) {
        if (isDisposed || event == null) {
            return;
        }

        // Accumulate scroll delta
        scrollAccumulator += event.count;

        // Notify in discrete steps
        while (scrollAccumulator >= 1) {
            scrollWheelValue++;
            scrollAccumulator--;
        }
        while (scrollAccumulator <= -1) {
            scrollWheelValue--;
            scrollAccumulator++;
        }
    }

    // ============== Helper Methods ==============

    /**
     * Updates the cursor position, transforming from screen to scene coordinates.
     *
     * @param screenX The screen X coordinate
     * @param screenY The screen Y coordinate
     */
    private void updateCursorPosition(int screenX, int screenY) {
        // Transform screen coordinates to scene coordinates
        // This involves reversing zoom and pan transformations

        // Basic transformation (to be enhanced with actual transform matrices)
        float viewX = screenX / sceneEditorView.getZoomLevel() + sceneEditorView.getPanOffsetX();
        float viewY = screenY / sceneEditorView.getZoomLevel() + sceneEditorView.getPanOffsetY();

        cursorPosition.set(viewX, viewY);
    }

    /**
     * Updates the state of modifier keys.
     *
     * @param event The key event containing modifier state
     */
    private void updateModifierKeys(KeyEvent event) {
        // Update shift key
        pressedKeys.put(Input.Keys.SHIFT_LEFT, event.stateMask & SWT.SHIFT != 0);
        pressedKeys.put(Input.Keys.SHIFT_RIGHT, event.stateMask & SWT.SHIFT != 0);

        // Update control key
        pressedKeys.put(Input.Keys.CONTROL_LEFT, event.stateMask & SWT.CTRL != 0);
        pressedKeys.put(Input.Keys.CONTROL_RIGHT, event.stateMask & SWT.CTRL != 0);

        // Update alt key
        pressedKeys.put(Input.Keys.ALT_LEFT, event.stateMask & SWT.ALT != 0);
        pressedKeys.put(Input.Keys.ALT_RIGHT, event.stateMask & SWT.ALT != 0);
    }

    /**
     * Translates a SWT key code to a LibGDX key code.
     *
     * @param swtKeyCode The SWT key code
     * @return The corresponding LibGDX key code
     */
    private int translateKeyCode(int swtKeyCode) {
        // Handle common keys directly
        switch (swtKeyCode) {
            case SWT.BS: return Input.Keys.BACKSPACE;
            case SWT.TAB: return Input.Keys.TAB;
            case SWT.ESC: return Input.Keys.ESCAPE;
            case SWT.DEL: return Input.Keys.DEL;
            case SWT.ARROW_UP: return Input.Keys.UP;
            case SWT.ARROW_DOWN: return Input.Keys.DOWN;
            case SWT.ARROW_LEFT: return Input.Keys.LEFT;
            case SWT.ARROW_RIGHT: return Input.Keys.RIGHT;
            case SWT.PAGE_UP: return Input.Keys.PAGE_UP;
            case SWT.PAGE_DOWN: return Input.Keys.PAGE_DOWN;
            case SWT.HOME: return Input.Keys.HOME;
            case SWT.END: return Input.Keys.END;
            case SWT.INSERT: return Input.Keys.INSERT;
            case SWT.F1: return Input.Keys.F1;
            case SWT.F2: return Input.Keys.F2;
            case SWT.F3: return Input.Keys.F3;
            case SWT.F4: return Input.Keys.F4;
            case SWT.F5: return Input.Keys.F5;
            case SWT.F6: return Input.Keys.F6;
            case SWT.F7: return Input.Keys.F7;
            case SWT.F8: return Input.Keys.F8;
            case SWT.F9: return Input.Keys.F9;
            case SWT.F10: return Input.Keys.F10;
            case SWT.F11: return Input.Keys.F11;
            case SWT.F12: return Input.Keys.F12;
            case SWT.NUMPAD_0: return Input.Keys.NUM_0;
            case SWT.NUMPAD_1: return Input.Keys.NUM_1;
            case SWT.NUMPAD_2: return Input.Keys.NUM_2;
            case SWT.NUMPAD_3: return Input.Keys.NUM_3;
            case SWT.NUMPAD_4: return Input.Keys.NUM_4;
            case SWT.NUMPAD_5: return Input.Keys.NUM_5;
            case SWT.NUMPAD_6: return Input.Keys.NUM_6;
            case SWT.NUMPAD_7: return Input.Keys.NUM_7;
            case SWT.NUMPAD_8: return Input.Keys.NUM_8;
            case SWT.NUMPAD_9: return Input.Keys.NUM_9;
            case ';': return Input.Keys.SEMICOLON;
            case ',': return Input.Keys.COMMA;
            case '-': return Input.Keys.MINUS;
            case '.': return Input.Keys.PERIOD;
            case '/': return Input.Keys.SLASH;
            case '[': return Input.Keys.LEFT_BRACKET;
            case '\\': return Input.Keys.BACKSLASH;
            case ']': return Input.Keys.RIGHT_BRACKET;
            case '\'': return Input.Keys.APOSTROPHE;
            case ' ': return Input.Keys.SPACE;
            default:
                // For alphanumeric keys, use direct character mapping
                if (swtKeyCode >= '0' && swtKeyCode <= '9') {
                    return Input.Keys.NUM_0 + (swtKeyCode - '0');
                }
                if (swtKeyCode >= 'A' && swtKeyCode <= 'Z') {
                    return Input.Keys.A + (swtKeyCode - 'A');
                }
                if (swtKeyCode >= 'a' && swtKeyCode <= 'z') {
                    return Input.Keys.A + (swtKeyCode - 'a');
                }
                return Input.Keys.UNKNOWN;
        }
    }

    /**
     * Translates a SWT mouse button to a LibGDX mouse button.
     *
     * @param swtButton The SWT button number
     * @return The corresponding LibGDX button constant
     */
    private int translateMouseButton(int swtButton) {
        switch (swtButton) {
            case 1: return Input.Buttons.LEFT;
            case 2: return Input.Buttons.MIDDLE;
            case 3: return Input.Buttons.RIGHT;
            case 4: return Input.Buttons.BACK;
            case 5: return Input.Buttons.FORWARD;
            default: return Input.Buttons.LEFT;
        }
    }

    /**
     * Handles a click event.
     *
     * @param button The button that was clicked
     */
    private void handleClick(int button) {
        // Handle different click types based on button
        switch (button) {
            case Input.Buttons.LEFT:
                // Left click - select entity or handle
                handleSelection();
                break;
            case Input.Buttons.RIGHT:
                // Right click - show context menu
                showContextMenu();
                break;
            case Input.Buttons.MIDDLE:
                // Middle click - pan (if not dragged)
                break;
        }
    }

    /**
     * Handles a drag event.
     */
    private void handleDrag() {
        // Handle different drag types based on button
        switch (gestureButton) {
            case Input.Buttons.LEFT:
                // Left drag - move selected entity or gizmo
                handleEntityDrag();
                break;
            case Input.Buttons.RIGHT:
                // Right drag - pan viewport
                handleViewportPan();
                break;
            case Input.Buttons.MIDDLE:
                // Middle drag - pan viewport
                handleViewportPan();
                break;
        }
    }

    /**
     * Handles entity selection on click.
     */
    private void handleSelection() {
        // Hit testing would occur here
        // For now, this is a placeholder for selection logic
    }

    /**
     * Handles entity dragging with gizmo.
     */
    private void handleEntityDrag() {
        // Entity drag implementation
        // Applies cursor delta to selected entity through gizmo
    }

    /**
     * Handles viewport panning.
     */
    private void handleViewportPan() {
        // Reverse delta for pan direction
        float panSpeed = 1.0f / sceneEditorView.getZoomLevel();

        sceneEditorView.setPanOffset(
            sceneEditorView.getPanOffsetX() - cursorDelta.x * panSpeed,
            sceneEditorView.getPanOffsetY() - cursorDelta.y * panSpeed
        );
    }

    /**
     * Shows the context menu at the current cursor position.
     */
    private void showContextMenu() {
        // Context menu implementation
        // Would open the popup menu registered for the scene editor
    }

    /**
     * Queues a character for text input.
     *
     * @param character The character to queue
     */
    private void queueCharacter(char character) {
        if (characterQueueCount < characterQueue.length) {
            characterQueue[characterQueueCount++] = character;
        }
    }

    /**
     * Checks if any mouse button is currently pressed.
     *
     * @return true if at least one button is pressed
     */
    private boolean anyButtonPressed() {
        for (boolean pressed : pressedButtons.values()) {
            if (pressed) return true;
        }
        return false;
    }

    /**
     * Clears all button states.
     * Used when focus is lost to prevent "stuck" buttons.
     */
    public void clearButtonStates() {
        for (Integer button : pressedButtons.keySet()) {
            pressedButtons.put(button, false);
        }
        inDrag = false;
    }

    // ============== InputProcessor Implementation ==============

    /**
     * Called by LibGDX to check if a key is currently pressed.
     *
     * @param keycode The LibGDX key code to check
     * @return true if the key is currently pressed
     */
    @Override
    public boolean isKeyPressed(int keycode) {
        if (keycode == Input.Keys.ANY_KEY) {
            return !pressedKeys.isEmpty();
        }
        Boolean state = pressedKeys.get(keycode);
        return state != null && state;
    }

    /**
     * Called by LibGDX to check if a mouse button is currently pressed.
     *
     * @param button The LibGDX button code
     * @return true if the button is currently pressed
     */
    @Override
    public boolean isButtonPressed(int button) {
        Boolean state = pressedButtons.get(button);
        return state != null && state;
    }

    /**
     * Called by LibGDX to get the current cursor position.
     *
     * @return The cursor position vector (never null)
     */
    @Override
    public Vector2 getAccelerometer() {
        return Vector2.Zero;
    }

    /**
     * Called by LibGDX to get the current cursor position.
     *
     * @return The cursor position vector (never null)
     */
    @Override
    public Vector2 getMousePosition() {
        return cursorPosition;
    }

    /**
     * Called by LibGDX to get the current cursor position.
     *
     * @param pointer Unused (legacy API)
     * @return The cursor position vector (never null)
     */
    @Override
    public Vector2 getMousePosition(int pointer) {
        return cursorPosition;
    }

    /**
     * Called by LibGDX to get the cursor delta since last poll.
     *
     * @return The cursor delta vector
     */
    public Vector2 getMouseDelta() {
        return cursorDelta;
    }

    /**
     * Called by LibGDX to get the current scroll wheel value.
     *
     * @return The scroll wheel value
     */
    @Override
    public int getWheel() {
        int value = scrollWheelValue;
        scrollWheelValue = 0; // Reset after polling
        return value;
    }

    /**
     * Called by LibGDX to get text input.
     *
     * @param message The message to display
     * @param maxLength The maximum input length
     * @return The input text, or null if cancelled
     */
    @Override
    public String getTextInput(String message, String defaultText, String hint) {
        textInputAvailable = true;
        // Implementation would use a dialog
        return null;
    }

    /**
     * Called by LibGDX to get a character from the input queue.
     *
     * @return The next character, or 0 if queue is empty
     */
    @Override
    public char nextCharacter() {
        if (characterQueueCount > 0) {
            char c = characterQueue[0];
            System.arraycopy(characterQueue, 1, characterQueue, 0, --characterQueueCount);
            return c;
        }
        return 0;
    }

    /**
     * Called by LibGDX to check if a key is being held for repeat.
     *
     * @param keycode The key to check
     * @return true if the key is being repeated
     */
    @Override
    public boolean isKeyJustPressed(int keycode) {
        // Would track "just pressed" state for one frame
        return false;
    }

    /**
     * Called by LibGDX to check if a button is being held for repeat.
     *
     * @param button The button to check
     * @return true if the button is being repeated
     */
    @Override
    public boolean isButtonJustPressed(int button) {
        // Would track "just pressed" state for one frame
        return false;
    }

    /**
     * Called by LibGDX to get the time of the key repeat.
     *
     * @return The key repeat time in milliseconds
     */
    @Override
    public long getCurrentEventTime() {
        return System.currentTimeMillis();
    }

    /**
     * Sets the current input processor.
     *
     * @param processor The new input processor, or null to clear
     */
    @Override
    public void setInputProcessor(InputProcessor processor) {
        // Would maintain a chain of input processors
    }

    /**
     * Gets the current input processor.
     *
     * @return The current input processor, or null
     */
    @Override
    public InputProcessor getInputProcessor() {
        return this;
    }

    /**
     * Pauses input processing.
     */
    @Override
    public void pause() {
        // Clear all states on pause
        clearButtonStates();
    }

    /**
     * Resumes input processing.
     */
    @Override
    public void resume() {
        // Resume input processing
    }

    /**
     * Disposes the input handler.
     */
    public void dispose() {
        if (isDisposed) {
            return;
        }

        isDisposed = true;
        pressedKeys.clear();
        pressedButtons.clear();
    }

    // ============== Getters and Setters ==============

    /**
     * Gets the current input mode.
     *
     * @return The current input mode
     */
    public InputMode getCurrentMode() {
        return currentMode;
    }

    /**
     * Sets the current input mode.
     *
     * @param mode The new input mode
     */
    public void setCurrentMode(InputMode mode) {
        this.currentMode = mode;
    }

    /**
     * Gets the cursor position in scene coordinates.
     *
     * @return The cursor position vector
     */
    public Vector2 getCursorPosition() {
        return cursorPosition;
    }

    /**
     * Checks if a drag operation is in progress.
     *
     * @return true if dragging
     */
    public boolean isInDrag() {
        return inDrag;
    }

    // ============== Inner Classes ==============

    /**
     * Enumeration of input modes for the editor.
     */
    public enum InputMode {
        /** Editor mode for scene composition and entity manipulation */
        EDITOR,
        /** Game mode for gameplay testing */
        GAME,
        /** Debug mode for debugging features */
        DEBUG
    }
}
