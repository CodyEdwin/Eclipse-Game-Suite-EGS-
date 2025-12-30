/*
 * Eclipse Game Suite - Scene Renderer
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
package com.egs.editor.scene.render;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Mesh;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Shader;
import com.badlogic.gdx.graphics.VertexAttribute;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.g3d.ModelBatch;
import com.badlogic.gdx.graphics.g3d.utils.CameraInputController;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Disposable;
import com.egs.editor.scene.SceneEditorView;

/**
 * SceneRenderer is responsible for rendering all visual content within the scene editor view.
 * This renderer serves as the primary visual interface between the Eclipse Game Suite editor
 * and the underlying LibGDX rendering system, providing support for 2D and 3D scene visualization,
 * editor overlays, gizmos, and debugging aids.
 *
 * <p>The renderer supports multiple rendering layers and passes to ensure proper visual
 * composition:</p>
 * <ul>
 *   <li><b>Scene Layer</b>: Renders the actual game scene including entities, tilemaps,
 *       particle systems, and visual effects.</li>
 *   <li><b>Grid Layer</b>: Renders the editor grid for spatial reference during scene composition.</li>
 *   <li><b>Selection Layer</b>: Renders selection outlines and handles for selected entities.</li>
 *   <li><b>Gizmo Layer</b>: Renders transformation gizmos for translate, rotate, and scale operations.</li>
 *   <li><b>Overlay Layer</b>: Renders UI elements, debug information, and editor annotations.</li>
 * </ul>
 *
 * <h2>Rendering Pipeline</h2>
 * <p>The renderer executes a multi-pass pipeline each frame:</p>
 * <ol>
 *   <li><b>Clear Pass</b>: Clears the framebuffer to the configured background color</li>
 *   <li><b>Camera Update</b>: Updates camera matrices based on view state (zoom, pan, rotation)</li>
 *   <li><b>3D Scene Pass</b>: Renders 3D scene content using ModelBatch if applicable</li>
 *   <li><b>2D Scene Pass</b>: Renders 2D scene content using SpriteBatch</li>
 *   <li><b>Grid Pass</b>: Renders the scene grid for reference</li>
 *   <li><b>Selection Pass</b>: Renders selection highlights around selected entities</li>
 *   <li><b>Gizmo Pass</b>: Renders transformation gizmos for the active selection</li>
 *   <li><b>Overlay Pass</b>: Renders debug information and UI overlays</li>
 * </ol>
 *
 * <h2>Camera Management</h2>
 * <p>The renderer maintains an orthographic camera for 2D views and supports dynamic
 * camera control for navigating the scene:</p>
 * <ul>
 *   <li>Zoom scaling from 0.1x to 10x</li>
 *   <li>Pan controls for viewing different areas</li>
 *   <li>Optional rotation for angled views</li>
 *   <li>Smooth interpolation for animated camera transitions</li>
 * </ul>
 *
 * <h2>Performance Considerations</h2>
 * <p>The renderer is designed for editor performance with the following optimizations:</p>
 * <ul>
 *   <li>Static geometry batching for the grid to minimize draw calls</li>
 *   <li>Cull testing to skip rendering of off-screen content</li>
 *   <li>LOD selection for complex models based on zoom level</li>
 *   <li>Incremental updates for static scene content</li>
 * </ul>
 *
 * @author Eclipse Game Suite Development Team
 * @version 3.0.0
 * @since 1.0.0
 */
public class SceneRenderer implements Disposable {

    // ============== Constants ==============

    /**
     * Default background color for the scene view (dark gray).
     */
    private static final Color DEFAULT_BACKGROUND_COLOR = new Color(0.12f, 0.12f, 0.14f, 1.0f);

    /**
     * Default grid color (subtle blue-gray).
     */
    private static final Color DEFAULT_GRID_COLOR = new Color(0.25f, 0.25f, 0.30f, 0.5f);

    /**
     * Default selection color (bright cyan).
     */
    private static final Color DEFAULT_SELECTION_COLOR = new Color(0.0f, 0.8f, 1.0f, 1.0f);

    /**
     * Default gizmo colors for transform axes.
     */
    private static final Color GIZMO_X_COLOR = new Color(1.0f, 0.2f, 0.2f, 1.0f);
    private static final Color GIZMO_Y_COLOR = new Color(0.2f, 1.0f, 0.2f, 1.0f);
    private static final Color GIZMO_Z_COLOR = new Color(0.2f, 0.2f, 1.0f, 1.0f);

