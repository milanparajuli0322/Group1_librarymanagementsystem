package controller;

import jakarta.mail.Authenticator;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class Mailer {

    public static String send(String to, String subject, String body) {
        try {
            Properties fileProps = new Properties();

            try (FileInputStream input = new FileInputStream("db.properties")) {
                fileProps.load(input);
            }

            String host = fileProps.getProperty("mail.smtp.host", "smtp.gmail.com");
            String port = fileProps.getProperty("mail.smtp.port", "587");
            String username = fileProps.getProperty("mail.username");
            String password = fileProps.getProperty("mail.password");

            if (username == null || password == null
                    || username.trim().isEmpty()
                    || password.trim().isEmpty()) {
                return "Mail credentials are missing in db.properties";
            }

            Properties mailProperties = new Properties();
            mailProperties.put("mail.smtp.auth", "true");
            mailProperties.put("mail.smtp.starttls.enable", "true");
            mailProperties.put("mail.smtp.host", host);
            mailProperties.put("mail.smtp.port", port);
            mailProperties.put("mail.smtp.connectiontimeout", "10000");
            mailProperties.put("mail.smtp.timeout", "10000");

            Session session = Session.getInstance(
                    mailProperties,
                    new Authenticator() {
                @Override
                protected PasswordAuthentication getPasswordAuthentication() {
                    return new PasswordAuthentication(
                            username.trim(),
                            password.replace(" ", "")
                    );
                }
            });

            MimeMessage message = new MimeMessage(session);
            message.setFrom(new InternetAddress(username.trim()));
            message.setRecipients(
                    Message.RecipientType.TO,
                    InternetAddress.parse(to)
            );
            message.setSubject(subject);
            message.setText(body);

            Transport.send(message);

            return null;

        } catch (MessagingException | IOException e) {
            return e.getMessage();
        }
    }
}
