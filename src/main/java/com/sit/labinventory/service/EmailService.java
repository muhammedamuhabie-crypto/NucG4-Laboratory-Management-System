package com.sit.labinventory.service;

import jakarta.mail.Authenticator;

import jakarta.mail.Message;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

import java.util.Properties;

/**
 * Sends password recovery messages through an authenticated SMTP server.
 */
public class EmailService {

    /**
     * Sends a password recovery verification code for users.
     *
     * @param recipient registered staff email address
     * @param code six-digit verification code
     */
    public void sendPasswordResetCode(String recipient, String code) {
        String sender = System.getenv("NUCG4_EMAIL_ADDRESS");
        String appPassword = System.getenv("NUCG4_EMAIL_APP_PASSWORD");

        if (sender == null || sender.isBlank()
                || appPassword == null || appPassword.isBlank()) {
            throw new IllegalStateException(
                    "Email service is not configured."
            );
        }

        Properties properties = new Properties();
        properties.put("mail.smtp.host", "smtp.gmail.com");
        properties.put("mail.smtp.port", "587");
        properties.put("mail.smtp.auth", "true");
        properties.put("mail.smtp.starttls.enable", "true");
        properties.put("mail.smtp.starttls.required", "true");
        properties.put("mail.smtp.connectiontimeout", "10000");
        properties.put("mail.smtp.timeout", "10000");
        properties.put("mail.smtp.writetimeout", "10000");

        Session session = Session.getInstance(
                properties,
                new Authenticator() {
                    @Override
                    protected PasswordAuthentication getPasswordAuthentication() {
                        return new PasswordAuthentication(sender, appPassword);
                    }
                }
        );

        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(sender));
            message.setRecipient(
                    Message.RecipientType.TO,
                    new InternetAddress(recipient)
            );
            message.setSubject("NucG4 Password Recovery");
            message.setText(
                    "A password recovery request was made for your NucG4 account.\n\n"
                            + "Your verification code is: " + code + "\n\n"
                            + "This code expires in 10 minutes and can only be used once.\n"
                            + "If you did not request this code, you can ignore this email."
            );
            

            Transport.send(message);
        } catch (Exception exception) {
            throw new IllegalStateException(
                    "The password recovery email could not be sent.",
                    exception
            );
        }
    }
}


