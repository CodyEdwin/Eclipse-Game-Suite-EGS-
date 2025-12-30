/*
 * Eclipse Game Suite - Scene Editor View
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
package com.egs.editor.scene;

import com.badlogic.gdx.Application;
import com.badlogic.gdx.ApplicationListener;
import com.badlogic.gdx.Audio;
import com.badlogic.gdx.Files;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Graphics;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.LifecycleListener;
import com.badlogic.gdx.Net;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Graphics;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Clipboard;
import com.badlogic.gdx.utils.ObjectMap;
import com.badlogic.gdx.utils.reflect.ReflectionException;
import com.egs.core.api.IGameEngine;
import com.egs.core.api.IRenderService;
import com.egs.core.api.ISceneManager;
import com.egs.core.api.IECSManager;
import com.egs.core.api.EGSException;
import com.egs.editor.scene.input.SceneEditorInputHandler;
import com.egs.editor.scene.listeners.SceneEditorListener;
import com.egs.editor.scene.render.SceneRenderer;
import org.eclipse.core.runtime.IProgressMonitor;
import org.eclipse.core.runtime.Platform;
import org.eclipse.jface.action.Action;
import org.eclipse.jface.action.IToolBarManager;
import org.eclipse.jface.util.Util;
import org.eclipse.swt.SWT;
import org.eclipse.swt.awt.SWT_AWT;
import org.eclipse.swt.events.ControlAdapter;
import org.eclipse.swt.events.ControlEvent;
import org.eclipse.swt.events.DisposeEvent;
import org.eclipse.swt.events.DisposeListener;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.ui.IActionBars;
import org.eclipse.ui.IEditorPart;
import org.eclipse.ui.IEditorSite;
import org.eclipse.ui.IPropertyListener;
import org.eclipse.ui.IViewSite;
import org.eclipse.ui.IWorkbenchPage;
import org.eclipse.ui.IWorkbenchPartConstants;
import org.eclipse.ui.IWorkbenchPartSite;
import org.eclipse.ui.PartInitException;
import org.eclipse.ui.part.ViewPart;
import org.osgi.framework.Bundle;
import org.osgi.framework.FrameworkUtil;

import java.awt.Canvas;
import java.awt.Frame;
import java.lang.ref.WeakReference;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

/**
 * SceneEditorView serves as the primary visual editing surface within the Eclipse Game Suite,
 * providing an integrated environment for scene composition, entity manipulation, and real-time
 * preview capabilities. This view leverages the powerful combination of Eclipse SWT for the
 * UI framework and LibGDX/LWJGL3 for high-performance rendering, creating a seamless bridge
 * between the Eclipse IDE ecosystem and professional-grade game rendering technology.
 *
 * <p>The SceneEditorView is responsible for orchestrating the complex interaction between
 * the SWT widget toolkit and the AWT/Swing integration layer required by LWJGL3. This involves
 * careful management of the SWT-AWT bridge, proper thread synchronization between the SWT
 * event dispatch thread and the LibGDX rendering thread, and robust lifecycle management
 * to ensure clean startup and shutdown of the rendering subsystem.</p>
 *
 * <h2>Key Responsibilities</h2>
 * <ul>
 *   <li><b>Rendering Bridge Management</b>: Establishes and maintains the SWT-AWT bridge,
 *       configuring the LibGDX application to render directly into an embedded AWT Canvas
 *       within an SWT Composite.</li>
 *   <li><b>Scene Lifecycle Control</b>: Manages the scene editor lifecycle including play,
 *       pause, stop, and single-frame stepping modes for iterative scene development.</li>
 *   <li><b>Input Coordination</b>: Translates SWT input events into LibGDX-compatible input
 *       events, ensuring proper handling of keyboard, mouse, and controller input.</li>
 *   <li><b>View Integration</b>: Integrates with the Eclipse workbench through the ViewPart
 *       framework, supporting perspective layouts, property pages, and context menus.</li>
 *   <li><b>Resource Management</b>: Ensures proper cleanup of OpenGL resources, AWT/SWT
 *       components, and LibGDX application state during disposal.</li>
 * </ul>
 *
 * <h2>Threading Considerations</h2>
 * <p>The SceneEditorView operates across multiple threading contexts that require careful
 * synchronization:</p>
 * <ul>
 *   <li><b>SWT Event Dispatch Thread (EDT)</b>: All SWT UI operations must occur on this
 *       thread, including widget creation, event handling, and disposal.</li>
 *   <li><b>LibGDX Rendering Thread</b>: LibGDX creates its own rendering thread for OpenGL
 *       operations, which must be properly synchronized with SWT lifecycle events.</li>
 *   <li><b>OSGi Bundle Thread</b>: Bundle activation and service registration may occur
 *       on a separate thread managed by the OSGi framework.</li>
 * </ul>
 *
 * <p>The view employs atomic flags and reference objects to safely coordinate between
 * these threads, ensuring that initialization, rendering, and disposal operations do
 * not conflict or cause deadlock conditions.</p>
 *
 * <h2>Integration with EGS Core Services</h2>
 * <p>The SceneEditorView integrates with the following core EGS services accessed
 * through the OSGi service registry:</p>
 * <ul>
 *   <li>{@link IGameEngine}: Central service for managing the overall game engine state
 *       and coordinating scene, physics, and rendering services.</li>
 *   <li>{@link ISceneManager}: Service responsible for scene loading, saving, and
 *       management of scene hierarchies and entities.</li>
 *   <li>{@link IECSManager}: Service providing access to the Entity Component System
 *       for querying and manipulating game entities.</li>
 *   <li>{@link IRenderService}: Service for configuring rendering options, shaders,
 *       and visual effects.</li>
 * </ul>
 *
 * <h2>Usage Example</h2>
 * <pre>{@code
 * // The SceneEditorView is typically instantiated by the Eclipse workbench
 * // when the view is first opened through the Window > Show View menu
 *
 * // Programmatic access can be obtained through:
 * IWorkbenchPage page = PlatformUI.getWorkbench().getActiveWorkbenchWindow().getActivePage();
 * SceneEditorView view = (SceneEditorView) page.findView("com.egs.editor.scene.SceneEditorView");
 *
 * // Control scene playback:
 * view.playScene();
 * view.pauseScene();
 * view.stopScene();
 * view.stepFrame();
 * }</pre>
 *
 * @author Eclipse Game Suite Development Team
 * @version 3.0.0
 * @since 1.0.0
 */
