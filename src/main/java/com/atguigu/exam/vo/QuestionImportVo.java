package com.atguigu.exam.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * Question batch import Vo - used for data transfer of Excel imports and AI-generated questions
 */
@Data
@Schema(description = "Question import data transfer object")
public class QuestionImportVo {

    @Schema(description = "The title/content of the question",
            example = "Which of the following statements about Java object-oriented programming is correct?",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private String title; // Question title

    @Schema(description = "Question type",
            example = "CHOICE",
            allowableValues = {"CHOICE", "JUDGE", "TEXT"})
    private String type; // Question type: CHOICE, JUDGE, TEXT

    @Schema(description = "Whether it is a multiple-answer question (only valid for multiple choice questions)",
            example = "false")
    private Boolean multi; // Whether it is a multiple-answer question (only valid for multiple choice questions)

    @Schema(description = "Question category ID",
            example = "1")
    private Long categoryId; // Category ID

    @Schema(description = "Category name (for display only, not saved to the database)",
            example = "Java Basics")
    private String categoryName; // Category name (for display, not persisted)

    @Schema(description = "Question difficulty level",
            example = "MEDIUM",
            allowableValues = {"EASY", "MEDIUM", "HARD"})
    private String difficulty; // Difficulty: EASY, MEDIUM, HARD

    @Schema(description = "Default score of the question",
            example = "5")
    private Integer score; // Default score

    @Schema(description = "Question analysis/explanation",
            example = "Java is an object-oriented programming language that supports the three main features of encapsulation, inheritance, and polymorphism...")
    private String analysis; // Question analysis

    @Schema(description = "The list of choices for a multiple choice question (only needed for multiple choice questions)")
    private List<ChoiceImportDto> choices; // Multiple choice options

    @Schema(description = "Question answer (used for true/false and short answer questions)",
            example = "Correct")
    private String answer; // Answer (true/false and short answer questions)

    @Schema(description = "Answer keywords (used for AI grading of short answer questions)",
            example = "object-oriented,encapsulation,inheritance,polymorphism")
    private String keywords; // Keywords (used for grading short answer questions)

    /**
     * Multiple choice option import DTO
     */
    @Data
    @Schema(description = "Multiple choice option data")
    public static class ChoiceImportDto {

        @Schema(description = "The option content",
                example = "Java supports multiple inheritance",
                requiredMode = Schema.RequiredMode.REQUIRED)
        private String content; // Option content

        @Schema(description = "Whether this is the correct answer",
                example = "false")
        private Boolean isCorrect; // Whether it is the correct answer

        @Schema(description = "The option's sort order number",
                example = "1")
        private Integer sort; // Sort order
    }
}
