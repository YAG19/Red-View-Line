package com.productreview.notification.consumer;

import com.productreview.common.event.NotificationEvent;
import com.productreview.common.util.KafkaConstants;
import com.productreview.notification.service.NotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class NotificationConsumer {
    private static final Logger logger = LoggerFactory.getLogger(NotificationConsumer.class);

    private final NotificationService notificationService;

    public NotificationConsumer(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @KafkaListener(topics = KafkaConstants.NOTIFICATIONS_TOPIC, groupId = KafkaConstants.GROUP_ID_NOTIFICATIONS, containerFactory = "kafkaListenerContainerFactory")
    public void consumeNotificationEvent(NotificationEvent event) {
        logger.info("Received notification event: {}", event.getEventId());
        try {
            notificationService.processNotification(event);
        } catch (Exception e) {
            logger.error("Error processing notification event: {}", event.getEventId(), e);
        }
    }
}
