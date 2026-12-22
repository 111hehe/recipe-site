package com.example.recipe.common;

import lombok.Data;
//登录注册功能
@Data
public class Result {

    private int code;
    private String msg;
    private Object data;

    public static Result ok(Object data) {
        Result result = new Result();
        result.setCode(200);
        result.setMsg("success");
        result.setData(data);
        return result;
    }

    public static Result ok() {
        return ok(null);
    }

    public static Result fail(String msg) {
        Result result = new Result();
        result.setCode(500);
        result.setMsg(msg);
        return result;
    }
}