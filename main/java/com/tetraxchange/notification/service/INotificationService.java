package com.tetraxchange.notification.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.tetraxchange.common.Notification;
import com.tetraxchange.notification.dto.request.CreateNotificationRequest;

import java.util.List;

public interface INotificationService extends IService<Notification> {

    Notification create(CreateNotificationRequest request);

    Notification findById(Long id);

    List<Notification> findAllByUserId(Long userId);

    boolean markAsRead(Long id);
}