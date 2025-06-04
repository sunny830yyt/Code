# 知乎克隆 Android 客户端

这是知乎克隆项目的 Android 客户端，用于与后端服务进行交互。

## 项目概述

本项目是知乎克隆的 Android 客户端，实现了用户注册、登录、提问、回答等核心功能。

## 技术栈

- Java
- Android SDK
- Retrofit2 (网络请求)
- OkHttp3 (HTTP 客户端)
- Gson (JSON 解析)
- Glide (图片加载)
- Material Design 组件

## 主要功能

- 用户注册与登录
- 浏览问题列表
- 查看问题详情和回答
- 发布问题
- 回答问题
- 查看个人发布的问题和回答

## 项目结构

- `api/`: API 接口定义
- `model/`: 数据模型
- `network/`: 网络相关
- `ui/`: 用户界面
- `utils/`: 工具类

## 如何运行

1. 确保后端服务已启动
2. 修改`RetrofitClient.java`中的 BASE_URL 为后端服务地址
3. 使用 Android Studio 打开项目
4. 点击运行

## 项目配置

- minSdkVersion: 21
- targetSdkVersion: 32
- compileSdkVersion: 32

## 注意事项

- 默认后端服务地址为`http://10.0.2.2:8080/`，这是 Android 模拟器中访问本机服务的地址
- 如使用真机测试，请将 BASE_URL 修改为实际的 IP 地址
