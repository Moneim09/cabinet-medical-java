package ui;

import model.Medecin;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import services.AuthService;
import services.MedecinService;
import utils.PhotoStorage;
import utils.Session;

import java.awt.Desktop;
import java.io.File;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.logging.Level;
import java.util.logging.Logger;

public class AccueilMedecinController {

    private static final Logger LOGGER = Logger.getLogger(AccueilMedecinController.class.getName());

    @FXML
    private ImageView imgPhoto;

    @FXML
    private Label lblPhotoPlaceholder;

    @FXML
    private Label lblNomComplet;

    @FXML
    private Label lblSpecialite;

    @FXML
    private Label lblTelephone;

    @FXML
    private Label lblEmail;

    @FXML
    private Label lblLocalisation;

    @FXML
    private Hyperlink linkGoogleMaps;

    @FXML
    private TextField tfLocalisation;

    @FXML
    private TextField tfMapsUrl;

    private String effectiveMapsUrl;

    private final MedecinService medecinService = new MedecinService();
    private final AuthService authService = new AuthService();

    @FXML
    private void initialize() {
        refresh();
    }

    private void refresh() {
        Medecin m = Session.getMedecin();
        if (m == null) {
            return;
        }
        lblNomComplet.setText(m.getNomComplet().trim());
        lblSpecialite.setText("Spécialité : " + nullToDash(m.getSpecialite()));
        lblTelephone.setText("Téléphone : " + nullToDash(m.getTelephone()));
        lblEmail.setText("E-mail : " + nullToDash(m.getEmail()));
        lblLocalisation.setText("Localisation : " + nullToDash(m.getLocalisation()));

        effectiveMapsUrl = buildEffectiveMapsUrl(m);
        boolean showLink = effectiveMapsUrl != null;
        linkGoogleMaps.setVisible(showLink);
        linkGoogleMaps.setManaged(showLink);

        if (tfLocalisation != null) {
            tfLocalisation.setText(m.getLocalisation() == null ? "" : m.getLocalisation());
        }
        if (tfMapsUrl != null) {
            tfMapsUrl.setText(m.getLocalisationMapsUrl() == null ? "" : m.getLocalisationMapsUrl());
        }

        loadPhoto(m.getPhotoPath());
    }

    static String buildEffectiveMapsUrl(Medecin m) {
        if (m == null) {
            return null;
        }
        String explicit = normalizeHttpUrl(m.getLocalisationMapsUrl());
        if (explicit != null) {
            return explicit;
        }
        if (m.getLocalisation() != null && !m.getLocalisation().isBlank()) {
            String q = URLEncoder.encode(m.getLocalisation().trim(), StandardCharsets.UTF_8);
            return "https://www.google.com/maps/search/?api=1&query=" + q;
        }
        return null;
    }

    private static String normalizeHttpUrl(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        String t = raw.trim();
        if (!t.startsWith("http://") && !t.startsWith("https://")) {
            t = "https://" + t;
        }
        return t;
    }

    @FXML
    private void handleOpenMaps() {
        String url = effectiveMapsUrl != null ? effectiveMapsUrl : buildEffectiveMapsUrl(Session.getMedecin());
        if (url == null) {
            return;
        }
        try {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(URI.create(url));
            } else {
                alert("Navigateur", "Impossible d’ouvrir le lien automatiquement. Copiez l’URL dans un navigateur :\n" + url);
            }
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "open maps", e);
            alert("Navigateur", "Impossible d’ouvrir Google Maps : " + e.getMessage());
        }
    }

    @FXML
    private void handleSaveLocalisation() {
        Medecin m = Session.getMedecin();
        if (m == null) {
            return;
        }
        String loc = tfLocalisation.getText() == null ? "" : tfLocalisation.getText().trim();
        String maps = tfMapsUrl.getText() == null ? "" : tfMapsUrl.getText().trim();
        m.setLocalisation(loc.isEmpty() ? null : loc);
        m.setLocalisationMapsUrl(maps.isEmpty() ? null : maps);
        try {
            medecinService.updateProfile(m);
            authService.refreshSessionMedecin();
            refresh();
        } catch (Exception e) {
            Alert a = new Alert(Alert.AlertType.ERROR);
            a.setTitle("Localisation");
            a.setContentText(e.getMessage());
            a.showAndWait();
        }
    }

    private void loadPhoto(String relativePath) {
        if (relativePath == null || relativePath.isBlank()) {
            imgPhoto.setImage(null);
            if (lblPhotoPlaceholder != null) {
                lblPhotoPlaceholder.setVisible(true);
            }
            return;
        }
        File f = Path.of(System.getProperty("user.dir"), relativePath.replace('/', File.separatorChar)).toFile();
        if (f.isFile()) {
            imgPhoto.setImage(new Image(f.toURI().toString(), false));
            if (lblPhotoPlaceholder != null) {
                lblPhotoPlaceholder.setVisible(false);
            }
        } else {
            imgPhoto.setImage(null);
            if (lblPhotoPlaceholder != null) {
                lblPhotoPlaceholder.setVisible(true);
            }
        }
    }

    @FXML
    private void handleChangePhoto() {
        Medecin m = Session.getMedecin();
        if (m == null) {
            return;
        }
        FileChooser ch = new FileChooser();
        ch.setTitle("Choisir une photo");
        ch.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg", "*.gif"));
        File file = ch.showOpenDialog(imgPhoto.getScene().getWindow());
        if (file == null) {
            return;
        }
        try {
            String rel = PhotoStorage.copyMedecinPhoto(file.toPath(), m.getId());
            m.setPhotoPath(rel);
            medecinService.updateProfile(m);
            authService.refreshSessionMedecin();
            refresh();
        } catch (Exception e) {
            Alert a = new Alert(Alert.AlertType.ERROR);
            a.setTitle("Photo");
            a.setContentText(e.getMessage());
            a.showAndWait();
        }
    }

    private static String nullToDash(String s) {
        return s == null || s.isBlank() ? "—" : s;
    }

    private static void alert(String title, String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle(title);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }
}
