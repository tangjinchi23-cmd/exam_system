package com.atguigu.exam.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * System statistics Vo - used for home page data display
 */
@Data
@Schema(description = "System statistics data")
public class StatsVo {

    @Schema(description = "Total number of questions",
            example = "150")
    private Long questionCount;      // Total number of questions

    @Schema(description = "Total number of users",
            example = "50")
    private Long userCount;          // Total number of users

    @Schema(description = "Total number of exam sessions",
            example = "25")
    private Long examCount;          // Total number of exam sessions

    @Schema(description = "Number of exams today",
            example = "5")
    private Long todayExamCount;     // Number of exams today

    @Schema(description = "Total number of categories",
            example = "8")
    private Long categoryCount;      // Total number of categories

    @Schema(description = "Total number of papers",
            example = "12")
    private Long paperCount;         // Total number of papers

    public StatsVo() {
        // Default constructor  // Initialize default values
        this.questionCount = 0L;
        this.userCount = 0L;
        this.examCount = 0L;
        this.todayExamCount = 0L;
        this.categoryCount = 0L;
        this.paperCount = 0L;
    }
}
