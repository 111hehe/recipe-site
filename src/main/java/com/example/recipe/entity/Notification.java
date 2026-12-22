package com.example.recipe.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;
//notification 表，用于存储消息通知
//买家下单后，系统会给厨师插入一条通知；
// 厨师更新订单状态后，系统会给买家插入一条通知。
@Data
@TableName("notification")
public class Notification {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;//这条消息发给哪个用户

    private String title;

    private String content;

    @TableField("is_read")
    private Integer isRead;//是否已读：0 表示未读，1 表示已读

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private LocalDateTime createdAt;
}