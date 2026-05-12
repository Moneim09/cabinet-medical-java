package services;

import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class RendezVousReminderService {

    private static final Logger LOGGER = Logger.getLogger(RendezVousReminderService.class.getName());

    private final RendezVousService rendezVousService = new RendezVousService();
    private final EmailService emailService = new EmailService();

    public void processReminders() {
        if (!emailService.isConfigured()) {
            return;
        }
        try {
            for (ReminderCandidate c : rendezVousService.findPendingReminders()) {
                try {
                    String when = c.getDateRdv() + " à " + c.getHeure();
                    String patientBody =
                            "Bonjour "
                                    + c.getPatientPrenom()
                                    + ",\n\n"
                                    + "Rappel : vous avez un rendez-vous le "
                                    + when
                                    + " avec le Dr. "
                                    + c.getMedecinPrenom()
                                    + " "
                                    + c.getMedecinNom()
                                    + " ("
                                    + (c.getSpecialite() == null ? "" : c.getSpecialite())
                                    + ").\n\n"
                                    + "Cabinet médical";
                    String doctorBody =
                            "Bonjour Dr. "
                                    + c.getMedecinPrenom()
                                    + " "
                                    + c.getMedecinNom()
                                    + ",\n\n"
                                    + "Rappel : rendez-vous avec le patient "
                                    + c.getPatientPrenom()
                                    + " "
                                    + c.getPatientNom()
                                    + " le "
                                    + when
                                    + ".\n\n"
                                    + "Cabinet médical";
                    emailService.sendMail(
                            c.getPatientEmail(),
                            "Rappel : rendez-vous dans environ 24 heures",
                            patientBody);
                    emailService.sendMail(
                            c.getMedecinEmail(),
                            "Rappel : rendez-vous patient (24h)",
                            doctorBody);
                    rendezVousService.markReminderSent(c.getRendezVousId());
                } catch (Exception ex) {
                    LOGGER.log(Level.WARNING, "Échec rappel RDV id=" + c.getRendezVousId(), ex);
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Lecture des rappels RDV impossible", e);
        }
    }
}
