package com.example.zhihucloneapp.model;

import com.google.gson.annotations.SerializedName;

/**
 * 通用响应模型类，用于解析后端API返回的数据
 */
public class Response<T> {
    @SerializedName("code")
    private int code;

    @SerializedName("message")
    private String message;

    @SerializedName("data")
    private T data;

    // 状态码常量
    public static final int SUCCESS = 200;
    public static final int ERROR = 500;

    // 获取器和设置器
    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

    public boolean isSuccess() {
        return code == SUCCESS;
    }
}