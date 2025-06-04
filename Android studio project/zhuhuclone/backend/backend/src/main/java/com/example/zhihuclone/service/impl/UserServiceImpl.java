package com.example.zhihuclone.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.zhihuclone.dto.auth.LoginDTO;
import com.example.zhihuclone.dto.auth.RegisterDTO;
import com.example.zhihuclone.dto.user.ChangePasswordDTO;
import com.example.zhihuclone.dto.user.UpdateProfileDTO;
import com.example.zhihuclone.entity.User;
import com.example.zhihuclone.exception.BusinessException;
import com.example.zhihuclone.mapper.UserMapper;
import com.example.zhihuclone.service.UserService;
import com.example.zhihuclone.util.COSUtil;
import com.example.zhihuclone.util.JwtUtil;
import com.example.zhihuclone.vo.auth.TokenVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.util.Objects;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final COSUtil cosUtil;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public User register(RegisterDTO registerDTO) {
        // 参数校验
        if (registerDTO == null) {
            throw new BusinessException("请求参数不能为空");
        }
        if (!StringUtils.hasText(registerDTO.getUsername())) {
            throw new BusinessException("用户名不能为空");
        }
        if (!StringUtils.hasText(registerDTO.getPassword())) {
            throw new BusinessException("密码不能为空");
        }
        if (!StringUtils.hasText(registerDTO.getNickname())) {
            throw new BusinessException("昵称不能为空");
        }

        // 验证密码是否一致
        if (!Objects.equals(registerDTO.getPassword(), registerDTO.getConfirmPassword())) {
            throw new BusinessException("两次输入的密码不一致");
        }

        try {
            // 验证用户名是否已存在
            User existingUser = userMapper.selectOne(
                    new LambdaQueryWrapper<User>()
                            .eq(User::getUsername, registerDTO.getUsername()));
            if (existingUser != null) {
                throw new BusinessException("用户名已存在");
            }

            // 验证邮箱是否已存在
            if (StringUtils.hasText(registerDTO.getEmail())) {
                existingUser = userMapper.selectOne(
                        new LambdaQueryWrapper<User>()
                                .eq(User::getEmail, registerDTO.getEmail()));
                if (existingUser != null) {
                    throw new BusinessException("邮箱已被注册");
                }
            }

            // 验证手机号是否已存在
            if (StringUtils.hasText(registerDTO.getPhone())) {
                existingUser = userMapper.selectOne(
                        new LambdaQueryWrapper<User>()
                                .eq(User::getPhone, registerDTO.getPhone()));
                if (existingUser != null) {
                    throw new BusinessException("手机号已被注册");
                }
            }

            User user = new User();
            user.setUsername(registerDTO.getUsername());
            user.setPassword(passwordEncoder.encode(registerDTO.getPassword()));
            user.setEmail(registerDTO.getEmail());
            user.setPhone(registerDTO.getPhone() != null ? registerDTO.getPhone() : "");
            user.setNickname(registerDTO.getNickname());
            user.setPhoto("https://zlisten-1323337406.cos.ap-beijing.myqcloud.com/default.jpg");
            user.setGender(0);
            user.setRole(0);
            user.setStatus(1);
            user.setCountry("中国");
            user.setProvince("");
            user.setCity("");
            user.setProfile("");
            user.setEducationLevel("other");
            user.setSchoolName("");
            user.setMajor("");
            user.setIndustry("");
            user.setPosition("");
            user.setCompany("");
            user.setFollowersCount(0);
            user.setFollowingCount(0);
            user.setIsDeleted(false);
            // 其它有默认值的字段也补全
            userMapper.insert(user);
            return user;
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            throw new BusinessException("注册用户失败", e);
        }
    }

    @Override
    public TokenVO login(LoginDTO loginDTO) {
        // 参数校验
        if (loginDTO == null) {
            throw new BusinessException("请求参数不能为空");
        }
        if (!StringUtils.hasText(loginDTO.getUsername())) {
            throw new BusinessException("用户名不能为空");
        }
        if (!StringUtils.hasText(loginDTO.getPassword())) {
            throw new BusinessException("密码不能为空");
        }

        try {
            // 查询用户
            User user = userMapper.selectOne(
                    new LambdaQueryWrapper<User>()
                            .eq(User::getUsername, loginDTO.getUsername()));
            if (user == null) {
                throw new BusinessException("用户名或密码错误");
            }

            // 验证密码
            if (!passwordEncoder.matches(loginDTO.getPassword(), user.getPassword())) {
                throw new BusinessException("用户名或密码错误");
            }

            // 生成token
            String token = jwtUtil.generateToken(user.getId(), user.getUsername());

            // 只返回token
            return new TokenVO(token);
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            throw new BusinessException("用户登录失败", e);
        }
    }

    @Override
    public User getByUsername(String username) {
        if (!StringUtils.hasText(username)) {
            throw new BusinessException("用户名不能为空");
        }

        try {
            return userMapper.selectOne(
                    new LambdaQueryWrapper<User>()
                            .eq(User::getUsername, username));
        } catch (Exception e) {
            throw new BusinessException("查询用户信息失败", e);
        }
    }

    @Override
    public User getUserById(Long id) {
        if (id == null) {
            throw new BusinessException("用户ID不能为空");
        }

        try {
            User user = userMapper.selectById(id);
            if (user == null) {
                throw new BusinessException("用户不存在");
            }
            return user;
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            throw new BusinessException("查询用户信息失败", e);
        }
    }

    @Override
    public User updateProfile(Long userId, UpdateProfileDTO profileDTO) {
        if (userId == null) {
            throw new BusinessException("用户ID不能为空");
        }
        if (profileDTO == null) {
            throw new BusinessException("更新数据不能为空");
        }

        try {
            // 获取当前用户
            User user = userMapper.selectById(userId);
            if (user == null) {
                throw new BusinessException("用户不存在");
            }

            // 验证邮箱是否已被其他用户使用
            if (StringUtils.hasText(profileDTO.getEmail()) && !profileDTO.getEmail().equals(user.getEmail())) {
                User existingUser = userMapper.selectOne(
                        new LambdaQueryWrapper<User>()
                                .eq(User::getEmail, profileDTO.getEmail())
                                .ne(User::getId, userId));
                if (existingUser != null) {
                    throw new BusinessException("邮箱已被其他用户注册");
                }
            }

            // 验证手机号是否已被其他用户使用
            if (StringUtils.hasText(profileDTO.getPhone()) && !profileDTO.getPhone().equals(user.getPhone())) {
                User existingUser = userMapper.selectOne(
                        new LambdaQueryWrapper<User>()
                                .eq(User::getPhone, profileDTO.getPhone())
                                .ne(User::getId, userId));
                if (existingUser != null) {
                    throw new BusinessException("手机号已被其他用户注册");
                }
            }

            // 更新用户基本信息
            if (StringUtils.hasText(profileDTO.getNickname())) {
                user.setNickname(profileDTO.getNickname());
            }
            if (StringUtils.hasText(profileDTO.getEmail())) {
                user.setEmail(profileDTO.getEmail());
            }
            if (StringUtils.hasText(profileDTO.getPhone())) {
                user.setPhone(profileDTO.getPhone());
            }
            if (StringUtils.hasText(profileDTO.getProfile())) {
                user.setProfile(profileDTO.getProfile());
            }

            // 更新用户头像（暂不处理文件上传，使用传入的URL）
            if (StringUtils.hasText(profileDTO.getAvatar())) {
                user.setPhoto(profileDTO.getAvatar());
            }

            // 更新用户其他信息
            if (profileDTO.getGender() != null) {
                user.setGender(profileDTO.getGender());
            }
            if (profileDTO.getBirthdate() != null) {
                user.setBirthdate(profileDTO.getBirthdate());
            }
            if (StringUtils.hasText(profileDTO.getCountry())) {
                user.setCountry(profileDTO.getCountry());
            }
            if (StringUtils.hasText(profileDTO.getProvince())) {
                user.setProvince(profileDTO.getProvince());
            }
            if (StringUtils.hasText(profileDTO.getCity())) {
                user.setCity(profileDTO.getCity());
            }
            if (StringUtils.hasText(profileDTO.getEducationLevel())) {
                user.setEducationLevel(profileDTO.getEducationLevel());
            }
            if (StringUtils.hasText(profileDTO.getSchoolName())) {
                user.setSchoolName(profileDTO.getSchoolName());
            }
            if (StringUtils.hasText(profileDTO.getMajor())) {
                user.setMajor(profileDTO.getMajor());
            }
            if (StringUtils.hasText(profileDTO.getIndustry())) {
                user.setIndustry(profileDTO.getIndustry());
            }
            if (StringUtils.hasText(profileDTO.getPosition())) {
                user.setPosition(profileDTO.getPosition());
            }
            if (StringUtils.hasText(profileDTO.getCompany())) {
                user.setCompany(profileDTO.getCompany());
            }

            // 保存更新
            userMapper.updateById(user);
            return user;
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            throw new BusinessException("更新用户资料失败", e);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changePassword(Long userId, ChangePasswordDTO passwordDTO) {
        if (userId == null) {
            throw new BusinessException("用户ID不能为空");
        }
        if (passwordDTO == null) {
            throw new BusinessException("密码信息不能为空");
        }

        try {
            // 获取当前用户
            User user = userMapper.selectById(userId);
            if (user == null) {
                throw new BusinessException("用户不存在");
            }

            // 验证当前密码
            if (!passwordEncoder.matches(passwordDTO.getCurrentPassword(), user.getPassword())) {
                throw new BusinessException("当前密码错误");
            }

            // 验证新密码与确认密码是否一致
            if (!Objects.equals(passwordDTO.getNewPassword(), passwordDTO.getConfirmPassword())) {
                throw new BusinessException("新密码与确认密码不一致");
            }

            // 更新密码
            user.setPassword(passwordEncoder.encode(passwordDTO.getNewPassword()));
            userMapper.updateById(user);
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            throw new BusinessException("修改密码失败", e);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String uploadAvatar(Long userId, MultipartFile file) {
        if (userId == null) {
            throw new BusinessException("用户ID不能为空");
        }
        if (file == null || file.isEmpty()) {
            throw new BusinessException("文件不能为空");
        }

        // 验证文件类型
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new BusinessException("只能上传图片文件");
        }

        try {
            // 获取当前用户
            User user = userMapper.selectById(userId);
            if (user == null) {
                throw new BusinessException("用户不存在");
            }

            // 上传新头像到COS
            String avatarUrl = cosUtil.uploadFile(file, "avatar/");

            // 如果用户已有头像，删除旧头像
            if (StringUtils.hasText(user.getPhoto())
                    && !user.getPhoto().equals("https://zlisten-1323337406.cos.ap-beijing.myqcloud.com/default.jpg")) {
                try {
                    cosUtil.deleteFile(user.getPhoto());
                } catch (Exception e) {
                    // 记录错误但不中断流程
                    log.error("删除旧头像失败", e);
                }
            }

            // 更新用户头像URL
            user.setPhoto(avatarUrl);
            userMapper.updateById(user);

            return avatarUrl;
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            throw new BusinessException("上传头像失败：" + e.getMessage());
        }
    }
}