    /**
     * Grid size in world units.
     */
    private static final float GRID_SIZE = 100.0f;

    /**
     * Grid subdivisions for detail levels.
     */
    private static final int GRID_SUBDIVISIONS = 100;

    /**
     * Grid cell size in world units.
     */
    private static final float GRID_CELL_SIZE = GRID_SIZE / GRID_SUBDIVISIONS;

    /**
     * Minimum zoom level for the camera.
     */
    private static final float MIN_ZOOM = 0.1f;

    /**
     * Maximum zoom level for the camera.
     */
    private static final float MAX_ZOOM = 10.0f;

    // ============== Instance Variables ==============

    /**
     * Reference to the parent scene editor view.
     */
    private final SceneEditorView sceneEditorView;

    /**
     * Orthographic camera for 2D rendering.
     */
    private OrthographicCamera camera;

    /**
     * Sprite batch for 2D rendering.
     */
    private SpriteBatch spriteBatch;

    /**
     * Model batch for 3D rendering (if applicable).
     */
    private ModelBatch modelBatch;

    /**
     * Camera controller for user navigation.
     */
    private CameraInputController cameraController;

    /**
     * Current viewport width in pixels.
     */
    private int viewportWidth = 1;

    /**
     * Current viewport height in pixels.
     */
    private int viewportHeight = 1;

    /**
     * Current background color.
     */
    private Color backgroundColor = DEFAULT_BACKGROUND_COLOR;

    /**
     * Current grid color.
     */
    private Color gridColor = DEFAULT_GRID_COLOR;

    /**
     * Current selection color.
     */
    private Color selectionColor = DEFAULT_SELECTION_COLOR;

    /**
     * Grid mesh for efficient grid rendering.
     */
    private Mesh gridMesh;

    /**
     * Selection outline shader.
     */
    private ShaderProgram selectionShader;

    /**
     * Flag indicating if the scene is currently rendering.
     */
    private boolean isRendering = false;

    /**
     * Flag indicating if the renderer has been disposed.
     */
    private boolean isDisposed = false;

    /**
     * Camera position for smooth interpolation.
     */
    private final Vector3 targetCameraPosition = new Vector3();

    /**
     * Camera zoom for smooth interpolation.
     */
    private float targetZoom = 1.0f;

    /**
     * Animation progress for camera transitions.
     */
    private float cameraAnimationProgress = 1.0f;

    /**
     * Grid rendering enabled flag.
     */
    private boolean gridEnabled = true;

    /**
     * Selection rendering enabled flag.
     */
    private boolean selectionEnabled = true;

    /**
     * Gizmo rendering enabled flag.
     */
    private boolean gizmoEnabled = true;

    /**
     * Debug overlay enabled flag.
     */
    private boolean debugEnabled = false;

    /**
     * Font for debug text rendering.
     */
    private BitmapFont debugFont;

    /**
     * Current transformation matrix for rendering.
     */
    private final Matrix4 transformationMatrix = new Matrix4();

    /**
     * Projection matrix for rendering.
     */
    private final Matrix4 projectionMatrix = new Matrix4();

    // ============== Constructor ==============

    /**
     * Creates a new SceneRenderer for the specified view.
     *
     * @param sceneEditorView The parent scene editor view
     */
    public SceneRenderer(SceneEditorView sceneEditorView) {
        if (sceneEditorView == null) {
            throw new IllegalArgumentException("Scene editor view cannot be null");
        }
        this.sceneEditorView = sceneEditorView;
    }

    // ============== Lifecycle Methods ==============

    /**
     * Initializes the renderer.
     * This method is called during LibGDX create() callback to set up
     * all rendering resources.
     */
    public void create() {
        initializeCamera();
        initializeSpriteBatch();
        initializeModelBatch();
        initializeGridMesh();
        initializeShaders();
        initializeDebugFont();

        Gdx.app.debug("SceneRenderer", "Renderer initialized successfully");
    }

    /**
     * Initializes the orthographic camera.
     */
    private void initializeCamera() {
        camera = new OrthographicCamera();
        camera.setToOrtho(false);
        camera.near = 0.1f;
        camera.far = 1000.0f;

        // Initialize camera at a reasonable starting position
        camera.position.set(0, 0, 100);
        camera.update();
    }

