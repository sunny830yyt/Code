package com.example.zhihuclone.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("question")
public class Question {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String title;

    private String description;

    private Long userId;

    private String nickname;

    private String photo;

    private LocalDateTime createTime;

    private Integer viewCount;

    private Integer answerCount;

    private Integer followCount;
}
