package services;

import model.RendezVous;
import utils.MyConnection;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class RendezVousService {

    private static final Logger LOGGER = Logger.getLogger(RendezVousService.class.getName());

    private static final String INSERT =
            "INSERT INTO rendez_vous (date_rdv, heure, status, patient_id, medecin_id, reminder_sent) "
                    + "VALUES (?, ?, ?, ?, ?, 0)";
    private static final String UPDATE =
            "UPDATE rendez_vous SET date_rdv = ?, heure = ?, status = ?, patient_id = ?, medecin_id = ?, "
                    + "reminder_sent = ? WHERE id = ? AND medecin_id = ?";
    private static final String DELETE = "DELETE FROM rendez_vous WHERE id = ? AND medecin_id = ?";
    private static final String SELECT_BY_MEDECIN =
            "SELECT r.id, r.date_rdv, r.heure, r.status, r.patient_id, r.medecin_id, r.reminder_sent, "
                    + "p.prenom AS patient_prenom, p.nom AS patient_nom, p.email AS patient_email "
                    + "FROM rendez_vous r JOIN patients p ON p.id = r.patient_id "
                    + "WHERE r.medecin_id = ? ORDER BY r.date_rdv, r.heure, r.id";
    private static final String SELECT_BY_MEDECIN_AND_DATE =
            "SELECT r.id, r.date_rdv, r.heure, r.status, r.patient_id, r.medecin_id, r.reminder_sent, "
                    + "p.prenom AS patient_prenom, p.nom AS patient_nom, p.email AS patient_email "
                    + "FROM rendez_vous r JOIN patients p ON p.id = r.patient_id "
                    + "WHERE r.medecin_id = ? AND r.date_rdv = ? "
                    + "ORDER BY r.heure, r.id";
    private static final String SELECT_REMINDERS =
            "SELECT r.id, r.date_rdv, r.heure, p.prenom AS p_prenom, p.nom AS p_nom, p.email AS patient_email, "
                    + "m.prenom AS m_prenom, m.nom AS m_nom, m.email AS medecin_email, m.specialite "
                    + "FROM rendez_vous r "
                    + "JOIN patients p ON p.id = r.patient_id "
                    + "JOIN medecins m ON m.id = r.medecin_id "
                    + "WHERE r.reminder_sent = 0 AND r.status <> 'annule' "
                    + "AND p.email IS NOT NULL AND TRIM(p.email) <> '' "
                    + "AND m.email IS NOT NULL AND TRIM(m.email) <> '' "
                    + "AND TIMESTAMP(r.date_rdv, r.heure) >= DATE_ADD(NOW(), INTERVAL 23 HOUR) "
                    + "AND TIMESTAMP(r.date_rdv, r.heure) <= DATE_ADD(NOW(), INTERVAL 25 HOUR)";
    private static final String MARK_REMINDER =
            "UPDATE rendez_vous SET reminder_sent = 1 WHERE id = ?";

    public void addRendezVous(RendezVous rdv) throws SQLException {
        Connection conn = MyConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(INSERT)) {
            ps.setDate(1, rdv.getDateRdv());
            ps.setTime(2, rdv.getHeure());
            ps.setString(3, rdv.getStatus() == null ? "planifie" : rdv.getStatus());
            ps.setInt(4, rdv.getPatientId());
            ps.setInt(5, rdv.getMedecinId());
            ps.executeUpdate();
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "addRendezVous failed", e);
            throw e;
        }
    }

    public void updateRendezVous(RendezVous rdv, int medecinId) throws SQLException {
        Connection conn = MyConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(UPDATE)) {
            ps.setDate(1, rdv.getDateRdv());
            ps.setTime(2, rdv.getHeure());
            ps.setString(3, rdv.getStatus());
            ps.setInt(4, rdv.getPatientId());
            ps.setInt(5, rdv.getMedecinId());
            ps.setBoolean(6, rdv.isReminderSent());
            ps.setInt(7, rdv.getId());
            ps.setInt(8, medecinId);
            ps.executeUpdate();
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "updateRendezVous failed", e);
            throw e;
        }
    }

    public void deleteRendezVous(int id, int medecinId) throws SQLException {
        Connection conn = MyConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(DELETE)) {
            ps.setInt(1, id);
            ps.setInt(2, medecinId);
            ps.executeUpdate();
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "deleteRendezVous failed", e);
            throw e;
        }
    }

    public List<RendezVousListeItem> listForMedecin(int medecinId) throws SQLException {
        List<RendezVousListeItem> list = new ArrayList<>();
        Connection conn = MyConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(SELECT_BY_MEDECIN)) {
            ps.setInt(1, medecinId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    RendezVous rdv = mapRow(rs);
                    list.add(new RendezVousListeItem(
                            rdv,
                            rs.getString("patient_prenom"),
                            rs.getString("patient_nom"),
                            rs.getString("patient_email")));
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "listForMedecin failed", e);
            throw e;
        }
        return list;
    }

    public List<RendezVousListeItem> listForMedecinOnDate(int medecinId, Date jour) throws SQLException {
        List<RendezVousListeItem> list = new ArrayList<>();
        Connection conn = MyConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(SELECT_BY_MEDECIN_AND_DATE)) {
            ps.setInt(1, medecinId);
            ps.setDate(2, jour);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    RendezVous rdv = mapRow(rs);
                    list.add(
                            new RendezVousListeItem(
                                    rdv,
                                    rs.getString("patient_prenom"),
                                    rs.getString("patient_nom"),
                                    rs.getString("patient_email")));
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "listForMedecinOnDate failed", e);
            throw e;
        }
        return list;
    }

    public List<ReminderCandidate> findPendingReminders() throws SQLException {
        List<ReminderCandidate> list = new ArrayList<>();
        Connection conn = MyConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(SELECT_REMINDERS);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(
                        new ReminderCandidate(
                                rs.getInt("id"),
                                rs.getDate("date_rdv"),
                                rs.getTime("heure"),
                                rs.getString("p_prenom"),
                                rs.getString("p_nom"),
                                rs.getString("patient_email"),
                                rs.getString("m_prenom"),
                                rs.getString("m_nom"),
                                rs.getString("medecin_email"),
                                rs.getString("specialite")));
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "findPendingReminders failed", e);
            throw e;
        }
        return list;
    }

    public void markReminderSent(int rendezVousId) throws SQLException {
        Connection conn = MyConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(MARK_REMINDER)) {
            ps.setInt(1, rendezVousId);
            ps.executeUpdate();
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "markReminderSent failed", e);
            throw e;
        }
    }

    private static RendezVous mapRow(ResultSet rs) throws SQLException {
        Date dateRdv = rs.getDate("date_rdv");
        Time heure = rs.getTime("heure");
        RendezVous r = new RendezVous(
                rs.getInt("id"),
                dateRdv,
                heure,
                rs.getString("status"),
                rs.getInt("patient_id"),
                rs.getInt("medecin_id"));
        r.setReminderSent(rs.getBoolean("reminder_sent"));
        return r;
    }
}
