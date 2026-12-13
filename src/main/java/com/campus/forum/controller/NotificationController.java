package com.campus.forum.controller;

import com.campus.forum.common.Result;
import com.campus.forum.entity.Notification;
import com.campus.forum.service.NotificationService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    public Result<List<Notification>> list(@RequestAttribute Long userId) {
        return Result.success(notificationService.list(userId));
    }

    @GetMapping("/unread-count")
    public Result<Long> unreadCount(@RequestAttribute Long userId) {
        return Result.success(notificationService.unreadCount(userId));
    }

    @PutMapping("/read-all")
    public Result<Void> readAll(@RequestAttribute Long userId) {
        notificationService.markAllRead(userId);
        return Result.success();
    }
}