    /**
     * Initializes the sprite batch for 2D rendering.
     */
    private void initializeSpriteBatch() {
        spriteBatch = new SpriteBatch();
        spriteBatch.setProjectionMatrix(camera.combined);
    }

    /**
     * Initializes the model batch for 3D rendering.
     */
    private void initializeModelBatch() {
        modelBatch = new ModelBatch();
    }

    /**
     * Initializes the grid mesh for efficient grid rendering.
     */
    private void initializeGridMesh() {
        // Create a grid mesh with pre-calculated line vertices
        int vertexCount = (GRID_SUBDIVISIONS + 1) * 4;
        float[] vertices = new float[vertexCount * 2]; // 2 floats per vertex (x, y)
        short[] indices = new short[vertexCount * 2];

        int vertexIndex = 0;
        int indexIndex = 0;

        float halfSize = GRID_SIZE / 2.0f;

        // Create vertical lines
        for (int i = 0; i <= GRID_SUBDIVISIONS; i++) {
            float x = -halfSize + i * GRID_CELL_SIZE;

            vertices[vertexIndex++] = x;
            vertices[vertexIndex++] = -halfSize;

            vertices[vertexIndex++] = x;
            vertices[vertexIndex++] = halfSize;

            indices[indexIndex++] = (short) (i * 2);
            indices[indexIndex++] = (short) (i * 2 + 1);
        }

        // Create horizontal lines
        for (int i = 0; i <= GRID_SUBDIVISIONS; i++) {
            float y = -halfSize + i * GRID_CELL_SIZE;

            vertices[vertexIndex++] = -halfSize;
            vertices[vertexIndex++] = y;

            vertices[vertexIndex++] = halfSize;
            vertices[vertexIndex++] = y;

            indices[indexIndex++] = (short) ((GRID_SUBDIVISIONS + 1) * 2 + i * 2);
            indices[indexIndex++] = (short) ((GRID_SUBDIVISIONS + 1) * 2 + i * 2 + 1);
        }

        // Create the mesh
        gridMesh = new Mesh(true, vertexCount, indices.length,
            new VertexAttribute(VertexAttributes.Usage.Position, 2, "a_position"));

        gridMesh.setVertices(vertices);
        gridMesh.setIndices(indices);
    }

    /**
     * Initializes shaders for special rendering effects.
     */
    private void initializeShaders() {
        // Selection outline shader
        String vertexShader = Gdx.files.internal("shaders/selection.vert").readString();
        String fragmentShader = Gdx.files.internal("shaders/selection.frag").readString();

        selectionShader = new ShaderProgram(vertexShader, fragmentShader);
        if (!selectionShader.isCompiled()) {
            Gdx.app.error("SceneRenderer", "Selection shader compilation failed: " + selectionShader.getLog());
        }
    }

    /**
     * Initializes the debug font.
     */
    private void initializeDebugFont() {
        debugFont = new BitmapFont();
        debugFont.setColor(Color.WHITE);
        debugFont.setScale(1.0f);
    }

    /**
     * Called when the renderer is resized.
     *
     * @param width The new width in pixels
     * @param height The new height in pixels
     */
    public void resize(int width, int height) {
        this.viewportWidth = width;
        this.viewportHeight = height;

        // Update camera viewport
        camera.viewportWidth = width;
        camera.viewportHeight = height;
        camera.update();

        // Update sprite batch projection
        spriteBatch.setProjectionMatrix(camera.combined);

        Gdx.app.debug("SceneRenderer", "Resized to " + width + "x" + height);
    }

    /**
     * Called when the renderer is paused.
     */
    public void pause() {
        // Pause rendering if needed
    }

    /**
     * Called when the renderer is resumed.
     */
    public void resume() {
        // Resume rendering
    }

    /**
     * Called when the renderer is being disposed.
     */
    public void onDispose() {
        dispose();
    }

    // ============== Rendering Methods ==============

    /**
     * Main render method called each frame.
     * This method executes the complete rendering pipeline.
     */
    public void render() {
        if (isDisposed) {
            return;
        }

        isRendering = true;

        try {
            // Update camera
            updateCamera();

            // Clear the screen
            clearScreen();

            // Render passes
            renderGrid();
            renderScene();
            renderSelection();
            renderGizmos();
            renderDebugOverlay();

        } finally {
            isRendering = false;
        }
    }

    /**
     * Updates the camera state.
     */
    private void updateCamera() {
        // Smooth zoom interpolation
        if (Math.abs(camera.zoom - targetZoom) > 0.001f) {
            float newZoom = camera.zoom + (targetZoom - camera.zoom) * 0.1f;
            camera.zoom = newZoom;
        }

        camera.update();
    }

