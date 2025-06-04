package com.example.zhihuclone.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("user")
public class User {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String username;

    @JsonIgnore
    private String password;

    private String phone;

    private String email;

    private String nickname;

    private String photo;

    private Integer gender;

    private LocalDate birthdate;

    private Integer role;

    private Integer status;

    private LocalDateTime vipExpireTime;

    private String country;

    private String province;

    private String city;

    private String profile;

    private String educationLevel;

    private String schoolName;

    private String major;

    private String industry;

    private String position;

    private String company;

    private Integer followersCount;

    private Integer followingCount;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    private Boolean isDeleted;
}
