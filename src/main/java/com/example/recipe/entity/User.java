package com.example.recipe.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.time.LocalDateTime;
//数据库User表
@Data
@TableName("users")//指定对应的表名
public class User {

    @TableId(type = IdType.AUTO)//主键
    private Long id;

    private String username;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    //前端可以传密码给后端，但后端返回数据时不会把密码返回给前端
    private String password;

    private String nickname;

    @TableField("user_role")//把 Java 字段 role 对应到数据库列 user_role
    private String role;

    private Integer status;
//当后端返回 JSON 时，把时间按这个格式输出
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private LocalDateTime createdAt;
}