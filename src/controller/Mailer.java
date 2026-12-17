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
import java.util.Properties;

public class Mailer
{
    public static String send(String to, String subject, String body)
    {
        try
        {
            Properties fileProps = new Properties();

            try (FileInputStream in = new FileInputStream("db.properties"))
            {
                fileProps.load(in);
            }

            String host = fileProps.getProperty("mail.smtp.host", "smtp.gmail.com");
            String port = fileProps.getProperty("mail.smtp.port", "587");
            String username = fileProps.getProperty("mail.username");
            String password = fileProps.getProperty("mail.password");

            if (username == null || password == null
                    || username.trim().isEmpty()
                    || password.trim().isEmpty())
            {
                return "Mail credentials are missing in db.properties";
            }

            Properties p = new Properties();
            p.put("mail.smtp.auth", "true");
            p.put("mail.smtp.starttls.enable", "true");
            p.put("mail.smtp.host", host);
            p.put("mail.smtp.port", port);
            p.put("mail.smtp.connectiontimeout", "10000");
            p.put("mail.smtp.timeout", "10000");

            Session session = Session.getInstance(p, new Authenticator()
            {
                @Override
                protected PasswordAuthentication getPasswordAuthentication()
                {
                    return new PasswordAuthentication(
                            username.trim(), password.replace(" ", ""));
                }
            });

            MimeMessage m = new MimeMessage(session);
            m.setFrom(new InternetAddress(username.trim()));
            m.setRecipients(Message.RecipientType.TO, InternetAddress.parse(to));
            m.setSubject(subject);
            m.setText(body);
            Transport.send(m);
            return null;
        }
        catch (MessagingException | java.io.IOException e)
        {
            return e.getMessage();
        }
    }
}
