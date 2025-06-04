package com.example.zhihuclone.service;

import com.example.zhihuclone.common.PageRequest;
import com.example.zhihuclone.common.PageResult;
import com.example.zhihuclone.dto.answer.AnswerCreateDTO;
import com.example.zhihuclone.entity.Answer;
import com.example.zhihuclone.vo.answer.AnswerVO;
import com.example.zhihuclone.vo.answer.AnswersWithQuestionVO;

public interface AnswerService {

    /**
     * 创建回答
     */
    Answer createAnswer(AnswerCreateDTO answerCreateDTO);

    /**
     * 分页查询问题的回答列表
     */
    PageResult<AnswerVO> getQuestionAnswers(Long questionId, PageRequest pageRequest);

    /**
     * 分页查询问题的回答列表，同时返回问题信息
     */
    AnswersWithQuestionVO getQuestionAnswersWithQuestion(Long questionId, Boolean includeQuestion,
            PageRequest pageRequest);

    /**
     * 分页查询用户的回答列表
     */
    PageResult<AnswerVO> getUserAnswers(Long userId, PageRequest pageRequest);

    /**
     * 查询回答详情
     */
    AnswerVO getAnswerDetail(Long answerId);

    /**
     * 更新回答的评论数
     */
    void updateCommentCount(Long answerId, boolean isAdd);
}
