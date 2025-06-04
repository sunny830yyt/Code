package com.example.zhihuclone.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("answer")
public class Answer {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long questionId;

    private Long userId;

    private String nickname;

    private String photo;

    private String content;

    private LocalDateTime createTime;

    private Boolean isMarkdown;

    private String markdownContent;

    private Integer collectCount;

    private Integer likeCount;

    private Integer commentCount;
}
