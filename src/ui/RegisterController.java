package ui;

import model.Medecin;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import services.AuthService;

import java.io.IOException;

public class RegisterController {

    @FXML
    private TextField tfPrenom;

    @FXML
    private TextField tfNom;

    @FXML
    private TextField tfSpecialite;

    @FXML
    private TextField tfTelephone;

    @FXML
    private TextField tfEmail;

    @FXML
    private TextField tfLocalisation;

    @FXML
    private TextField tfMapsUrl;

    @FXML
    private PasswordField pfPassword;

    private final AuthService authService = new AuthService();

    @FXML
    private void handleRegister() {
        try {
            Medecin m = new Medecin();
            m.setPrenom(trim(tfPrenom));
            m.setNom(trim(tfNom));
            m.setSpecialite(trim(tfSpecialite));
            m.setTelephone(trim(tfTelephone));
            m.setEmail(trim(tfEmail).toLowerCase());
            String loc = trim(tfLocalisation);
            String maps = trim(tfMapsUrl);
            m.setLocalisation(loc.isEmpty() ? null : loc);
            m.setLocalisationMapsUrl(maps.isEmpty() ? null : maps);
            if (m.getEmail().isEmpty() || m.getNom().isEmpty() || m.getPrenom().isEmpty()) {
                throw new IllegalArgumentException("Prénom, nom et e-mail sont obligatoires.");
            }
            if (m.getLocalisation() == null || m.getLocalisation().isBlank()) {
                throw new IllegalArgumentException("La localisation du cabinet est obligatoire.");
            }
            authService.register(m, pfPassword.getText());
            Alert ok = new Alert(Alert.AlertType.INFORMATION);
            ok.setTitle("Inscription");
            ok.setHeaderText(null);
            ok.setContentText("Compte créé. Connectez-vous avec votre e-mail.");
            ok.showAndWait();
            Navigator.showLogin();
        } catch (IllegalArgumentException e) {
            alert(Alert.AlertType.ERROR, "Inscription", e.getMessage());
        } catch (Exception e) {
            alert(Alert.AlertType.ERROR, "Erreur", e.getMessage() != null ? e.getMessage() : "Impossible de créer le compte.");
        }
    }

    @FXML
    private void handleBackLogin() throws IOException {
        Navigator.showLogin();
    }

    private static String trim(TextField tf) {
        return tf.getText() == null ? "" : tf.getText().trim();
    }

    private static void alert(Alert.AlertType type, String title, String msg) {
        Alert a = new Alert(type);
        a.setTitle(title);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }
}
