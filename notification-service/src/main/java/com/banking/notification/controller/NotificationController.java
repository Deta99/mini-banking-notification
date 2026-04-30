package com.banking.notification.controller;

import com.banking.notification.entity.Notification;
import com.banking.notification.service.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
@Tag(name = "Notifications", description = "Notification retrieval endpoints")
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping("/account/{accountNumber}")
    @Operation(summary = "Get all notifications by account number")
    public ResponseEntity<List<Notification>> getByAccount(
            @PathVariable String accountNumber) {
        return ResponseEntity.ok(notificationService.getNotificationsByAccount(accountNumber));
    }
}