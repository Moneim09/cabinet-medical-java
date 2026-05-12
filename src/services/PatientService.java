package services;

import model.Patient;
import utils.MyConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class PatientService {

    private static final Logger LOGGER = Logger.getLogger(PatientService.class.getName());

    private static final String INSERT =
            "INSERT INTO patients (nom, prenom, age, telephone, adresse, email, description_maladie, medecin_id) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
    private static final String UPDATE =
            "UPDATE patients SET nom = ?, prenom = ?, age = ?, telephone = ?, adresse = ?, email = ?, "
                    + "description_maladie = ? WHERE id = ? AND medecin_id = ?";
    private static final String DELETE = "DELETE FROM patients WHERE id = ? AND medecin_id = ?";
    private static final String DELETE_RDV_FOR_PATIENT =
            "DELETE FROM rendez_vous WHERE patient_id = ? AND medecin_id = ?";
    private static final String SELECT_BY_MEDECIN =
            "SELECT id, nom, prenom, age, telephone, adresse, email, description_maladie, medecin_id "
                    + "FROM patients WHERE medecin_id = ? ORDER BY id";

    public void addPatient(Patient patient) throws SQLException {
        Connection conn = MyConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(INSERT)) {
            ps.setString(1, patient.getNom());
            ps.setString(2, patient.getPrenom());
            ps.setInt(3, patient.getAge());
            ps.setString(4, patient.getTelephone());
            ps.setString(5, patient.getAdresse());
            ps.setString(6, patient.getEmail());
            ps.setString(7, patient.getDescriptionMaladie());
            ps.setInt(8, patient.getMedecinId());
            ps.executeUpdate();
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "addPatient failed", e);
            throw e;
        }
    }

    public void updatePatient(Patient patient, int medecinId) throws SQLException {
        Connection conn = MyConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(UPDATE)) {
            ps.setString(1, patient.getNom());
            ps.setString(2, patient.getPrenom());
            ps.setInt(3, patient.getAge());
            ps.setString(4, patient.getTelephone());
            ps.setString(5, patient.getAdresse());
            ps.setString(6, patient.getEmail());
            ps.setString(7, patient.getDescriptionMaladie());
            ps.setInt(8, patient.getId());
            ps.setInt(9, medecinId);
            int updated = ps.executeUpdate();
            if (updated == 0) {
                LOGGER.warning("updatePatient: no row updated for id=" + patient.getId());
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "updatePatient failed", e);
            throw e;
        }
    }

    public void deletePatient(int id, int medecinId) throws SQLException {
        Connection conn = MyConnection.getInstance().getConnection();
        boolean prevAuto = conn.getAutoCommit();
        try {
            conn.setAutoCommit(false);
            try (PreparedStatement psRdv = conn.prepareStatement(DELETE_RDV_FOR_PATIENT)) {
                psRdv.setInt(1, id);
                psRdv.setInt(2, medecinId);
                psRdv.executeUpdate();
            }
            try (PreparedStatement ps = conn.prepareStatement(DELETE)) {
                ps.setInt(1, id);
                ps.setInt(2, medecinId);
                int deleted = ps.executeUpdate();
                if (deleted == 0) {
                    conn.rollback();
                    LOGGER.warning("deletePatient: no row deleted for id=" + id + " medecinId=" + medecinId);
                    throw new SQLException("Aucun patient supprimé (données introuvables ou accès refusé).");
                }
                conn.commit();
            }
        } catch (SQLException e) {
            conn.rollback();
            LOGGER.log(Level.SEVERE, "deletePatient failed", e);
            throw e;
        } finally {
            conn.setAutoCommit(prevAuto);
        }
    }

    public List<Patient> getPatientsForMedecin(int medecinId) throws SQLException {
        List<Patient> list = new ArrayList<>();
        Connection conn = MyConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(SELECT_BY_MEDECIN)) {
            ps.setInt(1, medecinId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "getPatientsForMedecin failed", e);
            throw e;
        }
        return list;
    }

    private static Patient mapRow(ResultSet rs) throws SQLException {
        Patient p = new Patient(
                rs.getInt("id"),
                rs.getString("nom"),
                rs.getString("prenom"),
                rs.getInt("age"),
                rs.getString("telephone"),
                rs.getString("adresse"));
        p.setEmail(rs.getString("email"));
        p.setDescriptionMaladie(rs.getString("description_maladie"));
        p.setMedecinId(rs.getInt("medecin_id"));
        return p;
    }
}
