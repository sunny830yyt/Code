package com.example.zhihuclone.controller;

import com.example.zhihuclone.common.Result;
import com.example.zhihuclone.dto.user.ChangePasswordDTO;
import com.example.zhihuclone.dto.user.UpdateProfileDTO;
import com.example.zhihuclone.entity.User;
import com.example.zhihuclone.service.UserService;
import com.example.zhihuclone.util.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * 用户控制器
 * 处理用户相关请求
 */
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /**
     * 获取当前用户信息
     * 
     * @return 当前用户信息
     */
    @GetMapping("/info")
    public Result<User> getUserInfo() {
        Long userId = UserContext.getUserId();
        User user = userService.getUserById(userId);
        return Result.success(user);
    }
    @GetMapping("/{userId}")
    public Result<User> getUserInfo(@PathVariable Long userId) {
        User user = userService.getUserById(userId);
        return Result.success(user);
    }

    /**
     * 更新用户资料
     * 
     * @param profileDTO 用户资料信息
     * @return 更新后的用户信息
     */
    @PutMapping("/profile")
    public Result<User> updateProfile(@Validated @RequestBody UpdateProfileDTO profileDTO) {
        Long userId = UserContext.getUserId();
        User updatedUser = userService.updateProfile(userId, profileDTO);
        return Result.success(updatedUser);
    }

    /**
     * 修改密码
     * 
     * @param passwordDTO 密码信息
     * @return 操作结果
     */
    @PutMapping("/password")
    public Result<Void> changePassword(@Validated @RequestBody ChangePasswordDTO passwordDTO) {
        Long userId = UserContext.getUserId();
        userService.changePassword(userId, passwordDTO);
        return Result.success();
    }

    /**
     * 上传头像
     * 
     * @param file 头像文件
     * @return 头像URL
     */
    @PostMapping("/avatar")
    public Result<String> uploadAvatar(@RequestParam("file") MultipartFile file) {
        Long userId = UserContext.getUserId();
        String avatarUrl = userService.uploadAvatar(userId, file);
        return Result.success(avatarUrl);
    }
}