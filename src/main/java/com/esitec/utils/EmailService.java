package com.esitec.utils;

import jakarta.mail.*;
import jakarta.mail.internet.*;
import java.util.Properties;

public class EmailService {

    private static final String SMTP_HOST = "smtp.gmail.com";
    private static final String SMTP_PORT = "587";
    private static String EMAIL_FROM = "esitec.cahier@gmail.com";
    private static String EMAIL_PASS = "";

    public static boolean envoyerEmail(String destinataire, String sujet, String corps) {
        try {
            Properties props = new Properties();
            props.put("mail.smtp.auth", "true");
            props.put("mail.smtp.starttls.enable", "true");
            props.put("mail.smtp.host", SMTP_HOST);
            props.put("mail.smtp.port", SMTP_PORT);
            props.put("mail.smtp.ssl.trust", SMTP_HOST);

            Session session = Session.getInstance(props, new Authenticator() {
                @Override
                protected PasswordAuthentication getPasswordAuthentication() {
                    return new PasswordAuthentication(EMAIL_FROM, EMAIL_PASS);
                }
            });

            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(EMAIL_FROM, "ESITEC - Cahier de Texte"));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(destinataire));
            message.setSubject(sujet);

            MimeBodyPart htmlPart = new MimeBodyPart();
            htmlPart.setContent(corps, "text/html; charset=UTF-8");
            Multipart multipart = new MimeMultipart();
            multipart.addBodyPart(htmlPart);
            message.setContent(multipart);

            Transport.send(message);
            return true;
        } catch (Exception e) {
            System.err.println("Erreur envoi email : " + e.getMessage());
            return false;
        }
    }

    public static String templateBienvenue(String prenom, String email, String motDePasse, String role) {
        return "<div style=\"font-family:Helvetica,sans-serif;max-width:600px;margin:0 auto;\">"
            + "<div style=\"background:#1a56db;padding:20px 30px;\">"
            + "<h2 style=\"color:white;margin:0;\">Cahier de Texte Numerique - ESITEC</h2>"
            + "</div>"
            + "<div style=\"background:white;padding:30px;\">"
            + "<h3>Bienvenue, " + prenom + " !</h3>"
            + "<p>Votre compte a ete cree sur la plateforme ESITEC.</p>"
            + "<p><strong>Email :</strong> " + email + "</p>"
            + "<p><strong>Mot de passe :</strong> " + motDePasse + "</p>"
            + "<p><strong>Role :</strong> " + role + "</p>"
            + "<p style=\"color:#6b7280;font-size:13px;\">Veuillez changer votre mot de passe a la premiere connexion.</p>"
            + "</div>"
            + "</div>";
    }

    public static String templateValidation(String prenom, String matiere, String date, boolean valide) {
        String couleur = valide ? "#059669" : "#dc2626";
        String statut  = valide ? "VALIDEE" : "REJETEE";
        return "<div style=\"font-family:Helvetica,sans-serif;max-width:600px;margin:0 auto;\">"
            + "<div style=\"background:#1a56db;padding:20px 30px;\">"
            + "<h2 style=\"color:white;margin:0;\">Notification de seance</h2>"
            + "</div>"
            + "<div style=\"background:white;padding:30px;\">"
            + "<p>Bonjour <strong>" + prenom + "</strong>,</p>"
            + "<p>Votre seance du <strong>" + date + "</strong> pour le cours <strong>" + matiere + "</strong> a ete :</p>"
            + "<p style=\"color:" + couleur + ";font-size:18px;font-weight:bold;\">" + statut + "</p>"
            + "</div>"
            + "</div>";
    }

    public static void setConfig(String email, String password) {
        EMAIL_FROM = email;
        EMAIL_PASS = password;
    }

    public static boolean isConfigured() {
        return !EMAIL_PASS.isEmpty();
    }
}
