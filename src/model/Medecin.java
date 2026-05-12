package model;

public class Medecin {

    private int id;
    private String nom;
    private String prenom;
    private String specialite;
    private String telephone;
    private String email;
    private String passwordHash;
    private String photoPath;
    private String localisation;
    private String localisationMapsUrl;

    public Medecin() {
    }

    public Medecin(int id, String nom, String prenom, String specialite, String telephone, String email) {
        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
        this.specialite = specialite;
        this.telephone = telephone;
        this.email = email;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public String getSpecialite() {
        return specialite;
    }

    public void setSpecialite(String specialite) {
        this.specialite = specialite;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getPhotoPath() {
        return photoPath;
    }

    public void setPhotoPath(String photoPath) {
        this.photoPath = photoPath;
    }

    public String getLocalisation() {
        return localisation;
    }

    public void setLocalisation(String localisation) {
        this.localisation = localisation;
    }

    public String getLocalisationMapsUrl() {
        return localisationMapsUrl;
    }

    public void setLocalisationMapsUrl(String localisationMapsUrl) {
        this.localisationMapsUrl = localisationMapsUrl;
    }

    public String getNomComplet() {
        return (prenom == null ? "" : prenom) + " " + (nom == null ? "" : nom);
    }

    @Override
    public String toString() {
        return "Medecin{"
                + "id=" + id
                + ", nom='" + nom + '\''
                + ", prenom='" + prenom + '\''
                + ", specialite='" + specialite + '\''
                + ", telephone='" + telephone + '\''
                + ", email='" + email + '\''
                + '}';
    }
}
