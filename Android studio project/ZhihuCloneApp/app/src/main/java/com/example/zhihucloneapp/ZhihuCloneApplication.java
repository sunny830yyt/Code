package com.example.zhihucloneapp;

import android.app.Application;
import android.content.Context;
import android.widget.Toast;

import com.example.zhihucloneapp.utils.TokenManager;

public class ZhihuCloneApplication extends Application {
    private static Context appContext;
    private static ZhihuCloneApplication instance;

    @Override
    public void onCreate() {
        super.onCreate();
        appContext = getApplicationContext();
        instance = this;

        // 初始化Token管理器
        TokenManager.init(this);
    }

    public static ZhihuCloneApplication getInstance() {
        return instance;
    }

    public static Context getAppContext() {
        return appContext;
    }

    public static void showToast(String message) {
        Toast.makeText(appContext, message, Toast.LENGTH_SHORT).show();
    }

    public static void showLongToast(String message) {
        Toast.makeText(appContext, message, Toast.LENGTH_LONG).show();
    }

    public void clearUserInfo() {
        // 清除用户登录信息
        TokenManager.clearToken();
    }
}