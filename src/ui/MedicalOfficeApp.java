package ui;

import javafx.application.Application;
import javafx.stage.Stage;
import services.RendezVousReminderService;
import utils.MyConnection;
import utils.Session;

import java.io.IOException;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.logging.Logger;

public class MedicalOfficeApp extends Application {

    private static final Logger LOGGER = Logger.getLogger(MedicalOfficeApp.class.getName());
    private ScheduledExecutorService reminderScheduler;

    @Override
    public void start(Stage stage) throws IOException {
        Navigator.init(stage);
        Navigator.showLogin();
        stage.show();

        reminderScheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "rdv-reminders");
            t.setDaemon(true);
            return t;
        });
        reminderScheduler.scheduleAtFixedRate(
                () -> {
                    try {
                        new RendezVousReminderService().processReminders();
                    } catch (Throwable t) {
                        LOGGER.log(Level.FINE, "Rappels RDV", t);
                    }
                },
                2,
                30,
                TimeUnit.MINUTES);
    }

    @Override
    public void stop() {
        if (reminderScheduler != null) {
            reminderScheduler.shutdown();
        }
        Session.clear();
        MyConnection.closeSingletonIfOpen();
    }
}
