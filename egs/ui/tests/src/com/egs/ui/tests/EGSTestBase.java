/*
 * Eclipse Game Suite (EGS) - UI Test Base Class
 * 
 * Base test class for SWTBot UI tests.
 * This class provides common functionality for all UI tests.
 */
package com.egs.ui.tests;

import org.eclipse.swtbot.eclipse.SWTBotEclipseTest;
import org.eclipse.swtbot.eclipse.finder.SWTWorkbenchBot;
import org.eclipse.swtbot.eclipse.finder.matchers.WidgetMatcherFactory;
import org.eclipse.swtbot.eclipse.forms.finder.FormTextUtil;
import org.eclipse.swtbot.eclipse.forms.finder.SWTBotFormsTest;
import org.eclipse.ui.IViewReference;
import org.eclipse.ui.IWorkbenchPage;
import org.eclipse.ui.PartInitException;
import org.eclipse.ui.PlatformUI;
import org.junit.jupiter.api.*;
import org.osgi.framework.Bundle;

import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Base test class for EGS UI tests.
 * 
 * <p>This class extends SWTBotEclipseTest to provide EGS-specific testing
 * functionality. All UI tests should extend this class.</p>
 * 
 * <p>Features:</p>
 * <ul>
 *   <li>WorkbenchBot initialization</li>
 *   <li>View management</li>
 *   <li>Perspective switching</li>
 *   <li>Screenshot capture on failure</li>
 *   <li>Test isolation</li>
 * </ul>
 * 
 * @author Eclipse Game Suite Development Team
 * @version 3.0.0
 * @since 1.0.0
 */
public abstract class EGSTestBase extends SWTBotEclipseTest {
    
    /** Workbench bot for UI interaction */
    protected SWTWorkbenchBot bot;
    
    /** Test execution state */
    private static final AtomicBoolean testRunning = new AtomicBoolean(false);
    
    /**
     * Sets up the test environment.
     * 
     * @throws Exception if setup fails
     */
    @BeforeEach
    public void setUp() throws Exception {
        bot = new SWTWorkbenchBot();
        
        // Close welcome view if present
        try {
            bot.viewByTitle("Welcome").close();
        } catch (Exception e) {
            // Welcome view may not be present
        }
        
        // Reset perspective if needed
        resetTestPerspective();
        
        // Mark test as running
        testRunning.set(true);
        
        onSetUp();
    }
    
    /**
     * Tears down the test environment.
     * 
     * @throws Exception if teardown fails
     */
    @AfterEach
    public void tearDown() throws Exception {
        onTearDown();
        
        // Mark test as complete
        testRunning.set(false);
    }
    
    /**
     * Override for custom setup logic.
     */
    protected void onSetUp() throws Exception {
        // Override in subclasses for custom setup
    }
    
    /**
     * Override for custom teardown logic.
     */
    protected void onTearDown() throws Exception {
        // Override in subclasses for custom teardown
    }
    
    /**
     * Resets the perspective to the game editor.
     */
    protected void resetTestPerspective() {
        try {
            IWorkbenchPage page = PlatformUI.getWorkbench()
                .getActiveWorkbenchWindow()
                .getActivePage();
            
            if (page != null) {
                page.resetPerspective("com.egs.ui.perspectives.gameEditor");
            }
        } catch (Exception e) {
            // Perspective may already be correct
        }
    }
    
    /**
     * Opens a view by ID.
     * 
     * @param viewId The view ID to open
     * @return The opened view
     */
    protected IViewReference openView(String viewId) {
        try {
            IWorkbenchPage page = PlatformUI.getWorkbench()
                .getActiveWorkbenchWindow()
                .getActivePage();
            
            if (page != null) {
                return page.showView(viewId, null, IWorkbenchPage.VIEW_ACTIVATE);
            }
        } catch (PartInitException e) {
            fail("Failed to open view: " + viewId);
        }
        return null;
    }
    
    /**
     * Closes a view by ID.
     * 
     * @param viewId The view ID to close
     */
    protected void closeView(String viewId) {
        try {
            IWorkbenchPage page = PlatformUI.getWorkbench()
                .getActiveWorkbenchWindow()
                .getActivePage();
            
            if (page != null) {
                IViewReference view = page.findView(viewId);
                if (view != null) {
                    page.hideView(view);
                }
            }
        } catch (Exception e) {
            // View may not be open
        }
    }
    
    /**
     * Switches to a perspective by ID.
     * 
     * @param perspectiveId The perspective ID
     */
    protected void switchToPerspective(String perspectiveId) {
        try {
            IWorkbenchPage page = PlatformUI.getWorkbench()
                .getActiveWorkbenchWindow()
                .getActivePage();
            
            if (page != null) {
                page.openPerspective(perspectiveId, null);
            }
        } catch (PartInitException e) {
            fail("Failed to open perspective: " + perspectiveId);
        }
    }
    
    /**
     * Creates a new game project.
     * 
     * @param projectName Name of the project
     */
    protected void createNewProject(String projectName) {
        // Click File menu
        bot.menu("File").menu("New").menu("Game Project").click();
        
        // Wait for wizard
        bot.shell("New Game Project").activate();
        
        // Enter project name
        bot.textWithLabel("Project name:").setText(projectName);
        
        // Click Finish
        bot.button("Finish").click();
        
        // Wait for project creation
        bot.waitUntil(org.eclipse.swtbot.SWTBotConditions.shellCloses(
            bot.shell("New Game Project")));
    }
    
    /**
     * Opens a scene for editing.
     * 
     * @param sceneName Name of the scene
     */
    protected void openScene(String sceneName) {
        // Double-click on scene in project explorer
        bot.tree().expandNode("Project", sceneName).doubleClick();
        
        // Wait for editor
        bot.waitUntil(org.eclipse.swtbot.SWTBotConditions.editorIsActive());
    }
    
    /**
     * Takes a screenshot of the current state.
     * 
     * @param name Name for the screenshot
     */
    protected void takeScreenshot(String name) {
        // Screenshot capture would be implemented here
        System.out.println("Screenshot: " + name);
    }
    
    /**
     * Checks if a view is visible.
     * 
     * @param viewId The view ID
     * @return true if visible
     */
    protected boolean isViewVisible(String viewId) {
        try {
            IWorkbenchPage page = PlatformUI.getWorkbench()
                .getActiveWorkbenchWindow()
                .getActivePage();
            
            if (page != null) {
                return page.findView(viewId) != null;
            }
        } catch (Exception e) {
            // View not found
        }
        return false;
    }
    
    /**
     * Gets the workbench bot.
     * 
     * @return SWTWorkbenchBot
     */
    protected SWTWorkbenchBot getBot() {
        return bot;
    }
    
    /**
     * Checks if a shell with the given title exists.
     * 
     * @param title Shell title
     * @return true if exists
     */
    protected boolean shellExists(String title) {
        try {
            return bot.shell(title) != null;
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * Waits for a shell to appear.
     * 
     * @param title Shell title
     * @param timeout Timeout in milliseconds
     */
    protected void waitForShell(String title, int timeout) {
        bot.waitUntil(org.eclipse.swtbot.SWTBotConditions.shellIsActive(title), timeout);
    }
    
    /**
     * Checks if a menu item is enabled.
     * 
     * @param menuPath Menu path (e.g., "File", "New", "Project")
     * @return true if enabled
     */
    protected boolean isMenuEnabled(String... menuPath) {
        try {
            return bot.menu(menuPath).isEnabled();
        } catch (Exception e) {
            return false;
        }
    }
}