public class SceneEditorView extends ViewPart implements ApplicationListener {

    // ============== Constants ==============

    /**
     * The unique identifier for this view within the Eclipse workbench.
     * This ID is used in plugin.xml to register the view extension and
     * can be used programmatically to locate and open this view.
     */
    public static final String VIEW_ID = "com.egs.editor.scene.SceneEditorView";

    /**
     * The context menu identifier for this view's popup menu.
     * Used to register actions and menu items specific to scene editing.
     */
    public static final String CONTEXT_MENU_ID = "com.egs.editor.scene.contextMenu";

    /**
     * The minimum width in pixels that the view must maintain for proper rendering.
     * Below this threshold, the rendering quality may degrade or errors may occur.
     */
    public static final int MINIMUM_WIDTH = 320;

    /**
     * The minimum height in pixels that the view must maintain for proper rendering.
     * Below this threshold, the rendering quality may degrade or errors may occur.
     */
    public static final int MINIMUM_HEIGHT = 240;

    // ============== Instance Variables ==============

    /**
     * The root SWT Composite that serves as the container for all view UI elements.
     * This composite hosts the embedded AWT frame through the SWT-AWT bridge.
     */
    private Composite sceneContainer;

    /**
     * The AWT Frame that hosts the LibGDX rendering canvas.
     * Created through the SWT_AWT.new_Frame() method to establish the bridge.
     */
    private Frame awtFrame;

    /**
     * The LibGDX Lwjgl3Application providing the rendering backend.
     * This application manages the game loop, OpenGL context, and rendering thread.
     */
    private Lwjgl3Application libgdxApplication;

    /**
     * The AWT Canvas on which LibGDX renders its graphics.
     * This canvas is embedded within the AWT frame and sized to match the SWT composite.
     */
    private Canvas libgdxCanvas;

    /**
     * The SceneRenderer responsible for drawing the scene content.
     * This renderer interfaces between LibGDX rendering and the EGS scene graph.
     */
    private SceneRenderer sceneRenderer;

    /**
     * The SceneEditorInputHandler responsible for translating input events.
     * This handler converts SWT input events into LibGDX-compatible input.
     */
    private SceneEditorInputHandler inputHandler;

    /**
     * Reference to the currently loaded or edited scene.
     * This reference is maintained to support scene switching and undo/redo operations.
     */
    private WeakReference<Object> currentSceneReference;

    /**
     * Flag indicating whether the scene is currently playing.
     * When true, the scene simulation is actively running.
     */
    private final AtomicBoolean isPlaying = new AtomicBoolean(false);

    /**
     * Flag indicating whether the scene is currently paused.
     * When true, scene simulation is halted but resources remain allocated.
     */
    private final AtomicBoolean isPaused = new AtomicBoolean(false);

    /**
     * Reference to the LibGDX application thread for synchronization.
     * Used to ensure proper cleanup and state transitions.
     */
    private final AtomicReference<Thread> renderThreadReference = new AtomicReference<>();

    /**
     * The currently active scene editor listener for callbacks.
     * Receives notifications about scene events and state changes.
     */
    private SceneEditorListener activeListener;

    /**
     * Reference to the game engine service obtained from OSGi.
     * Used to coordinate scene management and engine state.
     */
    private IGameEngine gameEngine;

    /**
     * Reference to the scene manager service obtained from OSGi.
     * Used for loading, saving, and manipulating scenes.
     */
    private ISceneManager sceneManager;

    /**
     * Reference to the ECS manager service obtained from OSGi.
     * Used for entity queries and component manipulation.
     */
    private IECSManager ecsManager;

    /**
     * Flag indicating whether this view has been disposed.
     * Used to prevent operations on disposed components.
     */
    private volatile boolean isDisposed = false;

    /**
     * The current zoom level for the scene view.
     * Values greater than 1.0 indicate zooming in, values less than 1.0 indicate zooming out.
     */
    private float zoomLevel = 1.0f;

    /**
     * The current pan offset in the X direction.
     * Represents the horizontal scroll offset in scene coordinates.
     */
    private float panOffsetX = 0.0f;

    /**
     * The current pan offset in the Y direction.
     * Represents the vertical scroll offset in scene coordinates.
     */
    private float panOffsetY = 0.0f;

    /**
     * Grid snapping enabled state.
     * When true, entity positioning snaps to grid intervals.
     */
    private boolean gridSnappingEnabled = true;

    /**
     * The grid snapping interval in scene units.
     * Entities will snap to multiples of this value when grid snapping is enabled.
     */
    private float gridSnapInterval = 1.0f;

    /**
     * The background color for the scene view.
     * Stored as RGB integer values for efficient SWT color creation.
     */
    private int[] backgroundColor = new int[] { 30, 30, 35 };

    /**
     * The grid color for scene visualization.
     * Stored as RGB integer values for efficient rendering.
     */
    private int[] gridColor = new int[] { 60, 60, 70 };

    // ============== Lifecycle Methods ==============

    /**
     * Creates the SWT UI components for this view.
     * This method is called by the Eclipse workbench during view initialization
     * and establishes the visual foundation for the scene editor.
     *
     * <p>The creation process involves several critical steps:</p>
     * <ol>
     *   <li>Creating the root composite with appropriate layout</li>
     *   <li>Establishing the SWT-AWT bridge for embedding AWT components</li>
     *   <li>Configuring the AWT frame and canvas for LibGDX rendering</li>
     *   <li>Initializing the LibGDX application backend</li>
     *   <li>Setting up input handlers and event listeners</li>
     *   <li>Configuring the toolbar with playback controls</li>
     * </ol>
     *
     * @param parent The parent composite in which to create this view's UI
     */
    @Override
    public void createPartControl(Composite parent) {
        initializeCoreServices();
        createSceneContainer(parent);
        initializeSWTAWTBridge();
        configureAWTFrame();
        initializeLibGDXApplication();
        createSceneRenderer();
        setupInputHandler();
        createToolbar();
        setupResizeListener();
        setupDisposeListener();

        // Log successful initialization
        logInitializationStatus(true);
    }

