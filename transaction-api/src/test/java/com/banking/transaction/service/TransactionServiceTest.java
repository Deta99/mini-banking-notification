package com.banking.transaction.service;

import com.banking.transaction.dto.TransactionRequest;
import com.banking.transaction.dto.TransactionResponse;
import com.banking.transaction.entity.Transaction;
import com.banking.transaction.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private KafkaTemplate<String, Object> kafkaTemplate;

    @InjectMocks
    private TransactionService transactionService;

    private Transaction savedTransaction;
    private TransactionRequest request;

    @BeforeEach
    void setUp() {
        request = new TransactionRequest();
        request.setAccountNumber("ACC-001");
        request.setAmount(BigDecimal.valueOf(500));
        request.setType("CREDIT");

        savedTransaction = new Transaction();
        savedTransaction.setId(1L);
        savedTransaction.setAccountNumber("ACC-001");
        savedTransaction.setAmount(BigDecimal.valueOf(500));
        savedTransaction.setType("CREDIT");
        savedTransaction.setStatus("PENDING");
    }

    @Test
    void shouldCreateTransactionAndPublishToKafka() {
        // Arrange
        when(transactionRepository.save(any(Transaction.class)))
                .thenReturn(savedTransaction);

        // Act
        TransactionResponse response = transactionService.createTransaction(request);

        // Assert
        assertThat(response).isNotNull();
        assertThat(response.getAccountNumber()).isEqualTo("ACC-001");
        assertThat(response.getAmount()).isEqualByComparingTo(BigDecimal.valueOf(500));
        assertThat(response.getType()).isEqualTo("CREDIT");
        assertThat(response.getStatus()).isEqualTo("PENDING");

        // Verify interactions
        verify(transactionRepository, times(1)).save(any(Transaction.class));
        verify(kafkaTemplate, times(1)).send(eq("transactions"), any(), any());
    }

    @Test
    void shouldReturnTransactionsByAccount() {
        // Arrange
        when(transactionRepository.findByAccountNumber("ACC-001"))
                .thenReturn(List.of(savedTransaction));

        // Act
        List<TransactionResponse> responses = transactionService.getByAccount("ACC-001");

        // Assert
        assertThat(responses).hasSize(1);
        assertThat(responses.get(0).getAccountNumber()).isEqualTo("ACC-001");

        verify(transactionRepository, times(1)).findByAccountNumber("ACC-001");
    }

    @Test
    void shouldReturnEmptyListWhenNoTransactionsFound() {
        // Arrange
        when(transactionRepository.findByAccountNumber("ACC-999"))
                .thenReturn(List.of());

        // Act
        List<TransactionResponse> responses = transactionService.getByAccount("ACC-999");

        // Assert
        assertThat(responses).isEmpty();
        verify(transactionRepository, times(1)).findByAccountNumber("ACC-999");
    }
}