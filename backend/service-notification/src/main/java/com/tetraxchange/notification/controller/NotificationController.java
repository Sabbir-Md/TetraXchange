package com.tetraxchange.notification.controller;

import com.tetraxchange.common.Notification;
import com.tetraxchange.common.Result;
import com.tetraxchange.notification.dto.request.CreateNotificationRequest;
import com.tetraxchange.notification.dto.response.NotificationResponse;
import com.tetraxchange.notification.service.INotificationService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/notification")
public class NotificationController {

    @Resource
    private INotificationService notificationService;

    @PostMapping("/Create")
    public Result<NotificationResponse> create(
            @RequestBody CreateNotificationRequest request) {

        Notification notification = notificationService.create(request);
        return Result.success(NotificationResponse.from(notification));
    }

    @GetMapping("/Find/{id}")
    public Result<NotificationResponse> findById(@PathVariable Long id) {
        Notification notification = notificationService.findById(id);

        if (notification == null) {
            return Result.success(null);
        }

        return Result.success(NotificationResponse.from(notification));
    }

    @GetMapping("/FindAll/{userId}")
    public Result<List<NotificationResponse>> findAll(
            @PathVariable Long userId) {

        List<NotificationResponse> responses =
                notificationService.findAllByUserId(userId)
                        .stream()
                        .map(NotificationResponse::from)
                        .collect(Collectors.toList());

        return Result.success(responses);
    }

    @PutMapping("/Read/{id}")
    public Result<Boolean> markAsRead(@PathVariable Long id) {
        return Result.success(notificationService.markAsRead(id));
    }
}