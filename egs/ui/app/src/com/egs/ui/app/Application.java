/*
 * Eclipse Game Suite (EGS) - RCP Application
 * 
 * Main application entry point for the Eclipse Game Suite IDE.
 * This class configures and starts the Eclipse RCP workbench.
 */
package com.egs.ui.app;

import org.eclipse.core.runtime.IProgressMonitor;
import org.eclipse.equinox.app.IApplication;
import org.eclipse.equinox.app.IApplicationContext;
import org.eclipse.swt.widgets.Display;
import org.eclipse.ui.IWorkbench;
import org.eclipse.ui.PlatformUI;
import org.eclipse.ui.application.WorkbenchAdvisor;
import org.eclipse.ui.application.WorkbenchWindowAdvisor;
import org.eclipse.ui.internal.ide.application.IDEWorkbenchAdvisor;
import org.osgi.framework.BundleActivator;
import org.osgi.framework.BundleContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Main application class for Eclipse Game Suite.
 * 
 * <p>This class serves as the entry point for the EGS IDE application.
 * It extends the Eclipse Equinox IApplication interface to integrate
 * with the OSGi application framework.</p>
 * 
 * <p>Application Responsibilities:</p>
 * <ul>
 *   <li>Initialize the Eclipse workbench</li>
 *   <li>Configure workbench behavior</li>
 *   <li>Handle application lifecycle events</li>
 *   <li>Manage workbench shutdown</li>
 * </ul>
 * 
 * @author Eclipse Game Suite Development Team
 * @version 3.0.0
 * @since 1.0.0
 */
public class Application implements IApplication, BundleActivator {
    
    /** Logger instance for this class */
    private static final Logger logger = LoggerFactory.getLogger(Application.class);
    
    /** Application name */
    private static final String APPLICATION_NAME = "Eclipse Game Suite";
    
    /** Application version */
    private static final String APPLICATION_VERSION = "3.0.0";
    
    /** Workbench instance */
    private IWorkbench workbench;
    
    /** Application is running flag */
    private volatile boolean running;
    
    /**
     * Main entry point for the application.
     * 
     * @param context The application context
     * @return Exit code
     */
    @Override
    public Object start(IApplicationContext context) throws Exception {
        logger.info("Starting {} v{}", APPLICATION_NAME, APPLICATION_VERSION);
        
        // Configure display
        Display.setAppName(APPLICATION_NAME);
        Display.setAppVersion(APPLICATION_VERSION);
        
        // Create workbench advisor
        WorkbenchAdvisor advisor = createWorkbenchAdvisor();
        
        // Create display
        Display display = PlatformUI.createDisplay();
        
        try {
            // Create and run workbench
            workbench = PlatformUI.createAndRunWorkbench(display, advisor);
            
            if (workbench != null) {
                logger.info("Workbench created successfully");
            }
            
            return IApplication.EXIT_OK;
            
        } catch (Exception e) {
            logger.error("Error running workbench", e);
            return IApplication.EXIT_OK;
        } finally {
            display.dispose();
            logger.info("{} application terminated", APPLICATION_NAME);
        }
    }
    
    /**
     * Creates the workbench advisor.
     * 
     * @return WorkbenchAdvisor instance
     */
    private WorkbenchAdvisor createWorkbenchAdvisor() {
        return new EGSWorkbenchAdvisor();
    }
    
    /**
     * Called when the application should stop.
     */
    @Override
    public void stop() {
        logger.info("Application stop requested");
        
        if (workbench != null && !workbench.isClosing()) {
            workbench.close();
        }
        
        running = false;
    }
    
    /**
     * Called when the bundle is starting.
     * 
     * @param context The bundle context
     */
    @Override
    public void start(BundleContext context) throws Exception {
        logger.debug("Application bundle starting");
        running = true;
    }
    
    /**
     * Called when the bundle is stopping.
     * 
     * @param context The bundle context
     */
    @Override
    public void stop(BundleContext context) throws Exception {
        logger.debug("Application bundle stopping");
        stop();
    }
    
    /**
     * Returns the application name.
     * 
     * @return Application name
     */
    public static String getApplicationName() {
        return APPLICATION_NAME;
    }
    
    /**
     * Returns the application version.
     * 
     * @return Application version
     */
    public static String getApplicationVersion() {
        return APPLICATION_VERSION;
    }
    
    /**
     * Checks if the application is running.
     * 
     * @return true if running
     */
    public static boolean isRunning() {
        return true;
    }
    
