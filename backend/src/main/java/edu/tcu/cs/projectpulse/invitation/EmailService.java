package edu.tcu.cs.projectpulse.invitation;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {
    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    private final JavaMailSender mailSender;
    private final String from;
    private final String registrationBaseUrl;

    public EmailService(JavaMailSender mailSender,
                        @Value("${app.mail.from}") String from,
                        @Value("${app.mail.registration-base-url}") String registrationBaseUrl) {
        this.mailSender = mailSender;
        this.from = from;
        this.registrationBaseUrl = registrationBaseUrl;
    }

    /**
     * Sends an invitation email. If bodyTemplate is provided, replaces the "[Registration link]"
     * placeholder with the actual link. Otherwise uses a minimal default body.
     */
    public void sendInvitation(String to, String token, String bodyTemplate) {
        String link = registrationBaseUrl + "?token=" + token;
        String subject = "Welcome to The Peer Evaluation Tool - Complete Your Registration";
        String body = (bodyTemplate != null && !bodyTemplate.isBlank())
                ? bodyTemplate.replace("[Registration link]", link)
                : "You have been invited to join The Peer Evaluation Tool.\n\nRegistration link: " + link
                  + "\n\nBest regards,\nPeer Evaluation Tool Team";
        send(to, subject, body);
    }

    public void sendReactivation(String to) {
        send(to,
             "Peer Evaluation Tool - Account Reactivated",
             "Hello,\n\nYour Peer Evaluation Tool account has been reactivated. "
             + "You may now log in to access the system.\n\n"
             + "Best regards,\nPeer Evaluation Tool Team");
    }

    public void sendTeamAssignment(String to, String teamName, String sectionName) {
        send(to, "Project Pulse - Team Assignment",
             "You have been assigned to team '" + teamName
             + "' in section '" + sectionName + "' on Project Pulse.");
    }

    public void sendTeamRemoval(String to, String teamName) {
        send(to, "Project Pulse - Removed from Team",
             "You have been removed from team '" + teamName + "' on Project Pulse.");
    }

    public void sendTeamDeletion(String to, String teamName) {
        send(to, "Project Pulse - Team Deleted",
             "The team '" + teamName + "' has been deleted from Project Pulse.");
    }

    private void send(String to, String subject, String text) {
        try {
            SimpleMailMessage msg = new SimpleMailMessage();
            msg.setFrom(from);
            msg.setTo(to);
            msg.setSubject(subject);
            msg.setText(text);
            mailSender.send(msg);
            log.info("Email '{}' sent to {}", subject, to);
        } catch (Exception e) {
            log.warn("Failed to send email '{}' to {}: {}", subject, to, e.getMessage());
        }
    }
}
