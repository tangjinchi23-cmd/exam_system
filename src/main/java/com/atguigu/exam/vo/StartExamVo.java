package com.atguigu.exam.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * Start exam request Vo - the parameters submitted when a student starts an exam
 */
@Data
@Schema(description = "Start exam request parameters")
public class StartExamVo {

    @Schema(description = "Paper ID; specifies the exam paper to take",
            example = "1",
            requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "The paper ID cannot be empty")
    private Integer paperId; // Paper ID

    @Schema(description = "Candidate name",
            example = "John Doe",
            requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "The candidate name cannot be empty")
    private String studentName; // Candidate name
}
