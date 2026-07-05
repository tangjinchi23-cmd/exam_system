package com.atguigu.exam.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Map;

/**
 * Paper data transfer object - used when manually creating a paper
 */
@Data
@Schema(description = "Paper creation request parameters")
public class PaperVo implements Serializable {

    @Schema(description = "Paper name",
            example = "Java Basics Knowledge Test Paper",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private String name; // Paper name

    @Schema(description = "Paper description",
            example = "This paper mainly examines Java basic syntax, object-oriented programming, and other knowledge points")
    private String description; // Paper description

    @Schema(description = "Exam duration (minutes)",
            example = "120",
            minimum = "1",
            maximum = "600")
    private Integer duration;

    @Schema(description = "Paper question configuration; the key is the question ID and the value is that question's score",
            example = "{\"1\": 5.0, \"2\": 10.0, \"3\": 15.0}")
    private Map<Integer, BigDecimal> questions; // Question ID and score

    private static final long serialVersionUID = 1L; // Serialization version UID
}
