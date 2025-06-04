package com.example.zhihuclone.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.zhihuclone.entity.Question;
import com.example.zhihuclone.vo.question.QuestionDetailVO;
import com.example.zhihuclone.vo.question.QuestionVO;
import org.apache.ibatis.annotations.Param;

public interface QuestionMapper extends BaseMapper<Question> {

    /**
     * 分页查询用户的问题列表
     */
    IPage<QuestionVO> selectPageByUserId(IPage<QuestionVO> page, @Param("userId") Long userId);

    /**
     * 分页查询最新问题列表
     */
    IPage<QuestionVO> selectLatestQuestions(IPage<QuestionVO> page);

    /**
     * 根据关键字分页搜索问题
     */
    IPage<QuestionVO> selectPageByKeyword(IPage<QuestionVO> page, @Param("keyword") String keyword);

    /**
     * 查询问题详情
     */
    QuestionDetailVO selectDetailById(@Param("id") Long id);

    /**
     * 根据ID查询问题基本信息
     */
    QuestionVO selectQuestionById(@Param("id") Long id);
}
