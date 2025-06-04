package com.example.zhihuclone.vo.question;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class QuestionVO {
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
