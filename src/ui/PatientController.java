package ui;

import model.Patient;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import services.PatientService;
import utils.Session;

import java.net.URL;
import java.sql.SQLException;
import java.util.ResourceBundle;

public class PatientController implements Initializable {

    @FXML
    private TextField tfName;

    @FXML
    private TextField tfSurname;

    @FXML
    private TextField tfAge;

    @FXML
    private TextField tfPhone;

    @FXML
    private TextField tfEmail;

    @FXML
    private TextField tfAddress;

    @FXML
    private TextArea taMaladie;

    @FXML
    private TableView<Patient> tablePatients;

    @FXML
    private TableColumn<Patient, Integer> colId;

    @FXML
    private TableColumn<Patient, String> colPrenom;

    @FXML
    private TableColumn<Patient, String> colNom;

    @FXML
    private TableColumn<Patient, Integer> colAge;

    @FXML
    private TableColumn<Patient, String> colPhone;

    @FXML
    private TableColumn<Patient, String> colEmail;

    @FXML
    private TableColumn<Patient, String> colMaladie;

    private final PatientService patientService = new PatientService();
    private final ObservableList<Patient> patientRows = FXCollections.observableArrayList();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colPrenom.setCellValueFactory(new PropertyValueFactory<>("prenom"));
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colAge.setCellValueFactory(new PropertyValueFactory<>("age"));
        colPhone.setCellValueFactory(new PropertyValueFactory<>("telephone"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colMaladie.setCellValueFactory(new PropertyValueFactory<>("descriptionMaladie"));

        tablePatients.setItems(patientRows);
        tablePatients.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
        tablePatients.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                fillForm(newSel);
            }
        });

        Platform.runLater(this::handleRefresh);
    }

    private int medecinId() {
        return Session.getMedecinId();
    }

    @FXML
    private void handleAdd() {
        int mid = medecinId();
        if (mid <= 0) {
            return;
        }
        try {
            Patient p = patientFromForm(0, mid);
            patientService.addPatient(p);
            handleRefresh();
            clearForm();
        } catch (IllegalArgumentException e) {
            showError("Données invalides", e.getMessage());
        } catch (SQLException e) {
            showError("Base de données", e.getMessage());
        }
    }

    @FXML
    private void handleUpdate() {
        int mid = medecinId();
        if (mid <= 0) {
            return;
        }
        Patient selected = tablePatients.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Modification", "Sélectionnez d’abord un patient dans le tableau.");
            return;
        }
        try {
            Patient p = patientFromForm(selected.getId(), mid);
            patientService.updatePatient(p, mid);
            handleRefresh();
            selectById(p.getId());
        } catch (IllegalArgumentException e) {
            showError("Données invalides", e.getMessage());
        } catch (SQLException e) {
            showError("Base de données", e.getMessage());
        }
    }

    @FXML
    private void handleDelete() {
        int mid = medecinId();
        if (mid <= 0) {
            return;
        }
        Patient selected = tablePatients.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Suppression", "Sélectionnez d’abord un patient dans le tableau.");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Supprimer le patient " + selected.getPrenom() + " " + selected.getNom() + " ?",
                ButtonType.CANCEL, ButtonType.OK);
        confirm.setHeaderText("Confirmer la suppression");
        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    patientService.deletePatient(selected.getId(), mid);
                    handleRefresh();
                    clearForm();
                } catch (SQLException e) {
                    showError("Base de données", e.getMessage());
                }
            }
        });
    }

    @FXML
    private void handleRefresh() {
        int mid = medecinId();
        if (mid <= 0) {
            patientRows.clear();
            return;
        }
        try {
            patientRows.setAll(patientService.getPatientsForMedecin(mid));
        } catch (SQLException e) {
            patientRows.clear();
            showError(
                    "Base de données",
                    "Impossible de charger les patients.\n\n" + shortenSqlMessage(e.getMessage()));
        }
    }

    private static String shortenSqlMessage(String raw) {
        if (raw == null || raw.isBlank()) {
            return "Voir les journaux pour plus de détails.";
        }
        int nl = raw.indexOf('\n');
        String first = nl > 0 ? raw.substring(0, nl).trim() : raw.trim();
        if (first.length() > 220) {
            return first.substring(0, 217) + "...";
        }
        return first;
    }

    private Patient patientFromForm(int id, int medecinId) {
        String prenom = tfName.getText() == null ? "" : tfName.getText().trim();
        String nom = tfSurname.getText() == null ? "" : tfSurname.getText().trim();
        if (prenom.isEmpty()) {
            throw new IllegalArgumentException("Le prénom est obligatoire.");
        }
        if (nom.isEmpty()) {
            throw new IllegalArgumentException("Le nom est obligatoire.");
        }

        int age;
        try {
            age = Integer.parseInt(tfAge.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("L’âge doit être un nombre valide.");
        }

        String phone = tfPhone.getText() == null ? "" : tfPhone.getText().trim();
        String address = tfAddress.getText() == null ? "" : tfAddress.getText().trim();
        String email = tfEmail.getText() == null ? "" : tfEmail.getText().trim();
        String maladie = taMaladie.getText() == null ? "" : taMaladie.getText().trim();

        Patient p = new Patient();
        p.setId(id);
        p.setPrenom(prenom);
        p.setNom(nom);
        p.setAge(age);
        p.setTelephone(phone);
        p.setAdresse(address);
        p.setEmail(email.isEmpty() ? null : email);
        p.setDescriptionMaladie(maladie.isEmpty() ? null : maladie);
        p.setMedecinId(medecinId);
        return p;
    }

    private void fillForm(Patient p) {
        tfName.setText(p.getPrenom() == null ? "" : p.getPrenom());
        tfSurname.setText(p.getNom() == null ? "" : p.getNom());
        tfAge.setText(String.valueOf(p.getAge()));
        tfPhone.setText(p.getTelephone() == null ? "" : p.getTelephone());
        tfEmail.setText(p.getEmail() == null ? "" : p.getEmail());
        tfAddress.setText(p.getAdresse() == null ? "" : p.getAdresse());
        taMaladie.setText(p.getDescriptionMaladie() == null ? "" : p.getDescriptionMaladie());
    }

    private void clearForm() {
        tfName.clear();
        tfSurname.clear();
        tfAge.clear();
        tfPhone.clear();
        tfEmail.clear();
        tfAddress.clear();
        taMaladie.clear();
        tablePatients.getSelectionModel().clearSelection();
    }

    private void selectById(int id) {
        for (Patient p : patientRows) {
            if (p.getId() == id) {
                tablePatients.getSelectionModel().select(p);
                return;
            }
        }
    }

    private static void showError(String title, String message) {
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setTitle(title);
        a.setHeaderText(null);
        a.setContentText(message);
        a.showAndWait();
    }
}
