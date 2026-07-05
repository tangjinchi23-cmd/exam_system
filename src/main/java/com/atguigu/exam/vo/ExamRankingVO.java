package com.atguigu.exam.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Exam ranking VO - a data object dedicated to ranking display
 * Contains only the core fields required for the ranking, avoiding querying too much useless data
 */
@Data
@Schema(description = "Exam ranking information")
public class ExamRankingVO implements Serializable {

    @Schema(description = "Exam record ID", example = "1")
    private Integer id; // Exam record ID

    @Schema(description = "Candidate name", example = "John Doe")
    private String studentName; // Candidate name

    @Schema(description = "Exam score", example = "85")
    private Integer score; // Exam score

    @Schema(description = "Paper ID", example = "1")
    private Integer examId; // Paper ID

    @Schema(description = "Paper name", example = "Java Basics Knowledge Test")
    private String paperName; // Paper name (obtained via a join query)

    @Schema(description = "Total score of the paper", example = "100")
    private BigDecimal paperTotalScore; // Total score of the paper (obtained via a join query)

    @Schema(description = "Exam start time", example = "2024-01-15 09:00:00")
    private LocalDateTime startTime; // Start time

    @Schema(description = "Exam end time", example = "2024-01-15 11:00:00")
    private LocalDateTime endTime; // End time

    @Schema(description = "Exam time taken (minutes)", example = "120")
    private Long duration; // Exam time taken, unit: minutes

    /**
     * To maintain front-end compatibility, provide data in the paper object format.
     * The front-end code uses record.paper.name and record.paper.totalScore
     */
    @Schema(description = "Paper information object (front-end compatible)")
    public Map<String, Object> getPaper() {
        Map<String, Object> paper = new HashMap<>();
        paper.put("id", this.examId);
        paper.put("name", this.paperName);
        paper.put("totalScore", this.paperTotalScore);
        return paper;
    }

    private static final long serialVersionUID = 1L; // Serialization version number
}
