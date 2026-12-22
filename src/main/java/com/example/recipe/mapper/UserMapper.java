package com.example.recipe.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.recipe.entity.User;
//UserMapper 是用户表的数据访问层，继承 MyBatis-Plus 的 BaseMapper<User> 后，
// 就会自动获得 insert、selectById、selectList、updateById、deleteById 等方法，
// 不需要自己写基础 SQL；
// 启动类上的 @MapperScan 会扫描到这个接口，Spring 会为它生成实现对象。
public interface UserMapper extends BaseMapper<User> {
}
