package com.campus.forum.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.campus.forum.entity.Notification;
import com.campus.forum.entity.User;
import com.campus.forum.mapper.NotificationMapper;
import com.campus.forum.mapper.UserMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NotificationService {

    private final NotificationMapper notificationMapper;
    private final UserMapper userMapper;

    public NotificationService(NotificationMapper notificationMapper, UserMapper userMapper) {
        this.notificationMapper = notificationMapper;
        this.userMapper = userMapper;
    }

    /** 发送通知，content 传动作描述，昵称在此拼接 */
    public void send(Long userId, Long fromUserId, String type,
                     Long postId, Long commentId, String action) {
        if (userId == null || userId.equals(fromUserId)) {
            return;
        }
        User fromUser = userMapper.selectById(fromUserId);
        String nickname = fromUser == null ? "某同学" : fromUser.getNickname();

        Notification notification = new Notification();
        notification.setUserId(userId);
        notification.setFromUserId(fromUserId);
        notification.setType(type);
        notification.setPostId(postId);
        notification.setCommentId(commentId);
        notification.setContent(nickname + " " + action);
        notification.setIsRead(0);
        notificationMapper.insert(notification);
    }

    public List<Notification> list(Long userId) {
        return notificationMapper.selectList(new LambdaQueryWrapper<Notification>()
                .eq(Notification::getUserId, userId)
                .orderByDesc(Notification::getCreatedAt));
    }

    public long unreadCount(Long userId) {
        return notificationMapper.selectCount(new LambdaQueryWrapper<Notification>()
                .eq(Notification::getUserId, userId)
                .eq(Notification::getIsRead, 0));
    }

    public void markAllRead(Long userId) {
        notificationMapper.update(null, new LambdaUpdateWrapper<Notification>()
                .eq(Notification::getUserId, userId)
                .set(Notification::getIsRead, 1));
    }
}