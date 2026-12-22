package com.example.recipe.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.recipe.entity.Notification;
//消息通知表的数据访问层
//MyBatis-Plus 会根据这个接口对 notification 表进行增删改查。
public interface NotificationMapper extends BaseMapper<Notification> {
}