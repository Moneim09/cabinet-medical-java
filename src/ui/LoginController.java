package ui;

import model.Medecin;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import services.AuthService;

import java.io.IOException;

public class LoginController {

    @FXML
    private TextField tfEmail;

    @FXML
    private PasswordField pfPassword;

    @FXML
    private Hyperlink linkRegister;

    private final AuthService authService = new AuthService();

    @FXML
    private void handleLogin() {
        try {
            Medecin m = authService.login(tfEmail.getText(), pfPassword.getText());
            if (m == null) {
                alert(Alert.AlertType.ERROR, "Connexion refusée", "E-mail ou mot de passe incorrect.");
                return;
            }
            Navigator.showMainShell();
        } catch (Exception e) {
            alert(Alert.AlertType.ERROR, "Erreur", e.getMessage() != null ? e.getMessage() : "Base de données inaccessible.");
        }
    }

    @FXML
    private void handleGoRegister() throws IOException {
        Navigator.showRegister();
    }

    private static void alert(Alert.AlertType type, String title, String msg) {
        Alert a = new Alert(type);
        a.setTitle(title);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }
}
