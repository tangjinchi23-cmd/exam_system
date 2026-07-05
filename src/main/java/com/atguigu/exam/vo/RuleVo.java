package com.atguigu.exam.vo;

import com.atguigu.exam.entity.QuestionType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * Data transfer object for smart paper composition rules
 */
@Data
@Schema(description = "AI paper composition rule configuration")
public class RuleVo {

    @Schema(description = "Question type",
            example = "CHOICE",
            allowableValues = {"CHOICE", "JUDGE", "TEXT"})
    private QuestionType type;

    @Schema(description = "The list of specified question category IDs; leave empty to not restrict by category",
            example = "[1, 2, 3]")
    private List<Integer> categoryIds;

    @Schema(description = "The number of questions to draw",
            example = "10",
            minimum = "1")
    private Integer count;

    @Schema(description = "The score for each question",
            example = "5",
            minimum = "1")
    private Integer score;
}
