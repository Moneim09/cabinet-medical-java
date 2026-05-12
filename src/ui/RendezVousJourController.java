package ui;

import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import services.RendezVousListeItem;
import services.RendezVousService;
import utils.Session;

import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class RendezVousJourController {

    private static final DateTimeFormatter DATE_FR =
            DateTimeFormatter.ofPattern("EEEE d MMMM yyyy", Locale.FRENCH);

    @FXML
    private Label lblDateJour;

    @FXML
    private Label lblCompteur;

    @FXML
    private Button btnActualiserJour;

    @FXML
    private TableView<RendezVousListeItem> tableJour;

    @FXML
    private TableColumn<RendezVousListeItem, String> colHeure;

    @FXML
    private TableColumn<RendezVousListeItem, String> colPatient;

    @FXML
    private TableColumn<RendezVousListeItem, String> colEmail;

    @FXML
    private TableColumn<RendezVousListeItem, String> colStatut;

    @FXML
    private TableColumn<RendezVousListeItem, String> colRappel;

    private final RendezVousService rendezVousService = new RendezVousService();
    private final ObservableList<RendezVousListeItem> rows = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        colHeure.setCellValueFactory(
                c -> new SimpleStringProperty(String.valueOf(c.getValue().getRdv().getHeure())));
        colPatient.setCellValueFactory(
                c ->
                        new SimpleStringProperty(
                                c.getValue().getPatientPrenom() + " " + c.getValue().getPatientNom()));
        colEmail.setCellValueFactory(c -> new SimpleStringProperty(str(c.getValue().getPatientEmail())));
        colStatut.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRdv().getStatus()));
        colRappel.setCellValueFactory(
                c -> new SimpleStringProperty(c.getValue().getRdv().isReminderSent() ? "Oui" : "Non"));

        tableJour.setItems(rows);
        Platform.runLater(this::handleRefresh);
    }

    @FXML
    private void handleRefresh() {
        int mid = Session.getMedecinId();
        LocalDate today = LocalDate.now();
        lblDateJour.setText(DATE_FR.format(today));
        if (mid <= 0) {
            rows.clear();
            lblCompteur.setText("");
            return;
        }
        try {
            rows.setAll(rendezVousService.listForMedecinOnDate(mid, Date.valueOf(today)));
            int n = rows.size();
            lblCompteur.setText(n == 0 ? "Aucun rendez-vous aujourd’hui." : n + " rendez-vous prévu(s).");
        } catch (SQLException e) {
            rows.clear();
            lblCompteur.setText("");
            alert("Chargement", e.getMessage());
        }
    }

    private static String str(String s) {
        return s == null ? "" : s;
    }

    private static void alert(String title, String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setTitle(title);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }
}
