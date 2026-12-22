package com.example.recipe.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.example.recipe.common.Result;
import com.example.recipe.entity.Notification;
import com.example.recipe.entity.User;
import com.example.recipe.mapper.NotificationMapper;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;
//消息通知控制器
@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationMapper notificationMapper;

    public NotificationController(NotificationMapper notificationMapper) {
        this.notificationMapper = notificationMapper;
    }

    private User currentUser(HttpSession session) {
        return (User) session.getAttribute("loginUser");
    }

    // 查看当前用户的消息
    @GetMapping
    public Result list(HttpSession session) {
        User user = currentUser(session);
        if (user == null) {
            return Result.fail("请先登录");
        }

        QueryWrapper<Notification> qw = new QueryWrapper<>();
        qw.eq("user_id", user.getId()).orderByDesc("id");
        return Result.ok(notificationMapper.selectList(qw));
    }

    // 把某条消息标为已读
    @PutMapping("/{id}/read")
    public Result read(@PathVariable Long id, HttpSession session) {
        User user = currentUser(session);
        if (user == null) {
            return Result.fail("请先登录");
        }

        Notification notification = notificationMapper.selectById(id);
        if (notification == null) {
            return Result.fail("消息不存在");
        }
        if (!notification.getUserId().equals(user.getId())) {
            return Result.fail("只能操作自己的消息");
        }

        notification.setIsRead(1);
        notificationMapper.updateById(notification);
        return Result.ok();
    }

    // 全部标为已读
    @PutMapping("/read-all")
    public Result readAll(HttpSession session) {
        User user = currentUser(session);
        if (user == null) {
            return Result.fail("请先登录");
        }

        UpdateWrapper<Notification> uw = new UpdateWrapper<>();
        uw.eq("user_id", user.getId()).eq("is_read", 0).set("is_read", 1);
        notificationMapper.update(null, uw);
        return Result.ok();
    }
}