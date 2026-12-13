
package com.tetraxchange.admin.client;

import com.tetraxchange.common.Result;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@FeignClient(name = "service-notification")
public interface NotificationClient {

    record AnnouncementRequest(
            List<Long> recipientUserIds,
            String title,
            String message
    ) {}

    @PostMapping("/notifications/admin/announcements")
    Result<Integer> announce(
            @RequestBody AnnouncementRequest request
    );
}