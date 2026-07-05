package com.atguigu.exam.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Paper table - stores the basic information of exam papers
 */
@TableName(value ="paper")
@Data
@Schema(description = "Paper information")
public class Paper extends BaseEntity {

    @Schema(description = "Paper name",
            example = "Java Basics Knowledge Test")
    private String name; // Paper name

    @Schema(description = "Paper description",
            example = "This paper mainly examines Java basic syntax, object-oriented programming, and other knowledge points")
    private String description; // Paper description

    @Schema(description = "Paper status",
            example = "PUBLISHED",
            allowableValues = {"DRAFT", "PUBLISHED", "STOPPED"})
    private String status;

    @Schema(description = "Total score of the paper",
            example = "100.0")
    private BigDecimal totalScore; // Total score

    @Schema(description = "Number of questions",
            example = "20")
    private Integer questionCount; // Number of questions

    @Schema(description = "Exam duration, unit: minutes",
            example = "120")
    private Integer duration; // Exam duration

    @Schema(description = "The list of questions contained in the paper, including question details and scores")
    @TableField(exist = false)
    private List<Question> questions; // Question list, non-database field

}
