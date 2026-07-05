package com.atguigu.exam.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * Question choice entity - option information for multiple choice questions
 */
@Data
@TableName("question_choices")
@Schema(description = "Question choice information")
public class QuestionChoice extends BaseEntity{


    @Schema(description = "The associated question ID",
            example = "1")
    private Long questionId;  // Question ID

    @Schema(description = "The option content",
            example = "Java is an object-oriented programming language")
    private String content;  // Option content

    @Schema(description = "Whether this is the correct answer",
            example = "true")
    private Boolean isCorrect;  // Whether it is the correct answer

    @Schema(description = "The option's sort order number",
            example = "1")
    private Integer sort;  // Sort order
}