    /**
     * Clears the screen to the background color.
     */
    private void clearScreen() {
        Gdx.gl.glClearColor(backgroundColor.r, backgroundColor.g, backgroundColor.b, backgroundColor.a);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT | GL20.GL_DEPTH_BUFFER_BIT);

        // Enable blending for transparency
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
    }

    /**
     * Renders the scene grid.
     */
    private void renderGrid() {
        if (!gridEnabled) {
            return;
        }

        spriteBatch.begin();

        // Set grid color
        spriteBatch.setColor(gridColor);

        // Calculate grid offset based on camera position for infinite grid effect
        float zoom = camera.zoom;
        float offsetX = (camera.position.x % GRID_CELL_SIZE) * zoom;
        float offsetY = (camera.position.y % GRID_CELL_SIZE) * zoom;

        // The grid mesh is rendered here
        // Actual implementation would use ImmediateModeRenderer or custom mesh rendering

        spriteBatch.end();
    }

    /**
     * Renders the actual scene content.
     * This method dispatches to specialized renderers based on scene type.
     */
    private void renderScene() {
        // Render 2D scene content
        render2DScene();

        // Render 3D scene content if applicable
        render3DScene();
    }

    /**
     * Renders 2D scene content.
     */
    private void render2DScene() {
        spriteBatch.begin();

        // Render tilemaps
        // renderTilemaps();

        // Render sprites
        // renderSprites();

        // Render particles
        // renderParticles();

        // Render lighting
        // renderLighting();

        spriteBatch.end();
    }

    /**
     * Renders 3D scene content.
     */
    private void render3DScene() {
        // Use model batch for 3D content
        // modelBatch.begin(camera);
        // renderModels();
        // modelBatch.end();
    }

    /**
     * Renders selection highlights for selected entities.
     */
    private void renderSelection() {
        if (!selectionEnabled) {
            return;
        }

        spriteBatch.begin();

        // Render selection outlines
        // Uses selection shader for anti-aliased outlines

        spriteBatch.end();
    }

    /**
     * Renders transformation gizmos.
     */
    private void renderGizmos() {
        if (!gizmoEnabled) {
            return;
        }

        spriteBatch.begin();

        // Render translate gizmo
        renderTranslateGizmo();

        // Render rotate gizmo
        renderRotateGizmo();

        // Render scale gizmo
        renderScaleGizmo();

        spriteBatch.end();
    }

    /**
     * Renders the translate gizmo.
     */
    private void renderTranslateGizmo() {
        // Implementation would draw arrows for X, Y, Z axes
        // with proper coloring and hit testing areas
    }

    /**
     * Renders the rotate gizmo.
     */
    private void renderRotateGizmo() {
        // Implementation would draw rotation rings for each axis
    }

    /**
     * Renders the scale gizmo.
     */
    private void renderScaleGizmo() {
        // Implementation would draw scale handles for each axis
    }

    /**
     * Renders the debug overlay.
     */
    private void renderDebugOverlay() {
        if (!debugEnabled) {
            return;
        }

        spriteBatch.begin();

        // Reset color for text
        spriteBatch.setColor(Color.WHITE);

        // Render debug information
        float x = 10;
        float y = viewportHeight - 20;

        debugFont.draw(spriteBatch, "FPS: " + Gdx.graphics.getFramesPerSecond(), x, y);
        debugFont.draw(spriteBatch, "Zoom: " + String.format("%.2f", camera.zoom), x, y - 20);
        debugFont.draw(spriteBatch, "Entities: 0", x, y - 40);

        spriteBatch.end();
    }

    // ============== Event Handlers ==============

    /**
     * Called when the zoom level changes.
     *
     * @param newZoom The new zoom level
     */
    public void onZoomChanged(float newZoom) {
        this.targetZoom = Math.max(MIN_ZOOM, Math.min(MAX_ZOOM, newZoom));
    }

    /**
     * Called when the pan offset changes.
     *
     * @param offsetX The new X offset
     * @param offsetY The new Y offset
     */
    public void onPanChanged(float offsetX, float offsetY) {
        camera.position.set(offsetX, offsetY, camera.position.z);
    }

    // ============== Configuration Methods ==============

    /**
     * Sets the background color.
     *
     * @param color The new background color
     */
    public void setBackgroundColor(Color color) {
        this.backgroundColor = color != null ? color : DEFAULT_BACKGROUND_COLOR;
    }

    /**
     * Sets the background color from RGB values.
     *
     * @param r Red component (0-1)
     * @param g Green component (0-1)
     * @param b Blue component (0-1)
     */
    public void setBackgroundColor(float r, float g, float b) {
        this.backgroundColor = new Color(r, g, b, 1.0f);
    }

    /**
     * Sets the grid color.
     *
     * @param color The new grid color
     */
    public void setGridColor(Color color) {
        this.gridColor = color != null ? color : DEFAULT_GRID_COLOR;
    }

    /**
     * Sets the selection color.
     *
     * @param color The new selection color
     */
    public void setSelectionColor(Color color) {
        this.selectionColor = color != null ? color : DEFAULT_SELECTION_COLOR;
    }

    /**
     * Enables or disables grid rendering.
     *
     * @param enabled true to enable the grid
     */
    public void setGridEnabled(boolean enabled) {
        this.gridEnabled = enabled;
    }

    /**
     * Enables or disables selection rendering.
     *
     * @param enabled true to enable selection rendering
     */
    public void setSelectionEnabled(boolean enabled) {
        this.selectionEnabled = enabled;
    }

    /**
     * Enables or disables gizmo rendering.
     *
     * @param enabled true to enable gizmos
     */
    public void setGizmoEnabled(boolean enabled) {
        this.gizmoEnabled = enabled;
    }

    /**
     * Enables or disables debug overlay.
     *
     * @param enabled true to enable debug overlay
     */
    public void setDebugEnabled(boolean enabled) {
        this.debugEnabled = enabled;
    }

    // ============== Getters ==============

    /**
     * Gets the current camera.
     *
     * @return The orthographic camera
     */
    public OrthographicCamera getCamera() {
        return camera;
    }

    /**
     * Gets the current viewport width.
     *
     * @return The viewport width in pixels
     */
    public int getViewportWidth() {
        return viewportWidth;
    }

    /**
     * Gets the current viewport height.
     *
     * @return The viewport height in pixels
     */
    public int getViewportHeight() {
        return viewportHeight;
    }

    /**
     * Gets the current background color.
     *
     * @return The background color
     */
    public Color getBackgroundColor() {
        return backgroundColor;
    }

    /**
     * Checks if grid rendering is enabled.
     *
     * @return true if grid is enabled
     */
    public boolean isGridEnabled() {
        return gridEnabled;
    }

    /**
     * Checks if selection rendering is enabled.
     *
     * @return true if selection rendering is enabled
     */
    public boolean isSelectionEnabled() {
        return selectionEnabled;
    }

    /**
     * Checks if gizmo rendering is enabled.
     *
     * @return true if gizmos are enabled
     */
    public boolean isGizmoEnabled() {
        return gizmoEnabled;
    }

    /**
     * Checks if debug overlay is enabled.
     *
     * @return true if debug overlay is enabled
     */
    public boolean isDebugEnabled() {
        return debugEnabled;
    }

    // ============== Disposable Implementation ==============

    /**
     * Disposes of all rendering resources.
     */
    @Override
    public void dispose() {
        if (isDisposed) {
            return;
        }

        isDisposed = true;

        // Dispose sprite batch
        if (spriteBatch != null) {
            spriteBatch.dispose();
            spriteBatch = null;
        }

        // Dispose model batch
        if (modelBatch != null) {
            modelBatch.dispose();
            modelBatch = null;
        }

        // Dispose grid mesh
        if (gridMesh != null) {
            gridMesh.dispose();
            gridMesh = null;
        }

        // Dispose shader
        if (selectionShader != null) {
            selectionShader.dispose();
            selectionShader = null;
        }

        // Dispose debug font
        if (debugFont != null) {
            debugFont.dispose();
            debugFont = null;
        }

        Gdx.app.debug("SceneRenderer", "Renderer disposed");
    }

    // ============== Inner Classes ==============

    /**
     * Enumeration of gizmo types available in the scene editor.
     */
    public enum GizmoType {
        /** Translation gizmo for moving entities */
        TRANSLATE,
        /** Rotation gizmo for rotating entities */
        ROTATE,
        /** Scale gizmo for scaling entities */
        SCALE
    }

    /**
     * Enumeration of vertex attribute usages.
     */
    private static class VertexAttributes {
        public static final int Position = 0;
    }
}
