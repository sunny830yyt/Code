package com.example.zhihucloneapp.api;

import com.example.zhihucloneapp.network.RetrofitClient;

/**
 * API客户端，用于获取API服务实例
 */
public class ApiClient {
    private static ApiService apiService;

    /**
     * 获取API服务实例
     */
    public static ApiService getApiService() {
        if (apiService == null) {
            apiService = RetrofitClient.getClient().create(ApiService.class);
        }
        return apiService;
    }
}