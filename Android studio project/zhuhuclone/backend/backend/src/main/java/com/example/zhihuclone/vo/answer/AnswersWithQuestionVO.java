package com.example.zhihuclone.vo.answer;

import com.example.zhihuclone.common.PageResult;
import com.example.zhihuclone.vo.question.QuestionVO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 返回问题的回答列表及问题信息
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AnswersWithQuestionVO {

    /**
     * 问题信息
     */
    private QuestionVO question;

    /**
     * 回答列表
     */
    private PageResult<AnswerVO> list;

    /**
     * 构建响应结果
     */
    public static AnswersWithQuestionVO build(QuestionVO question, PageResult<AnswerVO> list) {
        return AnswersWithQuestionVO.builder()
                .question(question)
                .list(list)
                .build();
    }
}