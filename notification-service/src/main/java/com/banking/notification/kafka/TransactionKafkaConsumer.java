package com.banking.notification.kafka;

import com.banking.notification.dto.TransactionEvent;
import com.banking.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class TransactionKafkaConsumer {

    private final NotificationService notificationService;

    @KafkaListener(topics = "transactions", groupId = "notification-group", containerFactory = "kafkaListenerContainerFactory")
    public void consume(TransactionEvent event) {
        log.info("Received transaction event: {}", event);
        notificationService.processTransaction(event);
    }
}