package com.recallx.util;

import javafx.scene.Parent;
import javafx.scene.Scene;

public class ThemeManager {
    private static boolean darkMode = false;

    public static boolean isDarkMode() {
        return darkMode;
    }

    public static void setDarkMode(boolean enabled, Scene scene) {
        darkMode = enabled;
        applyTheme(scene);
    }

    public static void toggleTheme(Scene scene) {
        darkMode = !darkMode;
        applyTheme(scene);
    }

    public static void applyTheme(Scene scene) {
        if (scene == null || scene.getRoot() == null) {
            return;
        }
        Parent root = scene.getRoot();
        if (darkMode) {
            if (!root.getStyleClass().contains("dark")) {
                root.getStyleClass().add("dark");
            }
        } else {
            root.getStyleClass().remove("dark");
        }
    }

    /** Automatically applies the active theme whenever a view is attached to a Scene. */
    public static void bindToRoot(Parent viewRoot) {
        viewRoot.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene != null) {
                applyTheme(newScene);
            }
        });
        if (viewRoot.getScene() != null) {
            applyTheme(viewRoot.getScene());
        }
    }
}