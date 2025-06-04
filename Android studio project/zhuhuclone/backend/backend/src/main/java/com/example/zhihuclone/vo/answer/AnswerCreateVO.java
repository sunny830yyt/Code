package com.example.zhihuclone.vo.answer;


import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

@Data
public class AnswerCreateVO {

    @NotNull(message = "问题ID不能为空")
    private Long questionId;

    @NotBlank(message = "回答内容不能为空")
    @Size(min = 10, max = 10000, message = "回答内容长度必须在10-10000之间")
    private String content;

    private Boolean isMarkdown = false;

    private String markdownContent;

    @NotNull(message = "频道ID不能为空")
    private Integer channelId;
}