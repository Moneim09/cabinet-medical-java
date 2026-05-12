package ui;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.util.Objects;

public final class Navigator {

    private static final double AUTH_SCENE_WIDTH = 640;
    private static final double AUTH_SCENE_HEIGHT = 820;
    private static final double MAIN_SCENE_WIDTH = 1120;
    private static final double MAIN_SCENE_HEIGHT = 700;

    private static Stage stage;

    private Navigator() {
    }

    public static void init(Stage primary) {
        stage = Objects.requireNonNull(primary);
    }

    public static void showLogin() throws IOException {
        loadAuthScene("Login.fxml", "Cabinet médical — Connexion");
    }

    public static void showRegister() throws IOException {
        loadAuthScene("Register.fxml", "Cabinet médical — Inscription");
    }

    public static void showMainShell() throws IOException {
        loadMainScene("MainShell.fxml", "Cabinet médical");
    }

    private static Parent loadRoot(String fxml) throws IOException {
        URL url = MedicalOfficeApp.class.getResource(fxml);
        if (url == null) {
            throw new IOException("FXML introuvable: " + fxml);
        }
        FXMLLoader loader = new FXMLLoader(url);
        loader.setClassLoader(MedicalOfficeApp.class.getClassLoader());
        return loader.load();
    }

    private static void loadAuthScene(String fxml, String title) throws IOException {
        Parent root = loadRoot(fxml);
        stage.setTitle(title);
        stage.setScene(new Scene(root, AUTH_SCENE_WIDTH, AUTH_SCENE_HEIGHT));
        stage.setMinWidth(AUTH_SCENE_WIDTH);
        stage.setMinHeight(AUTH_SCENE_HEIGHT);
        stage.setMaxWidth(Double.MAX_VALUE);
        stage.setMaxHeight(Double.MAX_VALUE);
        stage.setWidth(AUTH_SCENE_WIDTH);
        stage.setHeight(AUTH_SCENE_HEIGHT);
        stage.centerOnScreen();
    }

    private static void loadMainScene(String fxml, String title) throws IOException {
        Parent root = loadRoot(fxml);
        stage.setTitle(title);
        stage.setScene(new Scene(root, MAIN_SCENE_WIDTH, MAIN_SCENE_HEIGHT));
        stage.setMinWidth(900);
        stage.setMinHeight(600);
        stage.setMaxWidth(Double.MAX_VALUE);
        stage.setMaxHeight(Double.MAX_VALUE);
        stage.setWidth(MAIN_SCENE_WIDTH);
        stage.setHeight(MAIN_SCENE_HEIGHT);
        stage.centerOnScreen();
    }
}
