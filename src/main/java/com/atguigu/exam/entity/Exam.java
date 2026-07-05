package com.atguigu.exam.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Exam entity
 * Corresponds to the database exams table
 */
@Data
@TableName("exams")
public class Exam extends BaseEntity {

    private String name; // Exam name

    private String description; // Exam description

    private Integer duration; // Exam duration (minutes)

    @TableField("pass_score")
    private Integer passScore; // Passing score

    @TableField("total_score")
    private Integer totalScore; // Total score

    @TableField("question_count")
    private Integer questionCount; // Number of questions

    private String status; // Exam status: DRAFT, PUBLISHED (published), CLOSED (closed)

}
