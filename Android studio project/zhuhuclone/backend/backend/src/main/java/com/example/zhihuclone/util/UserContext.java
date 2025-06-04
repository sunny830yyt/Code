package com.example.zhihuclone.util;

import com.example.zhihuclone.exception.BusinessException;

/**
 * 用户上下文工具类，用于存储和获取当前登录用户的ID
 */
public class UserContext {
    private static final ThreadLocal<Long> userIdHolder = new ThreadLocal<>();

    /**
     * 设置用户ID到当前线程
     */
    public static void setUserId(Long userId) {
        userIdHolder.set(userId);
    }

    /**
     * 获取当前线程的用户ID
     */
    public static Long getUserId() {
        Long userId = userIdHolder.get();
        if (userId == null) {
            throw new BusinessException("用户未登录");
        }
        return userId;
    }

    /**
     * 清理当前线程的用户ID
     */
    public static void clear() {
        userIdHolder.remove();
    }
}
