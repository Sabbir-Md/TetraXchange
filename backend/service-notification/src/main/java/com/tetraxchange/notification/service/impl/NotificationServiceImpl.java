package com.tetraxchange.notification.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.tetraxchange.common.Notification;
import com.tetraxchange.notification.dto.request.CreateNotificationRequest;
import com.tetraxchange.notification.mapper.NotificationMapper;
import com.tetraxchange.notification.service.INotificationService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class NotificationServiceImpl
        extends ServiceImpl<NotificationMapper, Notification>
        implements INotificationService {

    @Override
    public Notification create(CreateNotificationRequest request) {
        Notification notification = new Notification();
        notification.setUserId(request.getUserId());
        notification.setTitle(request.getTitle());
        notification.setMessage(request.getMessage());
        notification.setType(request.getType());
        notification.setIsRead(false);
        notification.setCreatedAt(LocalDateTime.now());

        save(notification);
        return notification;
    }

    @Override
    public Notification findById(Long id) {
        return getById(id);
    }

    @Override
    public List<Notification> findAllByUserId(Long userId) {
        return list(new LambdaQueryWrapper<Notification>()
                .eq(Notification::getUserId, userId)
                .orderByDesc(Notification::getCreatedAt));
    }

    @Override
    public boolean markAsRead(Long id) {
        Notification notification = getById(id);

        if (notification == null) {
            return false;
        }

        notification.setIsRead(true);
        return updateById(notification);
    }
}