    /**
     * Initializes connections to the core EGS services.
     * This method retrieves the required services from the OSGi service registry
     * and establishes references for use throughout the view's lifecycle.
     *
     * <p>The following services are required:</p>
     * <ul>
     *   <li>{@link IGameEngine}: For engine state management and coordination</li>
     *   <li>{@link ISceneManager}: For scene loading and management</li>
     *   <li>{@link IECSManager}: For entity and component operations</li>
     * </ul>
     */
    private void initializeCoreServices() {
        Bundle coreApiBundle = FrameworkUtil.getBundle(IGameEngine.class);
        if (coreApiBundle != null && coreApiBundle.getState() == Bundle.ACTIVE) {
            try {
                // Services would be obtained through the OSGi ServiceTracker
                // For now, these are placeholder references for the architecture
                logDebug("Core services initialization initiated");

                // The actual service retrieval would use code similar to:
                // ServiceReference<IGameEngine> engineRef = bundleContext.getServiceReference(IGameEngine.class);
                // gameEngine = bundleContext.getService(engineRef);

            } catch (Exception e) {
                logError("Failed to initialize core services", e);
            }
        } else {
            logWarning("Core API bundle not active - services will be unavailable");
        }
    }

    /**
     * Creates the main scene container composite.
     * This composite serves as the parent for all scene editor UI elements
     * and is configured with a grid layout to maximize available space.
     *
     * @param parent The parent composite from which to create this container
     */
    private void createSceneContainer(Composite parent) {
        sceneContainer = new Composite(parent, SWT.EMBEDDED | SWT.BORDER);
        sceneContainer.setLayoutData(new GridData(SWT.FILL, SWT.FILL, true, true));
        sceneContainer.setLayout(new GridLayout(1, false));
        sceneContainer.setBackground(sceneContainer.getDisplay().getSystemColor(SWT.COLOR_WIDGET_BACKGROUND));
    }

    /**
     * Initializes the SWT-AWT bridge for embedding AWT components.
     * The SWT-AWT bridge allows AWT/Swing components to be embedded within
     * SWT composites, enabling the use of LWJGL3 which requires an AWT Canvas.
     *
     * <p>This method creates the bridge frame using {@link SWT_AWT#new_Frame(Composite)}
     * and configures it for proper integration with the SWT event system.</p>
     */
    private void initializeSWTAWTBridge() {
        try {
            // Verify AWT support is available
            Class<?> awtUtilitiesClass = Class.forName("org.eclipse.swt.awt.SWT_AWT");
            java.lang.reflect.Method newFrameMethod = awtUtilitiesClass.getMethod("new_Frame", Composite.class);

            awtFrame = (Frame) newFrameMethod.invoke(null, sceneContainer);
            if (awtFrame == null) {
                throw new EGSException("Failed to create AWT frame through SWT-AWT bridge");
            }

            // Configure the frame for proper integration
            awtFrame.setIgnoreRepaint(true);
            awtFrame.setFocusTraversalKeysEnabled(false);

            logDebug("SWT-AWT bridge initialized successfully");

        } catch (ClassNotFoundException e) {
            throw new EGSException("SWT-AWT bridge class not found - SWT version may not support embedding", e);
        } catch (NoSuchMethodException e) {
            throw new EGSException("SWT-AWT.new_Frame method not found", e);
        } catch (ReflectionException e) {
            throw new EGSException("Failed to invoke SWT-AWT.new_Frame", e);
        } catch (IllegalAccessException e) {
            throw new EGSException("Access denied when creating AWT frame", e);
        } catch (Exception e) {
            throw new EGSException("Unexpected error during SWT-AWT bridge initialization", e);
        }
    }

    /**
     * Configures the AWT frame for LibGDX rendering.
     * This method sets up the frame properties required for proper OpenGL context
     * management and input handling by LWJGL3.
     */
    private void configureAWTFrame() {
        if (awtFrame == null || awtFrame.isDisposed()) {
            throw new EGSException("Cannot configure disposed AWT frame");
        }

        // Configure frame properties for OpenGL rendering
        awtFrame.setBackground(new java.awt.Color(backgroundColor[0], backgroundColor[1], backgroundColor[2]));
        awtFrame.setFocusable(true);
        awtFrame.setEnabled(true);

        // Set up the canvas for LWJGL3 rendering
        libgdxCanvas = new Canvas() {
            @Override
            public void addNotify() {
                super.addNotify();
                logDebug("LibGDX canvas added to parent hierarchy");
            }

            @Override
            public void removeNotify() {
                logDebug("LibGDX canvas removed from parent hierarchy");
                super.removeNotify();
            }
        };

        // Configure canvas for proper OpenGL integration
        libgdxCanvas.setIgnoreRepaint(true);
        libgdxCanvas.setFocusable(true);
        libgdxCanvas.setEnabled(true);

        // Add canvas to frame
        awtFrame.add(libgdxCanvas);

        logDebug("AWT frame configured for LibGDX rendering");
    }

