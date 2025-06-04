package com.example.zhihuclone.vo.question;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

@Data
public class QuestionCreateVO {

    @NotBlank(message = "问题标题不能为空")
    @Size(min = 5, max = 100, message = "标题长度必须在5-100之间")
    private String title;

    @NotBlank(message = "问题描述不能为空")
    @Size(min = 10, max = 5000, message = "描述长度必须在10-5000之间")
    private String description;
}