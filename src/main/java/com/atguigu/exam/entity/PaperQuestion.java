package com.atguigu.exam.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * Paper-question association table
 * @TableName paper_question
 */
@TableName(value ="paper_question")
@Data
@NoArgsConstructor
public class PaperQuestion extends BaseEntity {

    /**
     * Paper ID
     */
    private Integer paperId; // Paper ID

    /**
     * Question ID
     */
    private Long questionId; // Question ID

    /**
     * Question score
     */
    private BigDecimal score; // Question score


    /**
     * Constructor
     * @param paperId the paper ID
     * @param questionId the question ID
     * @param score the score
     */
    public PaperQuestion(Integer paperId, Long questionId, BigDecimal score) {
        this.paperId = paperId;
        this.questionId = questionId;
        this.score = score;
    }
}
