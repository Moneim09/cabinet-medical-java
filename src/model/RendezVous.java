package model;

import java.sql.Date;
import java.sql.Time;

public class RendezVous {

    private int id;
    private Date dateRdv;
    private Time heure;
    private String status;
    private int patientId;
    private int medecinId;
    private boolean reminderSent;

    public RendezVous() {
    }

    public RendezVous(int id, Date dateRdv, Time heure, String status, int patientId, int medecinId) {
        this.id = id;
        this.dateRdv = dateRdv;
        this.heure = heure;
        this.status = status;
        this.patientId = patientId;
        this.medecinId = medecinId;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Date getDateRdv() {
        return dateRdv;
    }

    public void setDateRdv(Date dateRdv) {
        this.dateRdv = dateRdv;
    }

    public Time getHeure() {
        return heure;
    }

    public void setHeure(Time heure) {
        this.heure = heure;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getPatientId() {
        return patientId;
    }

    public void setPatientId(int patientId) {
        this.patientId = patientId;
    }

    public int getMedecinId() {
        return medecinId;
    }

    public void setMedecinId(int medecinId) {
        this.medecinId = medecinId;
    }

    public boolean isReminderSent() {
        return reminderSent;
    }

    public void setReminderSent(boolean reminderSent) {
        this.reminderSent = reminderSent;
    }

    @Override
    public String toString() {
        return "RendezVous{"
                + "id=" + id
                + ", dateRdv=" + dateRdv
                + ", heure=" + heure
                + ", status='" + status + '\''
                + ", patientId=" + patientId
                + ", medecinId=" + medecinId
                + ", reminderSent=" + reminderSent
                + '}';
    }
}
