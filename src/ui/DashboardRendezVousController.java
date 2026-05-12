package ui;

import model.Patient;
import model.RendezVous;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.util.StringConverter;
import services.PatientService;
import services.RendezVousListeItem;
import services.RendezVousService;
import utils.Session;

import java.sql.Date;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

public class DashboardRendezVousController {

    private static final DateTimeFormatter HEURE_FMT = DateTimeFormatter.ofPattern("HH:mm");

    @FXML
    private ComboBox<Patient> cbPatient;

    @FXML
    private DatePicker dpDate;

    @FXML
    private TextField tfHeure;

    @FXML
    private ComboBox<String> cbStatus;

    @FXML
    private TableView<RendezVousListeItem> tableRdv;

    @FXML
    private TableColumn<RendezVousListeItem, String> colDate;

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
    private final PatientService patientService = new PatientService();
    private final ObservableList<RendezVousListeItem> rdvRows = FXCollections.observableArrayList();

    private int editingId = -1;

    @FXML
    private void initialize() {
        cbStatus.setItems(FXCollections.observableArrayList("planifie", "realise", "annule"));
        cbStatus.getSelectionModel().selectFirst();

        cbPatient.setConverter(
                new StringConverter<>() {
                    @Override
                    public String toString(Patient p) {
                        if (p == null) {
                            return "";
                        }
                        return p.getPrenom() + " " + p.getNom();
                    }

                    @Override
                    public Patient fromString(String s) {
                        return null;
                    }
                });

        colDate.setCellValueFactory(
                c -> new SimpleStringProperty(String.valueOf(c.getValue().getRdv().getDateRdv())));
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

        tableRdv.setItems(rdvRows);
        tableRdv.getSelectionModel()
                .selectedItemProperty()
                .addListener(
                        (obs, oldV, newV) -> {
                            if (newV != null) {
                                fillForm(newV);
                            }
                        });

        Platform.runLater(this::refreshAll);
    }

    private void fillForm(RendezVousListeItem item) {
        editingId = item.getRdv().getId();
        RendezVous r = item.getRdv();
        dpDate.setValue(r.getDateRdv().toLocalDate());
        tfHeure.setText(r.getHeure().toLocalTime().format(HEURE_FMT));
        cbStatus.getSelectionModel().select(r.getStatus());
        List<Patient> patients = cbPatient.getItems();
        Patient match =
                patients.stream().filter(p -> p.getId() == r.getPatientId()).findFirst().orElse(null);
        cbPatient.getSelectionModel().select(match);
    }

    @FXML
    private void handleNew() {
        editingId = -1;
        dpDate.setValue(LocalDate.now());
        tfHeure.clear();
        cbStatus.getSelectionModel().selectFirst();
        cbPatient.getSelectionModel().clearSelection();
        tableRdv.getSelectionModel().clearSelection();
    }

    @FXML
    private void handleSave() {
        int mid = Session.getMedecinId();
        if (mid <= 0) {
            return;
        }
        Patient p = cbPatient.getSelectionModel().getSelectedItem();
        if (p == null) {
            alert(Alert.AlertType.WARNING, "Patient", "Choisissez un patient.");
            return;
        }
        LocalDate ld = dpDate.getValue();
        if (ld == null) {
            alert(Alert.AlertType.WARNING, "Date", "Choisissez une date.");
            return;
        }
        LocalTime lt;
        try {
            lt = LocalTime.parse(tfHeure.getText().trim(), HEURE_FMT);
        } catch (DateTimeParseException e) {
            alert(Alert.AlertType.WARNING, "Heure", "Format attendu : HH:mm (ex. 14:30).");
            return;
        }
        String email = p.getEmail() == null ? "" : p.getEmail().trim();
        if (email.isEmpty()) {
            alert(
                    Alert.AlertType.WARNING,
                    "E-mail patient",
                    "Renseignez l’e-mail du patient (onglet Patients) pour activer les rappels.");
        }
        try {
            RendezVous r = new RendezVous();
            r.setDateRdv(Date.valueOf(ld));
            r.setHeure(Time.valueOf(lt));
            r.setStatus(cbStatus.getSelectionModel().getSelectedItem());
            r.setPatientId(p.getId());
            r.setMedecinId(mid);
            if (editingId <= 0) {
                rendezVousService.addRendezVous(r);
            } else {
                r.setId(editingId);
                boolean reminder = false;
                for (RendezVousListeItem it : rdvRows) {
                    if (it.getRdv().getId() == editingId) {
                        reminder = it.getRdv().isReminderSent();
                        break;
                    }
                }
                r.setReminderSent(reminder);
                rendezVousService.updateRendezVous(r, mid);
            }
            handleNew();
            refreshAll();
        } catch (Exception e) {
            alert(Alert.AlertType.ERROR, "Base de données", e.getMessage());
        }
    }

    @FXML
    private void handleDelete() {
        RendezVousListeItem sel = tableRdv.getSelectionModel().getSelectedItem();
        if (sel == null) {
            alert(Alert.AlertType.WARNING, "Suppression", "Sélectionnez un rendez-vous.");
            return;
        }
        Alert confirm =
                new Alert(
                        Alert.AlertType.CONFIRMATION,
                        "Supprimer ce rendez-vous ?",
                        ButtonType.CANCEL,
                        ButtonType.OK);
        confirm.setHeaderText("Confirmer la suppression");
        confirm.showAndWait()
                .ifPresent(
                        response -> {
                            if (response != ButtonType.OK) {
                                return;
                            }
                            int mid = Session.getMedecinId();
                            try {
                                rendezVousService.deleteRendezVous(sel.getRdv().getId(), mid);
                                handleNew();
                                refreshAll();
                            } catch (Exception e) {
                                alert(Alert.AlertType.ERROR, "Suppression", e.getMessage());
                            }
                        });
    }

    @FXML
    private void handleRefresh() {
        refreshAll();
    }

    private void refreshAll() {
        int mid = Session.getMedecinId();
        if (mid <= 0) {
            rdvRows.clear();
            cbPatient.getItems().clear();
            return;
        }
        try {
            List<Patient> plist = patientService.getPatientsForMedecin(mid);
            cbPatient.setItems(FXCollections.observableArrayList(plist));
            rdvRows.setAll(rendezVousService.listForMedecin(mid));
        } catch (Exception e) {
            rdvRows.clear();
            alert(Alert.AlertType.ERROR, "Chargement", e.getMessage());
        }
    }

    private static String str(String s) {
        return s == null ? "" : s;
    }

    private static void alert(Alert.AlertType type, String title, String msg) {
        Alert a = new Alert(type);
        a.setTitle(title);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }
}
