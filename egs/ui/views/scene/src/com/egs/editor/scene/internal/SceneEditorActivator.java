/*
 * Eclipse Game Suite - Scene Editor Activator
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
package com.egs.editor.scene.internal;

import org.eclipse.core.runtime.Plugin;
import org.osgi.framework.BundleContext;

/**
 * SceneEditorActivator is the OSGi bundle activator for the scene editor module.
 * This class manages the lifecycle of the bundle within the Eclipse/OSGi environment,
 * handling startup and shutdown procedures for the scene editor plugin.
 *
 * <p>The activator is responsible for:</p>
 * <ul>
 *   <li>Initializing the bundle during platform startup</li>
 *   <li>Registering any extension points or services provided by this module</li>
 *   <li>Cleaning up resources during bundle shutdown</li>
 *   <li>Providing access to the plugin instance from other bundle components</li>
 * </ul>
 *
 * <p>This class follows the standard Eclipse plugin activation pattern, extending
 * the AbstractUIPlugin base class which provides common functionality for managing
 * UI resources, images, and dialogs.</p>
 *
 * <h2>Bundle Lifecycle</h2>
 * <p>The bundle goes through the following lifecycle phases:</p>
 * <ol>
 *   <li><b>Installed</b>: The bundle JAR is present in the OSGi framework</li>
 *   <li><b>Resolved</b>: Dependencies are satisfied and the bundle can start</li>
 *   <li><b>Starting</b>: The activator's start() method is called</li>
 *   <li><b>Active</b>: The bundle is fully operational and services are available</li>
 *   <li><b>Stopping</b>: The activator's stop() method is called</li>
 *   <li><b>Uninstalled</b>: The bundle has been removed from the framework</li>
 * </ol>
 *
 * <h2>Service Registration</h2>
 * <p>This activator may register the following services:</p>
 * <ul>
 *   <li>ISceneEditorService - Service providing programmatic access to scene editor functionality</li>
 *   <li>ISceneRendererProvider - Factory for creating SceneRenderer instances</li>
 * </ul>
 *
 * @author Eclipse Game Suite Development Team
 * @version 3.0.0
 * @since 1.0.0
 */
public class SceneEditorActivator extends Plugin {

    // ============== Constants ==============

    /**
     * The unique identifier of this plugin.
     * This ID matches the Bundle-SymbolicName in MANIFEST.MF.
     */
    public static final String PLUGIN_ID = "com.egs.editor.scene";

    /**
     * The shared plugin instance.
     * This static reference provides convenient access to the plugin from other classes.
     */
    private static SceneEditorActivator plugin;

    // ============== Instance Variables ==============

    /**
     * The OSGi bundle context for this plugin.
     * Used for service registration and bundle management.
     */
    private BundleContext bundleContext;

    /**
     * Flag indicating if the plugin has been started.
     */
    private boolean isStarted = false;

    // ============== Lifecycle Methods ==============

    /**
     * Called when this bundle is started.
     * This method is invoked by the OSGi framework during bundle activation.
     *
     * @param context The bundle context for this bundle
     * @throws Exception If startup fails
     */
    @Override
    public void start(BundleContext context) throws Exception {
        super.start(context);

        this.bundleContext = context;
        this.isStarted = true;
        this.plugin = this;

        // Log successful startup
        logInfo("Scene Editor Activator started");

        // Register any services here
        registerServices();
    }

    /**
     * Called when this bundle is stopped.
     * This method is invoked by the OSGi framework during bundle deactivation.
     *
     * @param context The bundle context for this bundle
     * @throws Exception If shutdown fails
     */
    @Override
    public void stop(BundleContext context) throws Exception {
        // Unregister any services
        unregisterServices();

        // Cleanup
        this.isStarted = false;
        this.plugin = null;
        this.bundleContext = null;

        super.stop(context);

        logInfo("Scene Editor Activator stopped");
    }

    // ============== Service Registration ==============

    /**
     * Registers services provided by this bundle.
     * This method registers any OSGi services that other bundles may consume.
     */
    private void registerServices() {
        if (bundleContext == null) {
            logWarning("Cannot register services - bundle context is null");
            return;
        }

        try {
            // Service registration would occur here
            // Example:
            // ServiceRegistration<ISceneEditorService> registration =
            //     bundleContext.registerService(ISceneEditorService.class, new SceneEditorServiceImpl(), null);
            // serviceRegistrations.add(registration);

            logDebug("Services registered");

        } catch (Exception e) {
            logError("Failed to register services", e);
        }
    }

    /**
     * Unregisters services provided by this bundle.
     * This method cleans up all service registrations during shutdown.
     */
    private void unregisterServices() {
        // Service cleanup would occur here
        logDebug("Services unregistered");
    }

    // ============== Static Access Methods ==============

    /**
     * Gets the shared plugin instance.
     *
     * @return The SceneEditorActivator instance, or null if not started
     */
    public static SceneEditorActivator getInstance() {
        return plugin;
    }

    /**
     * Checks if the plugin is currently running.
     *
     * @return true if the plugin has been started and not stopped
     */
    public static boolean isRunning() {
        return plugin != null && plugin.isStarted;
    }

    // ============== Logging Methods ==============

    /**
     * Logs a debug message.
     *
     * @param message The message to log
     */
    private void logDebug(String message) {
        if (isDebugging()) {
            System.out.println("[DEBUG] SceneEditorActivator: " + message);
        }
    }

    /**
     * Logs an informational message.
     *
     * @param message The message to log
     */
    private void logInfo(String message) {
        System.out.println("[INFO] SceneEditorActivator: " + message);
    }

    /**
     * Logs a warning message.
     *
     * @param message The message to log
     */
    private void logWarning(String message) {
        System.out.println("[WARNING] SceneEditorActivator: " + message);
    }

    /**
     * Logs an error message with exception.
     *
     * @param message The error message
     * @param exception The exception that caused the error
     */
    private void logError(String message, Exception exception) {
        System.err.println("[ERROR] SceneEditorActivator: " + message);
        if (exception != null) {
            exception.printStackTrace();
        }
    }

    /**
     * Checks if debug output is enabled.
     *
     * @return true if debugging is enabled
     */
    private boolean isDebugging() {
        // Debugging can be enabled through Eclipse launch configuration
        // or via the -debug command line argument
        return Platform.inDebugMode();
    }
}
