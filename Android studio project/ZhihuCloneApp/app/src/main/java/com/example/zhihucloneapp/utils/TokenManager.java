package com.example.zhihucloneapp.utils;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Token管理工具类，用于存储和获取用户登录令牌
 */
public class TokenManager {
    private static final String PREF_NAME = "auth_prefs";
    private static final String KEY_TOKEN = "user_token";
    private static final String KEY_USER_ID = "user_id";

    private static SharedPreferences sharedPreferences;

    public static void init(Context context) {
        sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    /**
     * 保存用户token和用户ID
     */
    public static void saveToken(String token, long userId) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString(KEY_TOKEN, token);
        editor.putLong(KEY_USER_ID, userId);
        editor.apply();
    }

    /**
     * 获取用户token
     */
    public static String getToken() {
        return sharedPreferences.getString(KEY_TOKEN, null);
    }

    /**
     * 获取用户ID
     */
    public static long getUserId() {
        return sharedPreferences.getLong(KEY_USER_ID, -1);
    }

    /**
     * 清除用户登录信息
     */
    public static void clearToken() {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.remove(KEY_TOKEN);
        editor.remove(KEY_USER_ID);
        editor.apply();
    }

    /**
     * 判断用户是否已登录
     */
    public static boolean isLoggedIn() {
        return getToken() != null;
    }
}