package services;

import java.sql.Date;
import java.sql.Time;

public final class ReminderCandidate {

    private final int rendezVousId;
    private final Date dateRdv;
    private final Time heure;
    private final String patientPrenom;
    private final String patientNom;
    private final String patientEmail;
    private final String medecinPrenom;
    private final String medecinNom;
    private final String medecinEmail;
    private final String specialite;

    public ReminderCandidate(
            int rendezVousId,
            Date dateRdv,
            Time heure,
            String patientPrenom,
            String patientNom,
            String patientEmail,
            String medecinPrenom,
            String medecinNom,
            String medecinEmail,
            String specialite) {
        this.rendezVousId = rendezVousId;
        this.dateRdv = dateRdv;
        this.heure = heure;
        this.patientPrenom = patientPrenom;
        this.patientNom = patientNom;
        this.patientEmail = patientEmail;
        this.medecinPrenom = medecinPrenom;
        this.medecinNom = medecinNom;
        this.medecinEmail = medecinEmail;
        this.specialite = specialite;
    }

    public int getRendezVousId() {
        return rendezVousId;
    }

    public Date getDateRdv() {
        return dateRdv;
    }

    public Time getHeure() {
        return heure;
    }

    public String getPatientPrenom() {
        return patientPrenom;
    }

    public String getPatientNom() {
        return patientNom;
    }

    public String getPatientEmail() {
        return patientEmail;
    }

    public String getMedecinPrenom() {
        return medecinPrenom;
    }

    public String getMedecinNom() {
        return medecinNom;
    }

    public String getMedecinEmail() {
        return medecinEmail;
    }

    public String getSpecialite() {
        return specialite;
    }
}
