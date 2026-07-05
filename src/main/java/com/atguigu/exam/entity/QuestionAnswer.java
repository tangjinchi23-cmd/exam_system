package com.atguigu.exam.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * Question answer entity - the standard answer information for a question
 */
@Data
@TableName("question_answers")
@Schema(description = "Question answer information")
public class QuestionAnswer  extends BaseEntity{

    @Schema(description = "The associated question ID",
            example = "1")
    private Long questionId;  // Question ID

    @Schema(description = "The standard answer content",
            example = "Correct")
    private String answer;  // Answer content

    @Schema(description = "Grading keywords, used for AI grading of short answer questions",
            example = "object-oriented,encapsulation,inheritance,polymorphism")
    private String keywords;  // Keywords (used for grading short answer questions)
}
