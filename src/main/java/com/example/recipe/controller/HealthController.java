package com.example.recipe.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController//后端类接口
public class HealthController {

    @GetMapping("/api/health")
    public String health() {
        return "服务启动成功";
    }
}