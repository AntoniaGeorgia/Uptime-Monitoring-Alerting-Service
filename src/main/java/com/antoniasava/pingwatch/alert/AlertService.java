package com.antoniasava.pingwatch.alert;

import com.antoniasava.pingwatch.check.CheckOutcome;
import com.antoniasava.pingwatch.monitor.Monitor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

@Service
public class AlertService {

    private static final Logger log = LoggerFactory.getLogger(AlertService.class);

    private final ObjectProvider<JavaMailSender> mailSender;
    private final String emailTo;
    private final String emailFrom;
    private final DateTimeFormatter formatter;

    public AlertService(ObjectProvider<JavaMailSender> mailSender,
                        @Value("${pingwatch.alerts.email-to:}") String emailTo,
                        @Value("${pingwatch.alerts.email-from:pingwatch@localhost}") String emailFrom,
                        @Value("${pingwatch.timezone:Europe/Bucharest}") String timezone) {
        this.mailSender = mailSender;
        this.emailTo = emailTo;
        this.emailFrom = emailFrom;
        this.formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss z").withZone(ZoneId.of(timezone));
    }

    public void monitorDown(Monitor monitor, CheckOutcome outcome, Instant checkedAt) {
        String reason = outcome.errorMessage() != null ? outcome.errorMessage() : "HTTP " + outcome.statusCode();
        String subject = "[PingWatch] " + monitor.getName() + " is DOWN";
        String body = """
                %s is not responding.

                URL: %s
                Time: %s
                Reason: %s
                """.formatted(monitor.getName(), monitor.getUrl(), formatter.format(checkedAt), reason);
        send(subject, body);
    }

    public void monitorRecovered(Monitor monitor, CheckOutcome outcome, Instant checkedAt) {
        String subject = "[PingWatch] " + monitor.getName() + " is back UP";
        String body = """
                %s is responding again.

                URL: %s
                Time: %s
                Status code: %s
                Response time: %d ms
                """.formatted(monitor.getName(), monitor.getUrl(), formatter.format(checkedAt),
                outcome.statusCode(), outcome.responseTimeMs());
        send(subject, body);
    }

    private void send(String subject, String body) {
        log.warn(subject);
        JavaMailSender sender = mailSender.getIfAvailable();
        if (sender == null || emailTo.isBlank()) {
            log.info("Email alerts are not configured, skipping email");
            return;
        }

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(emailTo);
        message.setFrom(emailFrom);
        message.setSubject(subject);
        message.setText(body);
        try {
            sender.send(message);
        } catch (MailException e) {
            log.error("Failed to send alert email", e);
        }
    }
}
