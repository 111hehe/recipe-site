package com.example.recipe.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.recipe.common.PasswordUtil;
import com.example.recipe.common.Result;
import com.example.recipe.entity.User;
import com.example.recipe.mapper.UserMapper;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserMapper userMapper;

    public AuthController(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    @PostMapping("/register")//注册
    public Result register(@RequestBody User user) {
        if (user.getUsername() == null || user.getUsername().trim().isEmpty()
                || user.getPassword() == null || user.getPassword().trim().isEmpty()) {
            return Result.fail("用户名和密码不能为空");
        }

        String role = user.getRole() == null ? "" : user.getRole().toUpperCase();
        if (!"USER".equals(role) && !"CHEF".equals(role)) {
            return Result.fail("角色只能选择用户或厨师");
        }

        user.setUsername(user.getUsername().trim());
        user.setRole(role);

        Long count = userMapper.selectCount(
                new QueryWrapper<User>().eq("username", user.getUsername()));
        if (count != null && count > 0) {
            return Result.fail("用户名已存在");
        }

        user.setPassword(PasswordUtil.sha256(user.getPassword()));

        if (user.getNickname() == null || user.getNickname().trim().isEmpty()) {
            user.setNickname(user.getUsername());
        } else {
            user.setNickname(user.getNickname().trim());
        }

        user.setStatus(1);
        userMapper.insert(user);
        return Result.ok();
    }

    @PostMapping("/login")//登录
    public Result login(@RequestBody User user, HttpSession session) {
        if (user.getUsername() == null || user.getPassword() == null) {
            return Result.fail("用户名和密码不能为空");
        }

        User dbUser = userMapper.selectOne(
                new QueryWrapper<User>().eq("username", user.getUsername().trim()));

        if (dbUser == null) {
            return Result.fail("用户名或密码错误");
        }

        String inputHash = PasswordUtil.sha256(user.getPassword());
        if (!inputHash.equals(dbUser.getPassword())) {
            return Result.fail("用户名或密码错误");
        }

        if (dbUser.getStatus() == null || dbUser.getStatus() == 0) {
            return Result.fail("账号已被禁用");
        }

        dbUser.setPassword(null);
        session.setAttribute("loginUser", dbUser);
        return Result.ok(dbUser);
    }

    @GetMapping("/me")//返回当前登录用户
    public Result me(HttpSession session) {
        User user = (User) session.getAttribute("loginUser");
        return Result.ok(user);
    }

    @PostMapping("/logout")//清空 session，退出登录
    public Result logout(HttpSession session) {
        session.invalidate();
        return Result.ok();
    }
}