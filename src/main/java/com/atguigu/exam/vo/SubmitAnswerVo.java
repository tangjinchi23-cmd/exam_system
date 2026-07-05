package com.atguigu.exam.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;

/**
 * User answer submission Vo - used when a student submits exam answers
 */
@Data
@Schema(description = "Exam answer submission data")
public class SubmitAnswerVo implements Serializable {

    @Schema(description = "Question ID; specifies which question is being answered",
            example = "1",
            requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "The question ID cannot be empty")
    private Integer questionId; // Question ID

    @Schema(description = "The answer submitted by the user",
            example = "A",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private String userAnswer; // User answer

    private static final long serialVersionUID = 1L; // Serialization version UID
}
