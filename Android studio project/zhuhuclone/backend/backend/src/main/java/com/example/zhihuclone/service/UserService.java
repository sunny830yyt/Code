package com.example.zhihuclone.service;

import com.example.zhihuclone.dto.auth.LoginDTO;
import com.example.zhihuclone.dto.auth.RegisterDTO;
import com.example.zhihuclone.dto.user.ChangePasswordDTO;
import com.example.zhihuclone.dto.user.UpdateProfileDTO;
import com.example.zhihuclone.entity.User;
import com.example.zhihuclone.vo.auth.TokenVO;
import org.springframework.web.multipart.MultipartFile;

public interface UserService {

    /**
     * 用户注册
     * 
     * @param registerDTO 注册信息
     * @return 注册成功的用户信息
     */
    User register(RegisterDTO registerDTO);

    /**
     * 用户登录
     * 
     * @param loginDTO 登录信息
     * @return token信息
     */
    TokenVO login(LoginDTO loginDTO);

    /**
     * 根据用户名查询用户
     * 
     * @param username 用户名
     * @return 用户信息
     */
    User getByUsername(String username);

    /**
     * 根据用户ID查询用户
     * 
     * @param id 用户ID
     * @return 用户信息
     */
    User getUserById(Long id);

    /**
     * 更新用户资料
     * 
     * @param userId     用户ID
     * @param profileDTO 用户资料
     * @return 更新后的用户信息
     */
    User updateProfile(Long userId, UpdateProfileDTO profileDTO);

    /**
     * 修改密码
     * 
     * @param userId      用户ID
     * @param passwordDTO 密码信息
     */
    void changePassword(Long userId, ChangePasswordDTO passwordDTO);

    /**
     * 上传头像
     * 
     * @param userId 用户ID
     * @param file   头像文件
     * @return 头像URL
     */
    String uploadAvatar(Long userId, MultipartFile file);
}
