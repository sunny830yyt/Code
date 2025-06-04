package com.example.zhihuclone.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.zhihuclone.common.PageRequest;
import com.example.zhihuclone.common.PageResult;
import com.example.zhihuclone.dto.answer.AnswerCreateDTO;
import com.example.zhihuclone.entity.Answer;
import com.example.zhihuclone.entity.User;
import com.example.zhihuclone.exception.BusinessException;
import com.example.zhihuclone.mapper.AnswerMapper;
import com.example.zhihuclone.mapper.QuestionMapper;
import com.example.zhihuclone.mapper.UserMapper;
import com.example.zhihuclone.service.AnswerService;
import com.example.zhihuclone.service.QuestionService;
import com.example.zhihuclone.util.UserContext;
import com.example.zhihuclone.vo.answer.AnswerVO;
import com.example.zhihuclone.vo.answer.AnswersWithQuestionVO;
import com.example.zhihuclone.vo.question.QuestionVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Objects;

@Service
@RequiredArgsConstructor
public class AnswerServiceImpl implements AnswerService {

    private final AnswerMapper answerMapper;
    private final UserMapper userMapper;
    private final QuestionService questionService;
    private final QuestionMapper questionMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Answer createAnswer(AnswerCreateDTO answerCreateDTO) {
        // 参数校验
        if (answerCreateDTO == null) {
            throw new BusinessException("请求参数不能为空");
        }
        if (answerCreateDTO.getQuestionId() == null || answerCreateDTO.getQuestionId() <= 0) {
            throw new BusinessException("问题ID不能为空或小于等于0");
        }
        if (!StringUtils.hasText(answerCreateDTO.getContent())) {
            throw new BusinessException("回答内容不能为空");
        }

        // 获取当前用户信息
        Long userId = UserContext.getUserId();
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        // 创建回答
        Answer answer = new Answer();
        answer.setQuestionId(answerCreateDTO.getQuestionId());
        answer.setUserId(userId);
        answer.setNickname(user.getNickname());
        answer.setPhoto(user.getPhoto());
        answer.setContent(answerCreateDTO.getContent());
        answer.setIsMarkdown(answerCreateDTO.getIsMarkdown());
        answer.setMarkdownContent(answerCreateDTO.getMarkdownContent());

        try {
            // 保存回答
            answerMapper.insert(answer);
            // 更新问题的回答数
            questionService.updateAnswerCount(answerCreateDTO.getQuestionId());
            return answer;
        } catch (Exception e) {
            throw new BusinessException("创建回答失败", e);
        }
    }

    @Override
    public PageResult<AnswerVO> getQuestionAnswers(Long questionId, PageRequest pageRequest) {
        // 参数校验
        if (questionId == null || questionId <= 0) {
            throw new BusinessException("问题ID不能为空或小于等于0");
        }
        validatePageRequest(pageRequest);

        try {
            // 设置默认排序
            String orderBy = pageRequest.getOrderBy();
            if (!StringUtils.hasText(orderBy)) {
                orderBy = "create_time";
            }
            Boolean isAsc = pageRequest.getIsAsc();
            if (isAsc == null) {
                isAsc = false; // 默认按创建时间降序
            }

            // 创建分页对象
            IPage<AnswerVO> page = new Page<>(pageRequest.getPageNum(), pageRequest.getPageSize());
            // 查询问题的回答列表
            page = answerMapper.selectPageByQuestionId(page, questionId, orderBy, isAsc);
            return PageResult.build(page.getRecords(), page.getTotal(),
                    pageRequest.getPageNum(), pageRequest.getPageSize());
        } catch (Exception e) {
            throw new BusinessException("查询问题回答列表失败", e);
        }
    }

    @Override
    public AnswersWithQuestionVO getQuestionAnswersWithQuestion(Long questionId, Boolean includeQuestion,
            PageRequest pageRequest) {
        // 获取回答列表
        PageResult<AnswerVO> answers = getQuestionAnswers(questionId, pageRequest);

        // 如果需要包含问题信息
        QuestionVO question = null;
        if (includeQuestion != null && includeQuestion) {
            try {
                // 查询问题信息
                question = questionMapper.selectQuestionById(questionId);
                if (question == null) {
                    throw new BusinessException("问题不存在");
                }
            } catch (Exception e) {
                throw new BusinessException("获取问题信息失败", e);
            }
        }

        // 构建返回结果
        return AnswersWithQuestionVO.build(question, answers);
    }

    @Override
    public PageResult<AnswerVO> getUserAnswers(Long userId, PageRequest pageRequest) {
        // 参数校验
        if (userId == null || userId <= 0) {
            throw new BusinessException("用户ID不能为空或小于等于0");
        }
        validatePageRequest(pageRequest);

        try {
            // 创建分页对象
            IPage<AnswerVO> page = new Page<>(pageRequest.getPageNum(), pageRequest.getPageSize());
            // 查询用户的回答列表
            page = answerMapper.selectPageByUserId(page, userId);
            return PageResult.build(page.getRecords(), page.getTotal(),
                    pageRequest.getPageNum(), pageRequest.getPageSize());
        } catch (Exception e) {
            throw new BusinessException("查询用户回答列表失败", e);
        }
    }

    @Override
    public AnswerVO getAnswerDetail(Long answerId) {
        // 参数校验
        if (answerId == null || answerId <= 0) {
            throw new BusinessException("回答ID不能为空或小于等于0");
        }

        try {
            AnswerVO answer = answerMapper.selectAnswerById(answerId);
            if (answer == null) {
                throw new BusinessException("回答不存在");
            }
            return answer;
        } catch (Exception e) {
            throw new BusinessException("获取回答详情失败", e);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateCommentCount(Long answerId, boolean isAdd) {
        // 参数校验
        if (answerId == null || answerId <= 0) {
            throw new BusinessException("回答ID不能为空或小于等于0");
        }

        try {
            int increment = isAdd ? 1 : -1;
            answerMapper.updateCommentCount(answerId, increment);
        } catch (Exception e) {
            throw new BusinessException("更新评论数失败", e);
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
