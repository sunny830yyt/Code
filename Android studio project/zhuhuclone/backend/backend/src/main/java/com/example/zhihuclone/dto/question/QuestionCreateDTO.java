package com.example.zhihuclone.dto.question;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

@Data
public class QuestionCreateDTO {
    @NotBlank(message = "问题标题不能为空")
    @Size(min = 5, max = 100, message = "问题标题长度必须在5-100之间")
    private String title;

    @NotBlank(message = "问题描述不能为空")
    @Size(min = 10, message = "问题描述不能少于10个字符")
    private String description;
}
