package services;

import model.RendezVous;

public final class RendezVousListeItem {

    private final RendezVous rdv;
    private final String patientPrenom;
    private final String patientNom;
    private final String patientEmail;

    public RendezVousListeItem(
            RendezVous rdv,
            String patientPrenom,
            String patientNom,
            String patientEmail) {
        this.rdv = rdv;
        this.patientPrenom = patientPrenom;
        this.patientNom = patientNom;
        this.patientEmail = patientEmail;
    }

    public RendezVous getRdv() {
        return rdv;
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
}
