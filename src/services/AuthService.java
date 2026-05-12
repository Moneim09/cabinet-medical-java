package services;

import model.Medecin;
import utils.MyConnection;
import utils.PasswordHasher;
import utils.Session;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class AuthService {

    private static final Logger LOGGER = Logger.getLogger(AuthService.class.getName());

    private final MedecinService medecinService = new MedecinService();

    public Medecin login(String email, String password) throws SQLException {
        if (email == null || email.isBlank() || password == null) {
            return null;
        }
        Medecin m = medecinService.findByEmail(email.trim());
        if (m == null || m.getPasswordHash() == null || m.getPasswordHash().isBlank()) {
            return null;
        }
        if (!PasswordHasher.verify(password, m.getPasswordHash())) {
            return null;
        }
        Session.setMedecin(m);
        return m;
    }

    public void register(Medecin medecin, String plainPassword) throws SQLException {
        if (plainPassword == null || plainPassword.length() < 6) {
            throw new IllegalArgumentException("Le mot de passe doit contenir au moins 6 caractères.");
        }
        if (medecinService.findByEmail(medecin.getEmail().trim()) != null) {
            throw new IllegalArgumentException("Cet e-mail est déjà utilisé.");
        }
        medecin.setPasswordHash(PasswordHasher.hash(plainPassword));
        medecinService.addMedecin(medecin);
    }

    public void logout() {
        Session.clear();
    }

    public void refreshSessionMedecin() throws SQLException {
        if (!Session.isLoggedIn()) {
            return;
        }
        int id = Session.getMedecinId();
        Medecin fresh = medecinService.findById(id);
        if (fresh != null) {
            Session.setMedecin(fresh);
        }
    }
}
