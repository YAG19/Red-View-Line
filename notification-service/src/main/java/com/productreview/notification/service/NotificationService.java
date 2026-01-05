package com.productreview.notification.service;

import com.productreview.common.event.NotificationEvent;
import com.productreview.notification.model.UserPreference;
import com.productreview.notification.repository.UserPreferenceRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {
    private static final Logger logger = LoggerFactory.getLogger(NotificationService.class);

    private final UserPreferenceRepository preferenceRepository;
    private final EmailService emailService;
    private final SimpMessagingTemplate messagingTemplate;

    public NotificationService(UserPreferenceRepository preferenceRepository,
            EmailService emailService,
            SimpMessagingTemplate messagingTemplate) {
        this.preferenceRepository = preferenceRepository;
        this.emailService = emailService;
        this.messagingTemplate = messagingTemplate;
    }

    public void processNotification(NotificationEvent event) {
        logger.info("Processing notification event: {} for user: {}", event.getType(), event.getRecipientId());

        UserPreference preference = preferenceRepository.findByUserId(event.getRecipientId())
                .orElseGet(() -> new UserPreference(event.getRecipientId()));

        if (!isNotificationTypeEnabled(preference, event.getType())) {
            logger.info("Notification type {} is disabled for user {}", event.getType(), event.getRecipientId());
            return;
        }

        if (preference.isPushEnabled()) {
            sendPushNotification(event);
        }

        if (preference.isEmailEnabled()) {
            sendEmailNotification(event);
        }
    }

    private boolean isNotificationTypeEnabled(UserPreference preference, String type) {
        return preference.getEnabledTypes().contains(type);
    }

    private void sendPushNotification(NotificationEvent event) {
        logger.debug("Sending push notification to user {}", event.getRecipientId());
        messagingTemplate.convertAndSendToUser(
                event.getRecipientId(),
                "/queue/notifications",
                event);
    }

    private void sendEmailNotification(NotificationEvent event) {
        // In a real app, we'd fetch the user's email from the Auth service or a User
        // service
        // For this implementation, we'll use a placeholder or assume recipientId could
        // be an email
        String email = event.getRecipientId() + "@example.com";
        logger.debug("Sending email notification to {}", email);
        emailService.sendEmail(email, "Product Review Notification: " + event.getType(), event.getMessage());
    }
}
