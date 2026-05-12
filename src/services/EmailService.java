package services;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class EmailService {

    private static final Logger LOGGER = Logger.getLogger(EmailService.class.getName());

    private final Properties props = new Properties();

    public EmailService() {
        Path p = Path.of(System.getProperty("user.dir"), "config", "email.properties");
        if (Files.isRegularFile(p)) {
            try (InputStream in = Files.newInputStream(p)) {
                props.load(in);
            } catch (IOException e) {
                LOGGER.log(Level.WARNING, "Impossible de lire config/email.properties", e);
            }
        }
    }

    public boolean isConfigured() {
        String host = props.getProperty("smtp.host", "").trim();
        String from = props.getProperty("mail.from", "").trim();
        return !host.isEmpty() && !from.isEmpty();
    }

    public void sendMail(String to, String subject, String text) throws Exception {
        if (to == null || to.isBlank()) {
            throw new IllegalArgumentException("Destinataire vide");
        }
        String host = props.getProperty("smtp.host", "").trim();
        int port = Integer.parseInt(props.getProperty("smtp.port", "587").trim());
        String user = props.getProperty("smtp.username", "").trim();
        String pass = props.getProperty("smtp.password", "");
        String from = props.getProperty("mail.from", "").trim();

        Properties mailProps = new Properties();
        mailProps.put("mail.smtp.host", host);
        mailProps.put("mail.smtp.port", String.valueOf(port));
        mailProps.put("mail.smtp.auth", "true");
        mailProps.put("mail.smtp.starttls.enable", props.getProperty("smtp.starttls", "true"));

        jakarta.mail.Session session =
                jakarta.mail.Session.getInstance(
                        mailProps,
                        new jakarta.mail.Authenticator() {
                            @Override
                            protected jakarta.mail.PasswordAuthentication getPasswordAuthentication() {
                                return new jakarta.mail.PasswordAuthentication(user, pass);
                            }
                        });

        jakarta.mail.internet.MimeMessage msg = new jakarta.mail.internet.MimeMessage(session);
        msg.setFrom(new jakarta.mail.internet.InternetAddress(from));
        msg.setRecipients(jakarta.mail.Message.RecipientType.TO, jakarta.mail.internet.InternetAddress.parse(to));
        msg.setSubject(subject, "UTF-8");
        msg.setText(text, "UTF-8");
        jakarta.mail.Transport.send(msg);
    }
}
