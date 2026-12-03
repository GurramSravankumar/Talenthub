package com.sk.talenthub.notification.dtos;

import java.time.LocalDateTime;

import com.sk.talenthub.notification.enums.NotificationType;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class NotificationResponse {

    private Long id;
    private String title;
    private String message;
    private NotificationType type;
    private boolean read;
    private LocalDateTime createdAt;
}
