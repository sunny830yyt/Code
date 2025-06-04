package com.example.zhihuclone.controller;

import com.example.zhihuclone.common.PageRequest;
import com.example.zhihuclone.common.PageResult;
import com.example.zhihuclone.common.Result;
import com.example.zhihuclone.dto.question.QuestionCreateDTO;
import com.example.zhihuclone.entity.Question;
import com.example.zhihuclone.service.QuestionService;
import com.example.zhihuclone.util.UserContext;
import com.example.zhihuclone.vo.question.QuestionDetailVO;
import com.example.zhihuclone.vo.question.QuestionVO;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/questions")
@RequiredArgsConstructor
public class QuestionController {

    private final QuestionService questionService;

    /**
     * 创建问题
     */
    @PostMapping
    public Result<Question> createQuestion(@Validated @RequestBody QuestionCreateDTO questionCreateDTO) {
        Question question = questionService.createQuestion(questionCreateDTO);
        return Result.success(question);
    }

    /**
     * 获取最新问题列表
     */
    @GetMapping("/latest")
    public Result<PageResult<QuestionVO>> getLatestQuestions(PageRequest pageRequest) {
        PageResult<QuestionVO> result = questionService.getLatestQuestions(pageRequest);
        return Result.success(result);
    }

    /**
     * 获取当前用户的问题列表
     */
    @GetMapping("/my")
    public Result<PageResult<QuestionVO>> getMyQuestions(PageRequest pageRequest) {
        Long userId = UserContext.getUserId();
        PageResult<QuestionVO> result = questionService.getUserQuestions(userId, pageRequest);
        return Result.success(result);
    }

    /**
     * 获取指定用户的问题列表
     */
    @GetMapping("/user/{userId}")
    public Result<PageResult<QuestionVO>> getUserQuestions(@PathVariable Long userId, PageRequest pageRequest) {
        PageResult<QuestionVO> result = questionService.getUserQuestions(userId, pageRequest);
        return Result.success(result);
    }

    /**
     * 搜索问题
     */
    @GetMapping("/search")
    public Result<PageResult<QuestionVO>> searchQuestions(@RequestParam String keyword, PageRequest pageRequest) {
        PageResult<QuestionVO> result = questionService.searchQuestions(keyword, pageRequest);
        return Result.success(result);
    }
}
