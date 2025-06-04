package com.example.zhihuclone.vo.answer;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AnswerVO {
    // 回答基本信息
    private Long id;
    private Long questionId;
    private String questionTitle;  // 关联的问题标题
    private String content;

    // 回答者信息
    private Long userId;
    private String nickname;
    private String photo;

    // 统计信息
    private Integer collectCount;
    private Integer likeCount;
    private Integer commentCount;

    // 标记信息
    private Boolean isMarkdown;
    private String markdownContent;

    // 时间信息
    private LocalDateTime createTime;
}
