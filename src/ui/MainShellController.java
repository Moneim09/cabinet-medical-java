package ui;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.TabPane;
import javafx.scene.control.TextField;
import services.AuthService;

import java.io.IOException;

public class MainShellController {

    @FXML
    private TabPane mainTabPane;

    @FXML
    private void initialize() {
        Platform.runLater(
                () -> {
                    Node header = mainTabPane.lookup(".tab-header-area");
                    if (header != null) {
                        header.setManaged(false);
                        header.setVisible(false);
                    }
                });
    }

    @FXML
    private void handleNavAccueil() {
        mainTabPane.getSelectionModel().select(0);
    }

    @FXML
    private void handleNavPatients() {
        mainTabPane.getSelectionModel().select(1);
        Platform.runLater(
                () ->
                        Platform.runLater(
                                () -> {
                                    Node n = mainTabPane.lookup("#tfName");
                                    if (n instanceof TextField tf) {
                                        tf.requestFocus();
                                    }
                                }));
    }

    @FXML
    private void handleNavRdv() {
        mainTabPane.getSelectionModel().select(2);
        Platform.runLater(
                () ->
                        Platform.runLater(
                                () -> {
                                    Node n = mainTabPane.lookup("#tfHeure");
                                    if (n instanceof TextField tf) {
                                        tf.requestFocus();
                                    }
                                }));
    }

    @FXML
    private void handleNavRdvJour() {
        mainTabPane.getSelectionModel().select(3);
        Platform.runLater(
                () ->
                        Platform.runLater(
                                () -> {
                                    Node n = mainTabPane.lookup("#btnActualiserJour");
                                    if (n != null) {
                                        n.requestFocus();
                                    }
                                }));
    }

    @FXML
    private void handleLogout() throws IOException {
        new AuthService().logout();
        Navigator.showLogin();
    }
}
