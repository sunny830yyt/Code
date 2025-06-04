package com.example.zhihuclone.controller;

import com.example.zhihuclone.common.Result;
import com.example.zhihuclone.dto.auth.LoginDTO;
import com.example.zhihuclone.dto.auth.RegisterDTO;
import com.example.zhihuclone.entity.User;
import com.example.zhihuclone.service.UserService;
import com.example.zhihuclone.util.UserContext;
import com.example.zhihuclone.vo.auth.TokenVO;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 认证控制器
 * 处理用户注册和登录请求
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    /**
     * 用户注册
     * @param registerDTO 注册信息，包含用户名、密码、确认密码、邮箱等
     * @return 注册成功的用户信息
     */
    @PostMapping("/register")
    public Result<User> register(@Validated @RequestBody RegisterDTO registerDTO) {
        User user = userService.register(registerDTO);
        // 出于安全考虑，返回用户信息时会忽略敏感字段（如密码），这个是通过User实体类上的@JsonIgnore注解实现的
        return Result.success(user);
    }

    /**
     * 用户登录
     * @param loginDTO 登录信息，包含用户名和密码
     * @return token信息
     */
    @PostMapping("/login")
    public Result<TokenVO> login(@Validated @RequestBody LoginDTO loginDTO) {
        TokenVO tokenVO = userService.login(loginDTO);
        return Result.success(tokenVO);
    }
    
    /**
     * 获取当前用户信息
     * @return 当前用户信息
     */
    @GetMapping("/user-info")
    public Result<User> getUserInfo() {
        Long userId = UserContext.getUserId();
        User user = userService.getUserById(userId);
        return Result.success(user);
    }
}