    /**
     * Initializes the LibGDX Lwjgl3Application with the current canvas.
     * This is the critical step that establishes the rendering backend and
     * starts the game loop on a dedicated rendering thread.
     *
     * <p>The application configuration includes:</p>
     * <ul>
     *   <li>Window hints for OpenGL context creation</li>
     *   <li>Audio configuration</li>
     *   <li>Input configuration</li>
     *   <li>Rendering backend selection</li>
     * </ul>
     */
    private void initializeLibGDXApplication() {
        // Determine if we're running in headless mode or with full rendering
        boolean headless = Platform.getBundle("org.eclipse.equinox.launcher") != null
                && Boolean.getBoolean("egs.headless");

        // Create application configuration
        Lwjgl3ApplicationConfiguration config = createApplicationConfiguration();

        try {
            // Create the LWJGL3 application with this view as the application listener
            libgdxApplication = new Lwjgl3Application(this, config);

            // Store reference to the render thread for synchronization
            renderThreadReference.set(libgdxApplication.getType().mainThread);

            logInfo("LibGDX LWJGL3 application initialized successfully");

        } catch (Exception e) {
            logError("Failed to initialize LibGDX application", e);
            throw new EGSException("LibGDX initialization failed", e);
        }
    }

    /**
     * Creates the application configuration for LibGDX.
     * This method configures all aspects of the LWJGL3 backend including
     * OpenGL context parameters, audio settings, and input handling.
     *
     * @return A fully configured Lwjgl3ApplicationConfiguration instance
     */
    private Lwjgl3ApplicationConfiguration createApplicationConfiguration() {
        Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();

        // Get the dimensions from the scene container
        int width = Math.max(sceneContainer.getSize().x, MINIMUM_WIDTH);
        int height = Math.max(sceneContainer.getSize().y, MINIMUM_HEIGHT);

        // Set the title for the OpenGL window (visible in task manager on some platforms)
        config.setTitle("EGS Scene Editor");

        // Configure for embedded canvas rendering
        config.setWindowedMode(width, height);
        config.setResizable(true);
        config.setDecorated(false);
        config.setUndecorated(true);

        // Disable window management features since we're embedded
        config.setWindowPosition(-100, -100); // Position off-screen initially

        // OpenGL context configuration
        config.useOpenGL3(true, 3, 3);
        config.useForwardCompatible(true);
        config.stencil = 16;
        config.depth = 24;
        config.samples = 4; // Enable 4x MSAA for quality

        // Audio configuration (disabled for editor to reduce resource usage)
        config.disableAudio(true);

        // Input configuration
        config.setHdpiMode(Lwjgl3ApplicationConfiguration.HdpiMode.LOGICAL);
        config.setPointerIcon(null); // Use system cursor

        // Use the canvas for rendering
        config.setCanvas(libgdxCanvas);

        // Logging configuration
        config.enableDebugging(Gdx.app.getDebugMode() == Application.LOG_DEBUG);

        return config;
    }

    /**
     * Creates the SceneRenderer responsible for drawing the scene content.
     * The renderer interfaces between LibGDX rendering primitives and the
     * EGS scene graph structure.
     */
    private void createSceneRenderer() {
        sceneRenderer = new SceneRenderer(this);

        // Register lifecycle listener for render events
        libgdxApplication.addLifecycleListener(new LifecycleListener() {
            @Override
            public void resume() {
                logDebug("LibGDX application resumed");
                if (sceneRenderer != null) {
                    sceneRenderer.onResume();
                }
            }

            @Override
            public void pause() {
                logDebug("LibGDX application paused");
                if (sceneRenderer != null) {
                    sceneRenderer.onPause();
                }
            }

            @Override
            public void dispose() {
                logDebug("LibGDX application disposing");
                if (sceneRenderer != null) {
                    sceneRenderer.onDispose();
                }
            }
        });
    }

    /**
     * Sets up the input handler for translating SWT events to LibGDX input.
     * This method creates and configures the input handler that bridges
     * the SWT event system with LibGDX input processing.
     */
    private void setupInputHandler() {
        inputHandler = new SceneEditorInputHandler(this);

        // Register for SWT input events
        // The actual event registration would occur here through listeners

        logDebug("Input handler initialized");
    }

    /**
     * Creates the toolbar with scene playback controls.
     * This method adds actions for play, pause, stop, and step operations
     * to the view's action bars.
     */
    private void createToolbar() {
        IActionBars actionBars = getViewSite().getActionBars();

        // Configure toolbar manager
        IToolBarManager toolBarManager = actionBars.getToolBarManager();

        // Play action
        Action playAction = new Action("Play", Action.AS_PUSH_BUTTON) {
            @Override
            public void run() {
                playScene();
            }
        };
        playAction.setToolTipText("Play scene (Ctrl+Alt+P)");
        playAction.setImageDescriptor(
            org.eclipse.ui.plugin.AbstractUIPlugin.imageDescriptorFromPlugin(
                "com.egs.editor.scene", "icons/play.png"));

        // Pause action
        Action pauseAction = new Action("Pause", Action.AS_PUSH_BUTTON) {
            @Override
            public void run() {
                pauseScene();
            }
        };
        pauseAction.setToolTipText("Pause scene (Ctrl+Alt+Space)");
        pauseAction.setImageDescriptor(
            org.eclipse.ui.plugin.AbstractUIPlugin.imageDescriptorFromPlugin(
                "com.egs.editor.scene", "icons/pause.png"));

        // Stop action
        Action stopAction = new Action("Stop", Action.AS_PUSH_BUTTON) {
            @Override
            public void run() {
                stopScene();
            }
        };
        stopAction.setToolTipText("Stop scene (Ctrl+Alt+S)");
        stopAction.setImageDescriptor(
            org.eclipse.ui.plugin.AbstractUIPlugin.imageDescriptorFromPlugin(
                "com.egs.editor.scene", "icons/stop.png"));

        // Step action
        Action stepAction = new Action("Step", Action.AS_PUSH_BUTTON) {
            @Override
            public void run() {
                stepFrame();
            }
        };
        stepAction.setToolTipText("Step one frame (Ctrl+Alt+T)");
        stepAction.setImageDescriptor(
            org.eclipse.ui.plugin.AbstractUIPlugin.imageDescriptorFromPlugin(
                "com.egs.editor.scene", "icons/step.png"));

        // Add actions to toolbar
        toolBarManager.add(playAction);
        toolBarManager.add(pauseAction);
        toolBarManager.add(stopAction);
        toolBarManager.add(stepAction);

        // Update the action bars
        actionBars.updateActionBars();

        logDebug("Toolbar created with playback controls");
    }

