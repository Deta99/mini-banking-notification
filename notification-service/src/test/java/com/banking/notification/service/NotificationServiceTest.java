package com.banking.notification.service;

import com.banking.notification.dto.TransactionEvent;
import com.banking.notification.entity.Notification;
import com.banking.notification.repository.NotificationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock
    private NotificationRepository notificationRepository;

    @InjectMocks
    private NotificationService notificationService;

    private TransactionEvent event;

    @BeforeEach
    void setUp() {
        event = new TransactionEvent();
        event.setId(1L);
        event.setAccountNumber("ACC-001");
        event.setAmount(BigDecimal.valueOf(500));
        event.setType("CREDIT");
        event.setStatus("PENDING");
    }

    @Test
    void shouldSaveNotificationWhenTransactionEventReceived() {
        // Arrange
        when(notificationRepository.save(any(Notification.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        notificationService.processTransaction(event);

        // Assert - capture what was saved
        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
        verify(notificationRepository, times(1)).save(captor.capture());

        Notification saved = captor.getValue();
        assertThat(saved.getTransactionId()).isEqualTo(1L);
        assertThat(saved.getAccountNumber()).isEqualTo("ACC-001");
        assertThat(saved.getAmount()).isEqualByComparingTo(BigDecimal.valueOf(500));
        assertThat(saved.getMessage()).contains("ACC-001");
        assertThat(saved.getMessage()).contains("CREDIT");
        assertThat(saved.getMessage()).contains("500");
    }

    @Test
    void shouldReturnNotificationsByAccount() {
        // Arrange
        Notification notification = new Notification();
        notification.setAccountNumber("ACC-001");
        when(notificationRepository.findByAccountNumber("ACC-001"))
                .thenReturn(List.of(notification));

        // Act
        List<Notification> result = notificationService.getNotificationsByAccount("ACC-001");

        // Assert
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getAccountNumber()).isEqualTo("ACC-001");
        verify(notificationRepository, times(1)).findByAccountNumber("ACC-001");
    }

    @Test
    void shouldBuildCorrectNotificationMessage() {
        // Arrange
        when(notificationRepository.save(any(Notification.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        notificationService.processTransaction(event);

        // Assert
        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
        verify(notificationRepository).save(captor.capture());

        String message = captor.getValue().getMessage();
        assertThat(message).isEqualTo(
                "Account ACC-001 — CREDIT of $500 processed successfully.");
    }
}