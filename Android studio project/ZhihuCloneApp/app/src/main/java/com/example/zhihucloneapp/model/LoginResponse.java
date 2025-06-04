package com.example.zhihucloneapp.model;

import com.google.gson.annotations.SerializedName;

/**
 * 登录响应模型类
 */
public class LoginResponse {
    @SerializedName("token")
    private String token;

    @SerializedName("userId")
    private long userId;

    // 获取器和设置器
    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }
}