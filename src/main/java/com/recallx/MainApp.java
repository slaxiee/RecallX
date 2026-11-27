package com.recallx;

import com.recallx.ui.components.AppShell;
import com.recallx.ui.screens.LoginView;
import com.recallx.ui.screens.RegistrationView;
import javafx.application.Application;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {
    private static Stage primaryStage;

    @Override
    public void start(Stage stage) {
        primaryStage = stage;
        primaryStage.setTitle("RecallX — Active Recall Study Application");
        showLogin();
        primaryStage.show();
    }

    public static void showLogin() { setRoot(new LoginView()); }
    public static void showRegistration() { setRoot(new RegistrationView()); }
    public static void showAppShell() { setRoot(new AppShell()); }

    private static void setRoot(Parent root) {
        if (primaryStage.getScene() == null) {
            Scene scene = new Scene(root, 1180, 740);
            scene.getStylesheets().add(MainApp.class.getResource("/css/styles.css").toExternalForm());
            primaryStage.setScene(scene);
        } else {
            primaryStage.getScene().setRoot(root);
        }
    }

    public static void main(String[] args) { launch(args); }
}
