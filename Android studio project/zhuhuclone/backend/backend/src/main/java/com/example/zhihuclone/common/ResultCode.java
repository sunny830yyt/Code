package com.example.zhihuclone.common;

import lombok.Getter;

@Getter
public enum ResultCode {
    SUCCESS(200, "操作成功"),
    UNAUTHORIZED(401, "未登录或token已过期"),
    FORBIDDEN(403, "没有相关权限"),
    VALIDATE_FAILED(404, "参数检验失败"),
    FAILED(500, "操作失败"),
    
    // 用户相关错误
    USER_NOT_FOUND(1001, "用户不存在"),
    USERNAME_EXISTS(1002, "用户名已存在"),
    PASSWORD_ERROR(1003, "密码错误"),
    EMAIL_EXISTS(1004, "邮箱已被注册"),
    PHONE_EXISTS(1005, "手机号已被注册"),

    // 问题相关错误
    QUESTION_NOT_FOUND(2001, "问题不存在"),
    QUESTION_TITLE_EMPTY(2002, "问题标题不能为空"),
    QUESTION_CONTENT_EMPTY(2003, "问题描述不能为空"),

    // 回答相关错误
    ANSWER_NOT_FOUND(3001, "回答不存在"),
    ANSWER_CONTENT_EMPTY(3002, "回答内容不能为空"),

    // 系统错误
    SYSTEM_ERROR(9001, "系统错误"),
    PARAMETER_ERROR(9002, "参数错误"),
    FILE_UPLOAD_ERROR(9003, "文件上传失败");

    private final Integer code;
    private final String message;

    ResultCode(Integer code, String message) {
        this.code = code;
        this.message = message;
    }
}
