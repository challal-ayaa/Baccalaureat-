package com.bacplus.utils;

import javafx.scene.Parent;

/**
 * Manages the global theme state of the application.
 */
public class ThemeManager {
    private static boolean isLightTheme = false;

    public static boolean isLightTheme() {
        return isLightTheme;
    }

    public static void setLightTheme(boolean lightTheme) {
        isLightTheme = lightTheme;
    }

    /**
     * Applies the current theme to the given root node.
     * 
     * @param root The root node to apply the theme to.
     */
    public static void applyTheme(Parent root) {
        if (isLightTheme) {
            if (!root.getStyleClass().contains("light-theme")) {
                root.getStyleClass().add("light-theme");
            }
        } else {
            root.getStyleClass().remove("light-theme");
        }
    }

    /**
     * Toggles the theme and applies it to the given root node.
     * 
     * @param root The root node to toggle and apply the theme to.
     */
    public static void toggleTheme(Parent root) {
        isLightTheme = !isLightTheme;
        applyTheme(root);
    }
}