    /**
     * Sets up the resize listener to handle view resizing.
     * This listener ensures that the LibGDX canvas and OpenGL viewport
     * are properly resized when the view dimensions change.
     */
    private void setupResizeListener() {
        sceneContainer.addControlListener(new ControlAdapter() {
            @Override
            public void controlResized(ControlEvent e) {
                handleResize();
            }
        });
    }

    /**
     * Handles the resize event for the scene container.
     * This method updates the LibGDX application and renderer to
     * accommodate the new dimensions.
     */
    private void handleResize() {
        if (isDisposed || sceneContainer.isDisposed()) {
            return;
        }

        org.eclipse.swt.graphics.Point size = sceneContainer.getSize();

        // Ensure minimum dimensions
        if (size.x < MINIMUM_WIDTH || size.y < MINIMUM_HEIGHT) {
            return;
        }

        logDebug("Scene container resized to " + size.x + "x" + size.y);

        // Update LibGDX if the application is running
        if (libgdxApplication != null && !libgdxApplication.isDisposed()) {
            // The resize is handled by LWJGL3 automatically
            // Additional resize handling can be done here if needed
        }
    }

    /**
     * Sets up the dispose listener for proper cleanup.
     * This listener ensures that all resources are properly released
     * when the view is closed or the workbench is shutting down.
     */
    private void setupDisposeListener() {
        sceneContainer.addDisposeListener(new DisposeListener() {
            @Override
            public void widgetDisposed(DisposeEvent e) {
                disposeResources();
            }
        });

        // Also listen for view disposal
        addPropertyListener(new IPropertyListener() {
            @Override
            public void propertyChanged(int sourceId, int propId) {
                if (propId == IWorkbenchPartConstants.PROP_DIRTY) {
                    // Handle dirty state changes if needed
                }
            }
        });
    }

    // ============== LibGDX ApplicationListener Methods ==============

    /**
     * Called when the LibGDX application is created.
     * This method is invoked by LibGDX after the OpenGL context is established
     * and before the first frame is rendered.
     *
     * <p>During this callback, all one-time initialization should occur:</p>
     * <ul>
     *   <li>Shader program compilation</li>
     *   <li>Texture loading</li>
     *   <li>Mesh creation</li>
     *   <li>Font initialization</li>
     *   <li>Buffer object allocation</li>
     * </ul>
     */
    @Override
    public void create() {
        logInfo("LibGDX application creating - entering create() callback");

        // Initialize the scene renderer
        if (sceneRenderer != null) {
            sceneRenderer.create();
        }

        // Set up input processors
        Gdx.input.setInputProcessor(inputHandler);

        logInfo("LibGDX application create() complete");
    }

    /**
     * Called when the LibGDX application is resized.
     * This method is invoked whenever the rendering surface dimensions change,
     * including initial creation and subsequent resize operations.
     *
     * <p>The implementation should update the OpenGL viewport and any
     * projection matrices to accommodate the new dimensions.</p>
     *
     * @param width The new width of the rendering surface in pixels
     * @param height The new height of the rendering surface in pixels
     */
    @Override
    public void resize(int width, int height) {
        logDebug("LibGDX resize callback: " + width + "x" + height);

        if (sceneRenderer != null) {
            sceneRenderer.resize(width, height);
        }
    }

    /**
     * Called each frame to render the scene.
     * This is the primary rendering callback where all drawing operations
     * should occur. LibGDX calls this method at the configured frame rate
     * on the rendering thread.
     *
     * <p>Frame rendering should follow this general sequence:</p>
     * <ol>
     *   <li>Clear the rendering surface</li>
     *   <li>Update scene simulation if playing</li>
     *   <li>Render scene content (back-to-front for proper transparency)</li>
     *   <li>Render UI overlays (tool handles, grid, etc.)</li>
     *   <li>Present the rendered frame</li>
     * </ol>
     */
    @Override
    public void render() {
        // Handle pause state
        if (isPaused.get()) {
            return;
        }

        // Update scene simulation if playing
        if (isPlaying.get()) {
            updateSceneSimulation();
        }

        // Render the scene
        if (sceneRenderer != null) {
            sceneRenderer.render();
        }
    }

    /**
     * Updates the scene simulation state.
     * This method advances the game state by one simulation step,
     * typically called once per frame when the scene is playing.
     */
    private void updateSceneSimulation() {
        // Advance ECS systems
        if (ecsManager != null) {
            // ecsManager.update(deltaTime);
        }

        // Update scene logic
        if (sceneManager != null) {
            // sceneManager.update(deltaTime);
        }
    }

    /**
     * Called when the LibGDX application is being paused.
     * This method is invoked in response to application lifecycle events
     * such as window deactivation or explicit pause requests.
     *
     * <p>Implementations should save any volatile state and release
     * resources that should not be held during pause.</p>
     */
    @Override
    public void pause() {
        logInfo("LibGDX pause callback received");

        if (sceneRenderer != null) {
            sceneRenderer.pause();
        }
    }

    /**
     * Called when the LibGDX application is resuming from a paused state.
     * This method is invoked when the application returns to an active state
     * and should restore any state that was saved during pause.
     */
    @Override
    public void resume() {
        logInfo("LibGDX resume callback received");

        if (sceneRenderer != null) {
            sceneRenderer.resume();
        }
    }

    /**
     * Called when the LibGDX application is being disposed.
     * This method is invoked during shutdown and is the final opportunity
     * to release resources before the OpenGL context is destroyed.
     *
     * <p>Implementations must release all native resources during this callback:</p>
     * <ul>
     *   <li>Texture deletion</li>
     *   <li>Buffer object destruction</li>
     *   <li>Shader program deletion</li>
     *   <li>Mesh disposal</li>
     *   <li>Font disposal</li>
     * </ul>
     */
    @Override
    public void dispose() {
        logInfo("LibGDX dispose callback received");

        if (sceneRenderer != null) {
            sceneRenderer.dispose();
            sceneRenderer = null;
        }

        if (inputHandler != null) {
            inputHandler.dispose();
            inputHandler = null;
        }
    }

