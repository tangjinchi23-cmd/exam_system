package com.atguigu.exam.service;


import com.atguigu.exam.entity.Question;
import com.atguigu.exam.vo.AiGenerateRequestVo;

/**
 * Kimi AI service interface
 * Used to call the Kimi API to generate questions
 */
public interface KimiAiService {
    /**
     *
     * @param requestVo
     * @return
     */
    String buildPrompt(AiGenerateRequestVo requestVo);
    /**
     * Call the Kimi API to generate questions
     * @return
     */
    String callKimiAi(String prompt) throws InterruptedException;

    String buildSummaryPrompt(Integer totalScore, Integer maxScore, Integer questionCount, Integer correctCount);

    String buildGradingPrompt(Question question, String userAnswer, Integer maxScore);
}