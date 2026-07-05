package com.atguigu.exam.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Exam record table - stores students' exam process and result data
 */
@TableName(value ="exam_records")
@Data
@Schema(description = "Exam record information")
public class ExamRecord extends BaseEntity {

    @Schema(description = "Paper ID; the associated exam paper",
            example = "1")
    private Integer examId; // Paper ID

    @Schema(description = "Candidate name",
            example = "John Doe")
    private String studentName; // Candidate name

    @Schema(description = "Exam score",
            example = "85")
    private Integer score; // Score

    @Schema(description = "Answer records; stores all answer content in JSON format",
            example = "[{\"questionId\":1,\"userAnswer\":\"A\"},{\"questionId\":2,\"userAnswer\":\"B\"}]")
    private String answers; // Answer records

    @Schema(description = "Exam start time",
            example = "2024-01-15 09:00:00")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime startTime; // Start time

    @Schema(description = "Exam end time",
            example = "2024-01-15 11:00:00")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime endTime; // End time

    @Schema(description = "Exam status",
            example = "GRADED",
            allowableValues = {"IN_PROGRESS", "COMPLETED", "GRADED"})
    private String status; // Exam status

    @Schema(description = "Number of window switches, used to monitor abnormal behavior during the exam",
            example = "2")
    private Integer windowSwitches; // Number of window switches


    @Schema(description = "The detailed answer record list, including the answer and score of each question")
    @TableField(exist = false)
    private List<AnswerRecord> answerRecords; // Answer record list

    @Schema(description = "The associated paper information, including the paper's detailed content and questions")
    @TableField(exist = false)
    private Paper paper; // Paper information

}
