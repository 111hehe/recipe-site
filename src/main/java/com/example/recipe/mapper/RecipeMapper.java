package com.example.recipe.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.recipe.entity.Recipe;
//菜谱表的数据访问层
//自动拥有菜谱的增删改查方法。
public interface RecipeMapper extends BaseMapper<Recipe> {
}