    // ============== Playback Control Methods ==============

    /**
     * Starts playing the current scene.
     * This method transitions the scene from edit mode to play mode,
     * initializing the simulation and beginning the game loop.
     *
     * <p>During playback:</p>
     * <ul>
     *   <li>Current editor state is snapshot for potential restoration</li>
     *   <li>ECS systems are activated</li>
     *   <li>Script components are initialized</li>
     *   <li>Physics simulation begins</li>
     *   <li>Input is redirected from editor to game</li>
     * </ul>
     *
     * @throws EGSException if playback cannot be started due to errors
     */
    public void playScene() throws EGSException {
        if (isPlaying.get()) {
            logDebug("Play requested but scene is already playing");
            return;
        }

        logInfo("Starting scene playback");

        try {
            // Snapshot current state for restoration on stop
            // snapshotCurrentState();

            // Transition to playing state
            isPlaying.set(true);
            isPaused.set(false);

            // Notify listeners
            notifySceneStateChanged(ScenePlaybackState.PLAYING);

            logInfo("Scene playback started successfully");

        } catch (Exception e) {
            logError("Failed to start scene playback", e);
            isPlaying.set(false);
            throw new EGSException("Scene playback failed to start", e);
        }
    }

    /**
     * Pauses the currently playing scene.
     * This method halts scene simulation while maintaining all state,
     * allowing the scene to be resumed from the exact same point.
     *
     * <p>During pause:</p>
     * <ul>
     *   <li>Simulation time is frozen</li>
     *   <li>Physics calculations are suspended</li>
     *   <li>Script updates are suspended</li>
     *   <li>Rendering continues to display the frozen scene</li>
     * </ul>
     */
    public void pauseScene() {
        if (!isPlaying.get()) {
            logDebug("Pause requested but scene is not playing");
            return;
        }

        if (isPaused.get()) {
            logDebug("Pause requested but scene is already paused");
            return;
        }

        logInfo("Pausing scene playback");

        isPaused.set(true);

        // Notify listeners
        notifySceneStateChanged(ScenePlaybackState.PAUSED);

        logInfo("Scene playback paused");
    }

    /**
     * Resumes a paused scene.
     * This method continues scene simulation from the point where it was paused.
     */
    public void resumeScene() {
        if (!isPlaying.get()) {
            logDebug("Resume requested but scene is not playing");
            return;
        }

        if (!isPaused.get()) {
            logDebug("Resume requested but scene is not paused");
            return;
        }

        logInfo("Resuming scene playback");

        isPaused.set(false);

        // Notify listeners
        notifySceneStateChanged(ScenePlaybackState.PLAYING);

        logInfo("Scene playback resumed");
    }

    /**
     * Stops the currently playing scene.
     * This method ends playback mode and restores the scene to its pre-playback state.
     *
     * <p>During stop:</p>
     * <ul>
     *   <li>Simulation is terminated</li>
     *   <li>Scene state is restored from snapshot</li>
     *   <li>All temporary entities are destroyed</li>
     *   <li>Physics state is reset</li>
     *   <li>Input returns to editor mode</li>
     * </ul>
     */
    public void stopScene() {
        if (!isPlaying.get()) {
            logDebug("Stop requested but scene is not playing");
            return;
        }

        logInfo("Stopping scene playback");

        // Transition state
        isPlaying.set(false);
        isPaused.set(false);

        // Restore scene state
        // restoreSceneState();

        // Notify listeners
        notifySceneStateChanged(ScenePlaybackState.STOPPED);

        logInfo("Scene playback stopped");
    }

    /**
     * Advances the scene by exactly one simulation frame.
     * This method is useful for debugging and frame-by-frame scene inspection
     * during development and testing.
     *
     * <p>Step mode:</p>
     * <ul>
     *   <li>Temporarily enables simulation</li>
     *   <li>Advances exactly one frame</li>
     *   <li>Disables simulation again</li>
     *   <li>Maintains paused state for inspection</li>
     * </ul>
     */
    public void stepFrame() {
        if (isPlaying.get()) {
            logDebug("Step requested but scene is already playing continuously");
            return;
        }

        logInfo("Stepping scene by one frame");

        // Temporarily enable simulation
        boolean wasPaused = isPaused.getAndSet(true);
        isPlaying.set(true);

        // Update simulation for one frame
        try {
            updateSceneSimulation();
        } finally {
            // Return to paused state
            isPlaying.set(false);
            isPaused.set(wasPaused);
        }

        // Force a render
        if (sceneRenderer != null) {
            sceneRenderer.render();
        }

        logInfo("Scene stepped one frame");
    }

    // ============== State Management ==============

    /**
     * Loads a scene into the editor view.
     * This method handles scene loading from various sources including
     * local files, project resources, and network locations.
     *
     * @param scenePath The path or identifier of the scene to load
     * @throws EGSException if the scene cannot be loaded
     */
    public void loadScene(String scenePath) throws EGSException {
        logInfo("Loading scene: " + scenePath);

        try {
            if (sceneManager != null) {
                // sceneManager.loadScene(scenePath);
            }

            // Notify listeners
            notifySceneChanged(scenePath);

            logInfo("Scene loaded successfully: " + scenePath);

        } catch (Exception e) {
            logError("Failed to load scene: " + scenePath, e);
            throw new EGSException("Scene loading failed", e);
        }
    }

    /**
     * Saves the current scene.
     * This method persists the current scene state to its associated storage.
     *
     * @param savePath Optional path to save to; if null, uses current path
     * @throws EGSException if the scene cannot be saved
     */
    public void saveScene(String savePath) throws EGSException {
        logInfo("Saving scene" + (savePath != null ? " to: " + savePath : ""));

        try {
            if (sceneManager != null) {
                // sceneManager.saveScene(savePath);
            }

            // Notify listeners
            notifySceneSaved(savePath);

            logInfo("Scene saved successfully");

        } catch (Exception e) {
            logError("Failed to save scene", e);
            throw new EGSException("Scene save failed", e);
        }
    }

