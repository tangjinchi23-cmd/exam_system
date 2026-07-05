package com.atguigu.exam.vo;

import lombok.Data;

@Data
public class QuestionQueryVo {

    //@Parameter(description = "Category ID filter condition") @RequestParam(required = false)
    private Long categoryId;
    //@Parameter(description = "Difficulty filter condition, possible values: EASY/MEDIUM/HARD") @RequestParam(required = false)
    private String difficulty;
    //@Parameter(description = "Question type filter condition, possible values: CHOICE/JUDGE/TEXT") @RequestParam(required = false)
    private String type;
    //@Parameter(description = "Keyword search, fuzzy query on the question title") @RequestParam(required = false)
    private String keyword;
}
