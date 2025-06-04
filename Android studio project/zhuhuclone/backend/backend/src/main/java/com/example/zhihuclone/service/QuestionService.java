package com.example.zhihuclone.service;

import com.example.zhihuclone.common.PageRequest;
import com.example.zhihuclone.common.PageResult;
import com.example.zhihuclone.dto.question.QuestionCreateDTO;
import com.example.zhihuclone.entity.Question;
import com.example.zhihuclone.vo.question.QuestionDetailVO;
import com.example.zhihuclone.vo.question.QuestionVO;

public interface QuestionService {

    /**
     * 创建问题
     */
    Question createQuestion(QuestionCreateDTO questionCreateDTO);

    /**
     * 分页查询用户的问题列表
     */
    PageResult<QuestionVO> getUserQuestions(Long userId, PageRequest pageRequest);

    /**
     * 分页查询最新问题列表
     */
    PageResult<QuestionVO> getLatestQuestions(PageRequest pageRequest);

    /**
     * 根据关键字搜索问题
     */
    PageResult<QuestionVO> searchQuestions(String keyword, PageRequest pageRequest);

    /**
     * 增加问题浏览量
     */
    void incrementViewCount(Long questionId);

    /**
     * 更新问题的回答数
     */
    void updateAnswerCount(Long questionId);
}
