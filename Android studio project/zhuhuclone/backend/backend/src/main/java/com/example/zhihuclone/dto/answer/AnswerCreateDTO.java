package com.example.zhihuclone.dto.answer;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

@Data
public class AnswerCreateDTO {
    @NotNull(message = "问题ID不能为空")
    private Long questionId;

    @NotBlank(message = "回答内容不能为空")
    @Size(min = 10, message = "回答内容不能少于10个字符")
    private String content;

    private Boolean isMarkdown = false;

    private String markdownContent;
}
