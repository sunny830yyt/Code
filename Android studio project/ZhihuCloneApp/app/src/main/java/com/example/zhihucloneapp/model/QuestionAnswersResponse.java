package com.example.zhihucloneapp.model;

import com.google.gson.annotations.SerializedName;

/**
 * 问题回答列表响应模型
 */
public class QuestionAnswersResponse {
    @SerializedName("question")
    private Question question;

    @SerializedName("list")
    private PageResult<Answer> list;

    public Question getQuestion() {
        return question;
    }

    public void setQuestion(Question question) {
        this.question = question;
    }

    public PageResult<Answer> getList() {
        return list;
    }

    public void setList(PageResult<Answer> list) {
        this.list = list;
    }
}