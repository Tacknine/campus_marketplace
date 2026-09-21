package com.campus.marketplace.notification.service;

import com.campus.marketplace.notification.dto.EmailRequest;
import com.campus.marketplace.notification.dto.NotificationRequest;
import com.campus.marketplace.notification.entity.Notification;
import com.campus.marketplace.notification.repository.NotificationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class NotificationService {

    private static final Logger logger = LoggerFactory.getLogger(NotificationService.class);

    private final NotificationRepository repository;
    private final JavaMailSender mailSender;
    private final String fromAddress;

    public NotificationService(
            NotificationRepository repository,
            JavaMailSender mailSender,
            @Value("${notification.mail.from}") String fromAddress
    ) {
        this.repository = repository;
        this.mailSender = mailSender;
        this.fromAddress = fromAddress;
    }

    // ================== EMAIL (EmailRequest) ==================
    public void sendEmail(EmailRequest request) {
        if (request == null || request.to() == null || request.to().isBlank()) {
            logger.warn("⚠️ Cannot send email — recipient is null or blank");
            return;
        }
        try {
            SimpleMailMessage email = new SimpleMailMessage();
            email.setFrom(fromAddress);
            email.setTo(request.to());
            email.setSubject(request.subject());
            email.setText(request.body());
            mailSender.send(email);
            logger.info("📧 Email sent to {}", request.to());
        } catch (Exception e) {
            logger.error("❌ Failed to send email to {}: {}", request.to(), e.getMessage(), e);
        }
    }

    // ================== EMAIL (String overload) ==================
    public void sendEmail(String to, String subject, String body) {
        if (to == null || to.isBlank()) {
            logger.warn("⚠️ Cannot send email — recipient is null");
            return;
        }
        sendEmail(new EmailRequest(to, subject, body));
    }

    // ================== CREATE NOTIFICATION ==================
    @Transactional
    public Notification create(NotificationRequest request) {
        Notification notification = new Notification();
        notification.setUserId(request.userId());
        notification.setTitle(request.title());
        notification.setMessage(request.message());
        notification.setType(request.type());
        notification.setRead(false);
        Notification saved = repository.save(notification);

        if (request.sendEmail()) {
            if (request.recipientEmail() == null || request.recipientEmail().isBlank()) {
                throw new IllegalArgumentException("recipientEmail is required when sendEmail is true");
            }
            sendEmail(new EmailRequest(request.recipientEmail(), request.title(), request.message()));
        }
        return saved;
    }

    @Transactional(readOnly = true)
    public List<Notification> findForUser(Long userId) {
        return repository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    @Transactional
    public void markAsRead(Long notificationId) {
        Notification notification = repository.findById(notificationId)
                .orElseThrow(() -> new IllegalArgumentException("Notification not found: " + notificationId));
        notification.setRead(true);
    }
}