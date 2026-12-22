package com.example.recipe.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;
//数据库中order表
@Data
@TableName("orders")
public class RecipeOrder {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long recipeId;

    private String recipeTitle;

    private Long buyerId;//下订单的用户

    private String buyerName;

    private Long chefId;//记录接单的厨师

    private String chefName;

    private String remark;

    private Integer status;//订单状态：0 为待接单，1 为已接单，2 为已完成，3 为已拒绝。

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private LocalDateTime createdAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private LocalDateTime updatedAt;
}