package services;

import model.Medecin;
import utils.MyConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class MedecinService {

    private static final Logger LOGGER = Logger.getLogger(MedecinService.class.getName());

    private static final String INSERT =
            "INSERT INTO medecins (nom, prenom, specialite, telephone, email, password_hash, photo_path, "
                    + "localisation, localisation_maps_url) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
    private static final String UPDATE =
            "UPDATE medecins SET nom = ?, prenom = ?, specialite = ?, telephone = ?, email = ?, "
                    + "password_hash = ?, photo_path = ?, localisation = ?, localisation_maps_url = ? WHERE id = ?";
    private static final String DELETE = "DELETE FROM medecins WHERE id = ?";
    private static final String SELECT_ALL =
            "SELECT id, nom, prenom, specialite, telephone, email, password_hash, photo_path, localisation, "
                    + "localisation_maps_url FROM medecins ORDER BY id";
    private static final String SELECT_BY_EMAIL =
            "SELECT id, nom, prenom, specialite, telephone, email, password_hash, photo_path, localisation, "
                    + "localisation_maps_url FROM medecins WHERE email = ?";
    private static final String SELECT_BY_ID =
            "SELECT id, nom, prenom, specialite, telephone, email, password_hash, photo_path, localisation, "
                    + "localisation_maps_url FROM medecins WHERE id = ?";

    public void addMedecin(Medecin medecin) throws SQLException {
        Connection conn = MyConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, medecin.getNom());
            ps.setString(2, medecin.getPrenom());
            ps.setString(3, medecin.getSpecialite());
            ps.setString(4, medecin.getTelephone());
            ps.setString(5, medecin.getEmail());
            ps.setString(6, medecin.getPasswordHash());
            ps.setString(7, medecin.getPhotoPath());
            ps.setString(8, medecin.getLocalisation());
            ps.setString(9, medecin.getLocalisationMapsUrl());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    medecin.setId(keys.getInt(1));
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "addMedecin failed", e);
            throw e;
        }
    }

    public void updateMedecin(Medecin medecin) throws SQLException {
        Connection conn = MyConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(UPDATE)) {
            ps.setString(1, medecin.getNom());
            ps.setString(2, medecin.getPrenom());
            ps.setString(3, medecin.getSpecialite());
            ps.setString(4, medecin.getTelephone());
            ps.setString(5, medecin.getEmail());
            ps.setString(6, medecin.getPasswordHash());
            ps.setString(7, medecin.getPhotoPath());
            ps.setString(8, medecin.getLocalisation());
            ps.setString(9, medecin.getLocalisationMapsUrl());
            ps.setInt(10, medecin.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "updateMedecin failed", e);
            throw e;
        }
    }

    public void updateProfile(Medecin medecin) throws SQLException {
        Connection conn = MyConnection.getInstance().getConnection();
        String sql =
                "UPDATE medecins SET nom = ?, prenom = ?, specialite = ?, telephone = ?, email = ?, photo_path = ?, "
                        + "localisation = ?, localisation_maps_url = ? "
                        + "WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, medecin.getNom());
            ps.setString(2, medecin.getPrenom());
            ps.setString(3, medecin.getSpecialite());
            ps.setString(4, medecin.getTelephone());
            ps.setString(5, medecin.getEmail());
            ps.setString(6, medecin.getPhotoPath());
            ps.setString(7, medecin.getLocalisation());
            ps.setString(8, medecin.getLocalisationMapsUrl());
            ps.setInt(9, medecin.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "updateProfile failed", e);
            throw e;
        }
    }

    public void deleteMedecin(int id) throws SQLException {
        Connection conn = MyConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(DELETE)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "deleteMedecin failed", e);
            throw e;
        }
    }

    public List<Medecin> getAllMedecins() throws SQLException {
        List<Medecin> list = new ArrayList<>();
        Connection conn = MyConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "getAllMedecins failed", e);
            throw e;
        }
        return list;
    }

    public Medecin findByEmail(String email) throws SQLException {
        Connection conn = MyConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(SELECT_BY_EMAIL)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "findByEmail failed", e);
            throw e;
        }
        return null;
    }

    public Medecin findById(int id) throws SQLException {
        Connection conn = MyConnection.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(SELECT_BY_ID)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "findById failed", e);
            throw e;
        }
        return null;
    }

    private static Medecin mapRow(ResultSet rs) throws SQLException {
        Medecin m = new Medecin(
                rs.getInt("id"),
                rs.getString("nom"),
                rs.getString("prenom"),
                rs.getString("specialite"),
                rs.getString("telephone"),
                rs.getString("email"));
        m.setPasswordHash(rs.getString("password_hash"));
        m.setPhotoPath(rs.getString("photo_path"));
        m.setLocalisation(rs.getString("localisation"));
        m.setLocalisationMapsUrl(rs.getString("localisation_maps_url"));
        return m;
    }
}
