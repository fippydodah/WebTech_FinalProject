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

    public void sendInvitation(String to, String token) {
        String link = registrationBaseUrl + "?token=" + token;
        try {
            SimpleMailMessage msg = new SimpleMailMessage();
            msg.setFrom(from);
            msg.setTo(to);
            msg.setSubject("Project Pulse Invitation");
            msg.setText("You have been invited to register for Project Pulse.\n\nClick the link to complete registration:\n" + link);
            mailSender.send(msg);
            log.info("Invitation email sent to {}", to);
        } catch (Exception e) {
            // Don't fail invitation creation if mail server is unreachable in dev.
            log.warn("Failed to send invitation email to {} (link: {}): {}", to, link, e.getMessage());
        }
    }
}
