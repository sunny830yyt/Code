package com.example.zhihuclone.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.zhihuclone.entity.Answer;
import com.example.zhihuclone.vo.answer.AnswerVO;
import org.apache.ibatis.annotations.Param;

public interface AnswerMapper extends BaseMapper<Answer> {

    /**
     * 分页查询问题的回答列表
     * 
     * @param page       分页对象
     * @param questionId 问题ID
     * @param orderBy    排序字段
     * @param isAsc      是否升序
     * @return 分页结果
     */
    IPage<AnswerVO> selectPageByQuestionId(IPage<AnswerVO> page,
            @Param("questionId") Long questionId,
            @Param("orderBy") String orderBy,
            @Param("isAsc") Boolean isAsc);

    /**
     * 分页查询用户的回答列表
     * 
     * @param page   分页对象
     * @param userId 用户ID
     * @return 分页结果
     */
    IPage<AnswerVO> selectPageByUserId(IPage<AnswerVO> page, @Param("userId") Long userId);

    /**
     * 查询回答详情
     * 
     * @param id 回答ID
     * @return 回答VO对象
     */
    AnswerVO selectAnswerById(@Param("id") Long id);

    /**
     * 更新回答的点赞数
     */
    void updateLikeCount(@Param("id") Long id, @Param("increment") Integer increment);

    /**
     * 更新回答的收藏数
     */
    void updateCollectCount(@Param("id") Long id, @Param("increment") Integer increment);

    /**
     * 更新回答的评论数
     */
    void updateCommentCount(@Param("id") Long id, @Param("increment") Integer increment);
}
