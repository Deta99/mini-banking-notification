package com.banking.notification.service;

import com.banking.notification.dto.TransactionEvent;
import com.banking.notification.entity.Notification;
import com.banking.notification.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public void processTransaction(TransactionEvent event) {
        log.info("Processing transaction event for account: {}", event.getAccountNumber());

        Notification notification = new Notification();
        notification.setTransactionId(event.getId());
        notification.setAccountNumber(event.getAccountNumber());
        notification.setAmount(event.getAmount());
        notification.setType(event.getType());
        notification.setMessage(buildMessage(event));

        notificationRepository.save(notification);
        log.info("Notification saved for transaction id: {}", event.getId());
    }

    public List<Notification> getNotificationsByAccount(String accountNumber) {
        return notificationRepository.findByAccountNumber(accountNumber);
    }

    private String buildMessage(TransactionEvent event) {
        return String.format(
                "Account %s — %s of $%s processed successfully.",
                event.getAccountNumber(),
                event.getType(),
                event.getAmount());
    }
}