package com.example.zhihuclone.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.zhihuclone.common.PageRequest;
import com.example.zhihuclone.common.PageResult;
import com.example.zhihuclone.dto.question.QuestionCreateDTO;
import com.example.zhihuclone.entity.Question;
import com.example.zhihuclone.entity.User;
import com.example.zhihuclone.exception.BusinessException;
import com.example.zhihuclone.mapper.QuestionMapper;
import com.example.zhihuclone.mapper.UserMapper;
import com.example.zhihuclone.service.QuestionService;
import com.example.zhihuclone.util.UserContext;
import com.example.zhihuclone.vo.question.QuestionDetailVO;
import com.example.zhihuclone.vo.question.QuestionVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class QuestionServiceImpl implements QuestionService {

    private final QuestionMapper questionMapper;
    private final UserMapper userMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Question createQuestion(QuestionCreateDTO questionCreateDTO) {
        // 参数校验
        if (questionCreateDTO == null) {
            throw new BusinessException("请求参数不能为空");
        }
        if (!StringUtils.hasText(questionCreateDTO.getTitle())) {
            throw new BusinessException("问题标题不能为空");
        }
        if (!StringUtils.hasText(questionCreateDTO.getDescription())) {
            throw new BusinessException("问题描述不能为空");
        }

        // 获取当前用户信息
        Long userId = UserContext.getUserId();
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        // 创建问题
        Question question = new Question();
        question.setTitle(questionCreateDTO.getTitle());
        question.setDescription(questionCreateDTO.getDescription());
        question.setUserId(userId);
        question.setNickname(user.getNickname());
        question.setPhoto(user.getPhoto());

        try {
            // 保存问题
            questionMapper.insert(question);
            return question;
        } catch (Exception e) {
            throw new BusinessException("创建问题失败", e);
        }
    }

    @Override
    public PageResult<QuestionVO> getUserQuestions(Long userId, PageRequest pageRequest) {
        // 参数校验
        if (userId == null || userId <= 0) {
            throw new BusinessException("用户ID不能为空或小于等于0");
        }
        validatePageRequest(pageRequest);

        try {
            // 创建分页对象
            IPage<QuestionVO> page = new Page<>(pageRequest.getPageNum(), pageRequest.getPageSize());
            // 查询用户的问题列表
            page = questionMapper.selectPageByUserId(page, userId);
            return PageResult.build(page.getRecords(), page.getTotal(),
                pageRequest.getPageNum(), pageRequest.getPageSize());
        } catch (Exception e) {
            throw new BusinessException("查询用户问题列表失败", e);
        }
    }

    @Override
    public PageResult<QuestionVO> getLatestQuestions(PageRequest pageRequest) {
        validatePageRequest(pageRequest);

        try {
            // 创建分页对象
            IPage<QuestionVO> page = new Page<>(pageRequest.getPageNum(), pageRequest.getPageSize());
            // 查询最新问题列表
            page = questionMapper.selectLatestQuestions(page);
            return PageResult.build(page.getRecords(), page.getTotal(),
                pageRequest.getPageNum(), pageRequest.getPageSize());
        } catch (Exception e) {
            throw new BusinessException("查询最新问题列表失败", e);
        }
    }

    @Override
    public PageResult<QuestionVO> searchQuestions(String keyword, PageRequest pageRequest) {
        // 参数校验
        if (!StringUtils.hasText(keyword)) {
            throw new BusinessException("搜索关键词不能为空");
        }
        validatePageRequest(pageRequest);

        try {
            // 创建分页对象
            IPage<QuestionVO> page = new Page<>(pageRequest.getPageNum(), pageRequest.getPageSize());
            // 搜索问题
            page = questionMapper.selectPageByKeyword(page, keyword);
            return PageResult.build(page.getRecords(), page.getTotal(),
                pageRequest.getPageNum(), pageRequest.getPageSize());
        } catch (Exception e) {
            throw new BusinessException("搜索问题失败", e);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void incrementViewCount(Long questionId) {
        // 参数校验
        if (questionId == null || questionId <= 0) {
            throw new BusinessException("问题ID不能为空或小于等于0");
        }

        try {
            Question question = questionMapper.selectById(questionId);
            if (question != null) {
                question.setViewCount(question.getViewCount() + 1);
                questionMapper.updateById(question);
            }
        } catch (Exception e) {
            throw new BusinessException("更新问题浏览量失败", e);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateAnswerCount(Long questionId) {
        // 参数校验
        if (questionId == null || questionId <= 0) {
            throw new BusinessException("问题ID不能为空或小于等于0");
        }

        try {
            Question question = questionMapper.selectById(questionId);
            if (question != null) {
                question.setAnswerCount(question.getAnswerCount() + 1);
                questionMapper.updateById(question);
            }
        } catch (Exception e) {
            throw new BusinessException("更新问题回答数失败", e);
        }
    }

    /**
     * 验证分页参数
     */
    private void validatePageRequest(PageRequest pageRequest) {
        if (pageRequest == null) {
            throw new BusinessException("分页参数不能为空");
        }
        if (pageRequest.getPageNum() == null || pageRequest.getPageNum() <= 0) {
            throw new BusinessException("页码必须大于0");
        }
        if (pageRequest.getPageSize() == null || pageRequest.getPageSize() <= 0 || pageRequest.getPageSize() > 100) {
            throw new BusinessException("每页条数必须大于0且小于等于100");
        }
    }
}
