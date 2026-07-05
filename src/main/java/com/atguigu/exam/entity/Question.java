package com.atguigu.exam.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;
import java.math.BigDecimal;

/**
 * Question entity - the exam question information model
 *
 * This is one of the system's core entity classes, used to store various types of exam questions
 *
 * MyBatis Plus advanced features teaching:
 * 1. @TableField(exist = false): marks a non-database field, used for joined query results
 * 2. FieldFill.INSERT/INSERT_UPDATE: automatically fills the creation and update times
 * 3. Entity association: implements multi-table association via @TableField(exist = false)
 *
 * Business design:
 * - Supports multiple question types: multiple choice (CHOICE), true/false (JUDGE), short answer (TEXT)
 * - Supports difficulty grading: easy (EASY), medium (MEDIUM), hard (HARD)
 * - Supports category management: associates the category table via categoryId
 *
 * @author Smart Learning Platform Development Team
 * @version 1.0
 */
@Data  // Lombok annotation: automatically generates all getter and setter methods
@TableName("questions")  // Corresponds to the database table: questions
@Schema(description = "Question information")
public class Question extends BaseEntity {

    @Schema(description = "The title/content of the question",
            example = "Which of the following statements about Java object-oriented programming is correct?")
    private String title;

    @Schema(description = "Question type",
            example = "CHOICE",
            allowableValues = {"CHOICE", "JUDGE", "TEXT"})
    private String type;

    @Schema(description = "Whether it is a multiple-answer question; only valid for multiple choice questions",
            example = "false")
    private Boolean multi;

    @Schema(description = "Question category ID",
            example = "1")
    private Long categoryId;

    @Schema(description = "Question difficulty level",
            example = "MEDIUM",
            allowableValues = {"EASY", "MEDIUM", "HARD"})
    private String difficulty;

    @Schema(description = "Default score of the question",
            example = "5")
    private Integer score;

    @Schema(description = "Score within a specific paper",
            example = "10.0")
    @TableField(exist = false)  // Marked as a non-database field
    private BigDecimal paperScore;

    @Schema(description = "Question analysis; a detailed explanation of the answer",
            example = "Java is an object-oriented programming language that supports the three main features of encapsulation, inheritance, and polymorphism...")
    private String analysis;

    // Multi-table
    @Schema(description = "The list of choices for a multiple choice question, including options A, B, C, D, etc.")
    @TableField(exist = false)
    private List<QuestionChoice> choices;

    // Multi-table
    @Schema(description = "The question's answer information, including the correct answer and grading criteria")
    @TableField(exist = false)
    private QuestionAnswer answer;

    // Multi-table
    @Schema(description = "The category information the question belongs to")
    @TableField(exist = false)
    private Category category;
}
