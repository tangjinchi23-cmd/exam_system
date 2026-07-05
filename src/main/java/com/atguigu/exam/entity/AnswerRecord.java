package com.atguigu.exam.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * Answer record table - stores the answer details for each question of a student
 */
@TableName(value ="answer_record")
@Data
@NoArgsConstructor
@Schema(description = "Answer record information")
public class AnswerRecord extends BaseEntity {

    @Schema(description = "The associated exam record ID",
            example = "1")
    private Integer examRecordId; // Exam record ID

    @Schema(description = "Question ID",
            example = "5")
    private Integer questionId; // Question ID

    @Schema(description = "The answer submitted by the student",
            example = "A")
    private String userAnswer; // User answer

    @Schema(description = "The score for this question",
            example = "5")
    private Integer score; // Score

    @Schema(description = "Answer correctness",
            example = "1",
            allowableValues = {"0", "1", "2"})
    private Integer isCorrect; // Whether correct (0: incorrect, 1: correct, 2: partially correct)

    @Schema(description = "The evaluation comments from AI-powered grading",
            example = "The answer is basically correct, but it lacks an explanation of the key concepts...")
    private String aiCorrection; // AI grading comments


    public AnswerRecord(Integer examRecordId, Integer questionId, String userAnswer) {
        this.examRecordId = examRecordId;
        this.questionId = questionId;
        this.userAnswer = userAnswer;
    }
}
