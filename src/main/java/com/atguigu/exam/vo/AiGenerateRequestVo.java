package com.atguigu.exam.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * AI question generation request Vo - the parameters required for smart question generation
 */
@Data
@Schema(description = "AI smart question generation request parameters")
public class AiGenerateRequestVo {

    @Schema(description = "The topic for generating questions",
            example = "Java object-oriented programming",
            requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "The topic cannot be empty")
    private String topic; // The topic for generating questions, e.g. "Spring framework"

    @Schema(description = "The number of questions to generate, range 1-20",
            example = "5",
            minimum = "1",
            maximum = "20",
            requiredMode = Schema.RequiredMode.REQUIRED)
    @Min(value = 1, message = "The number of questions must be at least 1")
    @Max(value = 20, message = "The number of questions must be at most 20")
    private Integer count; // The number of questions to generate

    @Schema(description = "Question types, multiple values separated by commas",
            example = "CHOICE,JUDGE,TEXT",
            allowableValues = {"CHOICE", "JUDGE", "TEXT", "CHOICE,JUDGE", "CHOICE,TEXT", "JUDGE,TEXT", "CHOICE,JUDGE,TEXT"})
    private String types; // Question types: e.g. "CHOICE,JUDGE,TEXT", multiple separated by commas

    @Schema(description = "Question difficulty level",
            example = "MEDIUM",
            allowableValues = {"EASY", "MEDIUM", "HARD"})
    private String difficulty; // Difficulty: EASY, MEDIUM, HARD

    @Schema(description = "Question category ID; you can specify the category the generated questions belong to",
            example = "1")
    private Long categoryId; // Category ID

    @Schema(description = "Whether to include multiple-answer questions; only valid when the question types include CHOICE",
            example = "false")
    private Boolean includeMultiple; // Whether to include multiple-answer questions

    @Schema(description = "Additional generation requirements and instructions",
            example = "Focus on practical application and include code examples")
    private String requirements; // Additional requirements, e.g. "Focus on practical application"
}
