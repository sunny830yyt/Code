package com.example.zhihuclone.vo.question;

import com.example.zhihuclone.vo.answer.AnswerVO;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class QuestionDetailVO {
    // 问题基本信息
    private Long id;
    private String title;
    private String description;

    // 提问者信息
    private Long userId;
    private String nickname;
    private String photo;

    // 统计信息
    private Integer viewCount;
    private Integer answerCount;
    private Integer followCount;

    // 时间信息
    private LocalDateTime createTime;

    // 当前用户是否已关注该问题
    private Boolean isFollowed;

    // 回答列表（分页加载，这里可能只是第一页的回答）
    private List<AnswerVO> answers;
}
