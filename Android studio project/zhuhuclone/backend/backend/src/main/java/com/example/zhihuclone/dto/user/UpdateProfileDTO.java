package com.example.zhihuclone.dto.user;

import lombok.Data;

import javax.validation.constraints.Email;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import java.time.LocalDate;

/**
 * 更新用户资料DTO
 */
@Data
public class UpdateProfileDTO {

    @Size(min = 2, max = 20, message = "昵称长度必须在2-20之间")
    private String nickname;

    @Email(message = "邮箱格式不正确")
    private String email;

    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    @Size(max = 200, message = "个人简介不能超过200个字符")
    private String profile;

    private String avatar;

    private Integer gender;

    private LocalDate birthdate;

    private String country;

    private String province;

    private String city;

    private String educationLevel;

    private String schoolName;

    private String major;

    private String industry;

    private String position;

    private String company;
}