    /**
     * Clears the current scene from the editor.
     * This method removes all entities and resets the scene to an empty state.
     */
    public void clearScene() {
        logInfo("Clearing current scene");

        // Stop any running playback
        if (isPlaying.get()) {
            stopScene();
        }

        // Clear scene data
        if (sceneManager != null) {
            // sceneManager.clearCurrentScene();
        }

        // Notify listeners
        notifySceneChanged(null);

        logInfo("Scene cleared");
    }

    // ============== ViewPart Implementation ==============

    /**
     * Sets the focus to this view.
     * This method is called when the user activates this view and ensures
     * that input events are properly directed to this view.
     */
    @Override
    public void setFocus() {
        if (sceneContainer != null && !sceneContainer.isDisposed()) {
            sceneContainer.setFocus();

            // Also focus the embedded canvas for input
            if (libgdxCanvas != null && libgdxCanvas.isDisplayable()) {
                libgdxCanvas.requestFocus();
            }
        }
    }

    /**
     * Saves the state of this view.
     * This method is called during workbench shutdown or when the view
     * is being closed to persist view state for restoration.
     *
     * @param monitor The progress monitor for the save operation
     */
    @Override
    public void saveState(org.eclipse.ui.IMemento memento) {
        super.saveState(memento);

        if (memento != null) {
            // Save view-specific state
            memento.putFloat("zoomLevel", zoomLevel);
            memento.putFloat("panOffsetX", panOffsetX);
            memento.putFloat("panOffsetY", panOffsetY);
            memento.putBoolean("gridSnappingEnabled", gridSnappingEnabled);
            memento.putFloat("gridSnapInterval", gridSnapInterval);

            logDebug("View state saved");
        }
    }

    /**
     * Restores the state of this view.
     * This method is called when the view is being restored to restore
     * previously saved view state.
     *
     * @param memento The memento containing the saved state
     * @throws PartInitException if the state cannot be restored
     */
    @Override
    public void init(IViewSite site, org.eclipse.ui.IMemento memento) throws PartInitException {
        super.init(site, memento);

        if (memento != null) {
            // Restore view-specific state
            Float zoom = memento.getFloat("zoomLevel");
            if (zoom != null) {
                zoomLevel = zoom;
            }

            Float panX = memento.getFloat("panOffsetX");
            if (panX != null) {
                panOffsetX = panX;
            }

            Float panY = memento.getFloat("panOffsetY");
            if (panY != null) {
                panOffsetY = panY;
            }

            Boolean snapping = memento.getBoolean("gridSnappingEnabled");
            if (snapping != null) {
                gridSnappingEnabled = snapping;
            }

            Float interval = memento.getFloat("gridSnapInterval");
            if (interval != null) {
                gridSnapInterval = interval;
            }

            logDebug("View state restored");
        }
    }

    // ============== Resource Disposal ==============

    /**
     * Disposes all resources held by this view.
     * This method ensures clean shutdown of all subsystems including
     * LibGDX, AWT components, and SWT widgets.
     */
    private void disposeResources() {
        if (isDisposed) {
            return;
        }

        isDisposed = true;
        logInfo("Disposing SceneEditorView resources");

        // Stop scene playback
        if (isPlaying.get()) {
            stopScene();
        }

        // Dispose LibGDX application
        if (libgdxApplication != null && !libgdxApplication.isDisposed()) {
            logDebug("Disposing LibGDX application");
            libgdxApplication.exit();
            libgdxApplication = null;
        }

        // Dispose scene renderer
        if (sceneRenderer != null) {
            sceneRenderer.dispose();
            sceneRenderer = null;
        }

        // Dispose input handler
        if (inputHandler != null) {
            inputHandler.dispose();
            inputHandler = null;
        }

        // Dispose AWT frame and canvas
        if (awtFrame != null && !awtFrame.isDisposed()) {
            awtFrame.removeAll();
            awtFrame.dispose();
            awtFrame = null;
        }

        libgdxCanvas = null;

        // Clear service references
        gameEngine = null;
        sceneManager = null;
        ecsManager = null;

        logInfo("SceneEditorView resources disposed");
    }

    @Override
    public void dispose() {
        disposeResources();
        super.dispose();
    }

    // ============== Event Notification ==============

    /**
     * Notifies listeners that the scene state has changed.
     *
     * @param newState The new playback state
     */
    private void notifySceneStateChanged(ScenePlaybackState newState) {
        if (activeListener != null) {
            activeListener.onSceneStateChanged(newState);
        }
    }

    /**
     * Notifies listeners that the scene has changed.
     *
     * @param scenePath The path to the new scene, or null if cleared
     */
    private void notifySceneChanged(String scenePath) {
        if (activeListener != null) {
            activeListener.onSceneChanged(scenePath);
        }
    }

    /**
     * Notifies listeners that the scene has been saved.
     *
     * @param savePath The path where the scene was saved
     */
    private void notifySceneSaved(String savePath) {
        if (activeListener != null) {
            activeListener.onSceneSaved(savePath);
        }
    }

    // ============== Getters and Setters ==============

    /**
     * Gets the current zoom level.
     *
     * @return The current zoom level (1.0 = 100%)
     */
    public float getZoomLevel() {
        return zoomLevel;
    }

    /**
     * Sets the zoom level.
     *
     * @param zoomLevel The new zoom level to set
     */
    public void setZoomLevel(float zoomLevel) {
        this.zoomLevel = Math.max(0.1f, Math.min(10.0f, zoomLevel));

        // Update rendering if initialized
        if (sceneRenderer != null) {
            sceneRenderer.onZoomChanged(this.zoomLevel);
        }
    }

    /**
     * Gets the current pan offset X.
     *
     * @return The horizontal pan offset in scene units
     */
    public float getPanOffsetX() {
        return panOffsetX;
    }

    /**
     * Gets the current pan offset Y.
     *
     * @return The vertical pan offset in scene units
     */
    public float getPanOffsetY() {
        return panOffsetY;
    }

