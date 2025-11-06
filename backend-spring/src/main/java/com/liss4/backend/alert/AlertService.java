package com.liss4.backend.alert;

import com.liss4.backend.aoi.Aoi;
import com.liss4.backend.process.ChangeEvent;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class AlertService {
    private final AlertRepository repo;
    private final JavaMailSender mailSender;

    @Value("${alert.to.email:}")
    private String alertToEmail;

    public AlertService(AlertRepository repo, JavaMailSender mailSender) {
        this.repo = repo;
        this.mailSender = mailSender;
    }

    public Alert createAndSend(Aoi aoi, ChangeEvent ce, String message) {
        Alert alert = new Alert();
        alert.setAoi(aoi);
        alert.setChangeEvent(ce);
        alert.setMessage(message);
        Alert saved = repo.save(alert);
        try {
            if (alertToEmail != null && !alertToEmail.isBlank()) {
                SimpleMailMessage mail = new SimpleMailMessage();
                mail.setTo(alertToEmail);
                mail.setSubject("[LISS4 Change Alert] Significant change detected");
                mail.setText(message);
                mailSender.send(mail);
            }
        } catch (Exception ignored) {}
        return saved;
    }
}