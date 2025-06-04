package com.example.zhihuclone.controller;

import com.example.zhihuclone.common.PageRequest;
import com.example.zhihuclone.common.PageResult;
import com.example.zhihuclone.common.Result;
import com.example.zhihuclone.dto.answer.AnswerCreateDTO;
import com.example.zhihuclone.entity.Answer;
import com.example.zhihuclone.service.AnswerService;
import com.example.zhihuclone.util.UserContext;
import com.example.zhihuclone.vo.answer.AnswerVO;
import com.example.zhihuclone.vo.answer.AnswersWithQuestionVO;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/answers")
@RequiredArgsConstructor
public class AnswerController {

    private final AnswerService answerService;

    /**
     * 创建回答
     */
    @PostMapping
    public Result<Answer> createAnswer(@Validated @RequestBody AnswerCreateDTO answerCreateDTO) {
        Answer answer = answerService.createAnswer(answerCreateDTO);
        return Result.success(answer);
    }

    /**
     * 获取问题的回答列表
     */
    @GetMapping("/question/{questionId}")
    public Result<AnswersWithQuestionVO> getQuestionAnswers(
            @PathVariable Long questionId,
            @RequestParam(required = false, defaultValue = "true") Boolean includeQuestion,
            PageRequest pageRequest) {
        AnswersWithQuestionVO result = answerService.getQuestionAnswersWithQuestion(questionId, includeQuestion,
                pageRequest);
        return Result.success(result);
    }

    /**
     * 获取当前用户的回答列表
     */
    @GetMapping("/my")
    public Result<PageResult<AnswerVO>> getMyAnswers(PageRequest pageRequest) {
        Long userId = UserContext.getUserId();
        PageResult<AnswerVO> result = answerService.getUserAnswers(userId, pageRequest);
        return Result.success(result);
    }

    /**
     * 获取指定用户的回答列表
     */
    @GetMapping("/user/{userId}")
    public Result<PageResult<AnswerVO>> getUserAnswers(
            @PathVariable Long userId,
            PageRequest pageRequest) {
        PageResult<AnswerVO> result = answerService.getUserAnswers(userId, pageRequest);
        return Result.success(result);
    }

    /**
     * 获取回答详情
     */
    @GetMapping("/{answerId}")
    public Result<AnswerVO> getAnswerDetail(@PathVariable Long answerId) {
        AnswerVO answer = answerService.getAnswerDetail(answerId);
        return Result.success(answer);
    }
}