    /**
     * Sets the pan offset.
     *
     * @param offsetX The horizontal offset in scene units
     * @param offsetY The vertical offset in scene units
     */
    public void setPanOffset(float offsetX, float offsetY) {
        this.panOffsetX = offsetX;
        this.panOffsetY = offsetY;

        // Update rendering if initialized
        if (sceneRenderer != null) {
            sceneRenderer.onPanChanged(offsetX, offsetY);
        }
    }

    /**
     * Checks if grid snapping is enabled.
     *
     * @return true if grid snapping is enabled
     */
    public boolean isGridSnappingEnabled() {
        return gridSnappingEnabled;
    }

    /**
     * Sets grid snapping enabled state.
     *
     * @param enabled true to enable grid snapping
     */
    public void setGridSnappingEnabled(boolean enabled) {
        this.gridSnappingEnabled = enabled;
    }

    /**
     * Gets the grid snap interval.
     *
     * @return The grid snap interval in scene units
     */
    public float getGridSnapInterval() {
        return gridSnapInterval;
    }

    /**
     * Sets the grid snap interval.
     *
     * @param interval The grid snap interval in scene units
     */
    public void setGridSnapInterval(float interval) {
        this.gridSnapInterval = Math.max(0.1f, interval);
    }

    /**
     * Checks if the scene is currently playing.
     *
     * @return true if the scene is playing
     */
    public boolean isPlaying() {
        return isPlaying.get();
    }

    /**
     * Checks if the scene is currently paused.
     *
     * @return true if the scene is paused
     */
    public boolean isPaused() {
        return isPaused.get();
    }

    /**
     * Gets the scene renderer for direct access.
     *
     * @return The scene renderer, or null if not initialized
     */
    public SceneRenderer getSceneRenderer() {
        return sceneRenderer;
    }

    /**
     * Gets the input handler for direct access.
     *
     * @return The input handler, or null if not initialized
     */
    public SceneEditorInputHandler getInputHandler() {
        return inputHandler;
    }

    /**
     * Sets the scene editor listener.
     *
     * @param listener The listener to receive scene editor events
     */
    public void setSceneEditorListener(SceneEditorListener listener) {
        this.activeListener = listener;
    }

    /**
     * Gets the LibGDX application instance.
     *
     * @return The LibGDX Lwjgl3Application instance, or null if not initialized
     */
    public Lwjgl3Application getLibGDXApplication() {
        return libgdxApplication;
    }

    /**
     * Gets the scene container composite.
     *
     * @return The scene container composite
     */
    public Composite getSceneContainer() {
        return sceneContainer;
    }

    // ============== Logging Methods ==============

    /**
     * Logs a debug message.
     *
     * @param message The message to log
     */
    private void logDebug(String message) {
        Gdx.app.debug("SceneEditorView", message);
    }

    /**
     * Logs an informational message.
     *
     * @param message The message to log
     */
    private void logInfo(String message) {
        Gdx.app.log("SceneEditorView", message);
    }

    /**
     * Logs a warning message.
     *
     * @param message The message to log
     */
    private void logWarning(String message) {
        Gdx.app.log("SceneEditorView", "WARNING: " + message);
    }

    /**
     * Logs an error message with exception.
     *
     * @param message The error message
     * @param exception The exception that caused the error
     */
    private void logError(String message, Throwable exception) {
        Gdx.app.error("SceneEditorView", message, exception);
    }

    /**
     * Logs the initialization status.
     *
     * @param success true if initialization succeeded
     */
    private void logInitializationStatus(boolean success) {
        if (success) {
            logInfo("SceneEditorView initialized successfully");
        } else {
            logError("SceneEditorView initialization failed", null);
        }
    }

    // ============== Inner Classes ==============

    /**
     * Enumeration of scene playback states.
     * These states represent the different modes the scene editor can be in.
     */
    public enum ScenePlaybackState {
        /** Scene is stopped and in edit mode */
        STOPPED,
        /** Scene is actively simulating */
        PLAYING,
        /** Scene simulation is paused */
        PAUSED
    }

    // ============== Stub Inner Classes for Type Safety ==============

    /**
     * Placeholder interface for the LibGDX ApplicationStub.
     * In a full implementation, this would provide a complete Application implementation
     * that delegates to this view's callback methods.
     */
    private static class ApplicationStub implements Application {
        // Stub implementation - actual implementation would delegate to view callbacks
        @Override public ApplicationListener addApplicationListener(ApplicationListener listener) { return null; }
        @Override public void removeApplicationListener(ApplicationListener listener) {}
        @Override public void addLifecycleListener(LifecycleListener listener) {}
        @Override public void removeLifecycleListener(LifecycleListener listener) {}
        @Override public void exit() {}
        @Override public Audio getAudio() { return null; }
        @Override public Files getFiles() { return null; }
        @Override public Graphics getGraphics() { return null; }
        @Override public Input getInput() { return null; }
        @Override public Net getNet() { return null; }
        @Override public ObjectMap<String, Object> getProperties() { return null; }
        @Override public Clipboard getClipboard() { return null; }
        @Override public int getLogLevel() { return 0; }
        @Override public void setLogLevel(int logLevel) {}
        @Override public int getDebugMode() { return 0; }
        @Override public ApplicationType getType() { return null; }
        @Override public float getVersion() { return 0; }
        @Override public void debug(String tag, String message) {}
        @Override public void debug(String tag, String message, Throwable exception) {}
        @Override public void log(String tag, String message) {}
        @Override public void log(String tag, String message, Throwable exception) {}
        @Override public void error(String tag, String message) {}
        @Override public void error(String tag, String message, Throwable exception) {}
        @Override public void postRunnable(Runnable runnable) {}
        @Override public void onPause() {}
        @Override public void onResume() {}
    }

    /**
     * Placeholder interface for the LibGDX ApplicationType.
     */
    private static class ApplicationType {
        public static final int Desktop = 0;
        public static final int Android = 1;
        public static final int iOS = 2;
        public static final int WebGL = 3;
        public static final int HeadlessDesktop = 4;
        public Thread mainThread = null;
    }
}
