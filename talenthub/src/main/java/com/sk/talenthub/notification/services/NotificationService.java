package com.sk.talenthub.notification.services;

import java.util.List;

import com.sk.talenthub.notification.dtos.NotificationResponse;
import com.sk.talenthub.notification.enums.NotificationType;
import com.sk.talenthub.user.entity.User;

public interface NotificationService {

    void create(
            User user,
            String title,
            String message,
            NotificationType type
    );

    List<NotificationResponse> getMyNotifications(User user);

    void markAsRead(User user, Long notificationId);

    void markAllAsRead(User user);
}