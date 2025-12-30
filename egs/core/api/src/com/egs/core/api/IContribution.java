/*
 * Eclipse Game Suite (EGS) - Workbench Contribution Interface
 * 
 * Defines the contract for Eclipse workbench contributions.
 */
package com.egs.core.api;

/**
 * Interface for workbench contributions.
 * 
 * <p>Contributions extend the Eclipse workbench with menus, toolbars,
 * and other UI elements. This interface provides the base contract
 * for all EGS contributions.</p>
 * 
 * @author Eclipse Game Suite Development Team
 * @version 3.0.0
 * @since 1.0.0
 */
public interface IContribution {
    
    /**
     * Returns the contribution ID.
     * 
     * @return Unique contribution ID
     */
    String getId();
    
    /**
     * Returns the contribution manager URI.
     * 
     * @return Manager URI (e.g., "menu:org.eclipse.ui.main.menu")
     */
    String getManagerURI();
    
    /**
     * Returns the relative path within the manager.
     * 
     * @return Path string
     */
    String getPath();
    
    /**
     * Called when the contribution is being created.
     */
    default void onCreate() {}
    
    /**
     * Called when the contribution is being disposed.
     */
    default void onDispose() {}
    
    /**
     * Called when the workbench is active.
     */
    default void onActive() {}
    
    /**
     * Called when the workbench is inactive.
     */
    default void onInactive() {}
}

/**
 * Interface for menu contributions.
 * 
 * @author Eclipse Game Suite Development Team
 * @version 3.0.0
 * @since 1.0.0
 */
public interface IMenuContribution extends IContribution {
    
    /**
     * Returns the menu item label.
     * 
     * @return Menu label
     */
    String getLabel();
    
    /**
     * Returns the tooltip text.
     * 
     * @return Tooltip text
     */
    default String getTooltip() {
        return null;
    }
    
    /**
     * Returns the command ID to execute.
     * 
     * @return Command ID or null
     */
    default String getCommandId() {
        return null;
    }
    
    /**
     * Returns the handler class name.
     * 
     * @return Handler class name or null
     */
    default String getHandlerClass() {
        return null;
    }
    
    /**
     * Returns the icon path.
     * 
     * @return Icon path or null
     */
    default String getIconPath() {
        return null;
    }
    
    /**
     * Returns whether this is a separator.
     * 
     * @return true if separator
     */
    default boolean isSeparator() {
        return false;
    }
    
    /**
     * Returns whether this is a submenu.
     * 
     * @return true if submenu
     */
    default boolean isSubMenu() {
        return false;
    }
    
    /**
     * Returns the mnemonic character.
     * 
     * @return Mnemonic character or null
     */
    default Character getMnemonic() {
        return null;
    }
    
    /**
     * Returns the enablement expression.
     * 
     * @return Enablement expression or null
     */
    default String getEnablement() {
        return null;
    }
    
    /**
     * Returns the visibility expression.
     * 
     * @return Visibility expression or null
     */
    default String getVisibility() {
        return null;
    }
}

/**
 * Interface for toolbar contributions.
 * 
 * @author Eclipse Game Suite Development Team
 * @version 3.0.0
 * @since 1.0.0
 */
public interface IToolbarContribution extends IContribution {
    
    /**
     * Returns the toolbar item label.
     * 
     * @return Item label
     */
    String getLabel();
    
    /**
     * Returns the tooltip text.
     * 
     * @return Tooltip text
     */
    default String getTooltip() {
        return null;
    }
    
    /**
     * Returns the command ID to execute.
     * 
     * @return Command ID or null
     */
    default String getCommandId() {
        return null;
    }
    
    /**
     * Returns the handler class name.
     * 
     * @return Handler class name or null
     */
    default String getHandlerClass() {
        return null;
    }
    
    /**
     * Returns the icon path.
     * 
     * @return Icon path or null
     */
    String getIconPath();
    
    /**
     * Returns whether this is a separator.
     * 
     * @return true if separator
     */
    default boolean isSeparator() {
        return false;
    }
    
    /**
     * Returns whether this is a control (not a button).
     * 
     * @return true if control
     */
    default boolean isControl() {
        return false;
    }
    
    /**
     * Returns the style (PUSH, CHECK, RADIO, DROPDOWN).
     * 
     * @return Style enumeration
     */
    default Style getStyle() {
        return Style.PUSH;
    }
    
    /**
     * Returns whether this is a toggle state.
     * 
     * @return Toggle state
     */
    default boolean getChecked() {
        return false;
    }
    
    /**
     * Toolbar item styles.
     */
    enum Style {
        PUSH,
        CHECK,
        RADIO,
        DROPDOWN,
        SEPARATOR,
        WRAP
    }
}

/**
 * Interface for status line contributions.
 * 
 * @author Eclipse Game Suite Development Team
 * @version 3.0.0
 * @since 1.0.0
 */
public interface IStatusLineContribution extends IContribution {
    
    /**
     * Returns the tooltip text.
     * 
     * @return Tooltip text
     */
    String getTooltip();
    
    /**
     * Returns the icon path.
     * 
     * @return Icon path or null
     */
    default String getIconPath() {
        return null;
    }
    
    /**
     * Called when the contribution is clicked.
     */
    default void onClick() {}
    
    /**
     * Updates the contribution state.
     * 
     * @param state New state object
     */
    default void update(Object state) {}
}

/**
 * Interface for internal EGS contribution.
 * 
 * <p>This interface marks classes that contribute to the internal
 * EGS infrastructure rather than extending the user interface.</p>
 * 
 * @author Eclipse Game Suite Development Team
 * @version 3.0.0
 * @since 1.0.0
 */
public interface IInternalContribution extends IContribution {
    
    /**
     * Returns the priority for loading order.
     * 
     * @return Priority value (higher = loaded first)
     */
    default int getPriority() {
        return 0;
    }
    
    /**
     * Called during early startup before UI is ready.
     */
    default void earlyStartup() {}
    
    /**
     * Called during platform startup.
     */
    default void startup() {}
    
    /**
     * Called during platform shutdown.
     */
    default void shutdown() {}
}
