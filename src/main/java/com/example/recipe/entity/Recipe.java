package com.example.recipe.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("recipe")//菜谱表
public class Recipe {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String title;//菜谱标题

    private String category;//菜谱分类

    private String summary;//

    private String cover;

    private String ingredients;//食材

    private String steps;//做法

    private Long authorId;//发布的厨师

    private Integer status;//审核状态（0 表示待审核、1 表示已发布、2 表示已拒绝）。

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private LocalDateTime createdAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private LocalDateTime updatedAt;
}