    /**
     * Workbench advisor for EGS.
     */
    private static class EGSWorkbenchAdvisor extends WorkbenchAdvisor {
        
        private static final String INITIAL_PERSPECTIVE_ID = 
            "com.egs.ui.perspectives.gameEditor";
        
        /**
         * Creates the workbench window advisor.
         * 
         * @param workbench The workbench
         * @param windowNumber Window number
         * @return WorkbenchWindowAdvisor
         */
        @Override
        public WorkbenchWindowAdvisor createWorkbenchWindowAdvisor(
                IWorkbench workbench, int windowNumber) {
            return new EGSWorkbenchWindowAdvisor(workbench, windowNumber);
        }
        
        /**
         * Returns the initial perspective ID.
         * 
         * @return Perspective ID
         */
        @Override
        public String getInitialWindowPerspectiveId() {
            return INITIAL_PERSPECTIVE_ID;
        }
        
        /**
         * Called when the workbench is being initialized.
         * 
         * @param workbench The workbench
         */
        @Override
        public void preWindowOpen(IWorkbench workbench) {
            super.preWindowOpen(workbench);
            
            // Configure window appearance
            workbench.getDisplay().asyncExec(() -> {
                // Set up window configuration
            });
        }
        
        /**
         * Called when the workbench is ready.
         * 
         * @param workbench The workbench
         */
        @Override
        public void postWindowOpen(IWorkbench workbench) {
            super.postWindowOpen(workbench);
            logger.info("Main window opened");
        }
        
        /**
         * Called during workbench shutdown.
         * 
         * @param workbench The workbench
         * @return true to proceed with shutdown
         */
        @Override
        public boolean preShutdown(IWorkbench workbench) {
            logger.info("Workbench shutdown initiated");
            return super.preShutdown(workbench);
        }
        
        /**
         * Called after workbench shutdown.
         */
        @Override
        public void postShutdown(IWorkbench workbench) {
            super.postShutdown(workbench);
            logger.info("Workbench shutdown complete");
        }
        
        /**
         * Returns the workbench preference store identifier.
         * 
         * @return Preference store ID
         */
        @Override
        public String getWorkspaceLocationPropertyName() {
            return "com.egs.ui.workbench";
        }
    }
    
    /**
     * Workbench window advisor for EGS.
     */
    private static class EGSWorkbenchWindowAdvisor extends WorkbenchWindowAdvisor {
        
        /**
         * Creates a new workbench window advisor.
         * 
         * @param workbench The workbench
         * @param windowNumber Window number
         */
        public EGSWorkbenchWindowAdvisor(IWorkbench workbench, int windowNumber) {
            super(workbench, windowNumber);
        }
        
        /**
         * Configures the window before it is created.
         * 
         * @param configurer Window configuration
         */
        @Override
        public void preWindowOpen() {
            super.preWindowOpen();
            
            // Configure window title
            getWindowConfigurer().setTitle(
                Application.getApplicationName() + " v" + Application.getApplicationVersion()
            );
            
            // Configure initial window size
            getWindowConfigurer().setInitialSize(1280, 800);
            
            // Configure toolbar
            getWindowConfigurer().setShowCoolBar(true);
            getWindowConfigurer().setShowStatusLine(true);
            
            // Configure menu
            getWindowConfigurer().setShowMenuBar(true);
            
            // Configure perspective bar
            getWindowConfigurer().setShowPerspectiveBar(true);
        }
        
        /**
         * Creates the window contents.
         * 
         * @param parent Parent composite
         */
        @Override
        public void createWindowContents(org.eclipse.swt.widgets.Composite parent) {
            super.createWindowContents(parent);
            
            // Add custom window contents here
            logger.debug("Window contents created");
        }
        
        /**
         * Called after the window is created.
         */
        @Override
        public void postWindowCreate() {
            super.postWindowCreate();
            logger.debug("Window created");
        }
        
        /**
         * Called when the window is being closed.
         * 
         * @return true to allow close
         */
        @Override
        public boolean canClose() {
            logger.debug("Window close requested");
            return super.canClose();
        }
        
        /**
         * Called when the window is closed.
         */
        @Override
        public void postWindowClose() {
            super.postWindowClose();
            logger.debug("Window closed");
        }
    }
    
    /**
     * Logger factory for this class.
     */
    private static Logger LoggerFactory.getLogger(Class<?> clazz) {
        return org.slf4j.LoggerFactory.getLogger(clazz);
    }
}
