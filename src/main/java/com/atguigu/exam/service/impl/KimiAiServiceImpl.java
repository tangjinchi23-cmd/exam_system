package com.atguigu.exam.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.atguigu.exam.config.properties.KimiApiProperties;
import com.atguigu.exam.entity.Question;
import com.atguigu.exam.service.KimiAiService;
import com.atguigu.exam.vo.AiGenerateRequestVo;
import com.baomidou.mybatisplus.core.toolkit.ObjectUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.*;

/**
 * Kimi AI service implementation class
 * Calls the Kimi API to intelligently generate questions
 */
@Slf4j
@Service
public class KimiAiServiceImpl implements KimiAiService {
    @Autowired
    private WebClient webClient;
    @Autowired
    private KimiApiProperties kimiApiProperties;

    @Override
    public String buildPrompt(AiGenerateRequestVo request) {
        StringBuilder prompt = new StringBuilder();

        prompt.append("Please generate ").append(request.getCount()).append(" questions about [")
                .append(request.getTopic()).append("] for me.\n\n");

        prompt.append("Requirements:\n");

        // Question type requirements
        if (request.getTypes() != null && !request.getTypes().isEmpty()) {
            List<String> typeList = Arrays.asList(request.getTypes().split(","));
            prompt.append("- Question types: ");
            for (String type : typeList) {
                switch (type.trim()) {
                    case "CHOICE":
                        prompt.append("multiple choice questions");
                        if (request.getIncludeMultiple() != null && request.getIncludeMultiple()) {
                            prompt.append(" (including single-answer and multiple-answer)");
                        }
                        prompt.append(" ");
                        break;
                    case "JUDGE":
                        prompt.append("true/false questions (**Important: ensure the number of correct and incorrect answers is roughly balanced; do not make them all correct or all incorrect**) ");
                        break;
                    case "TEXT":
                        prompt.append("short answer questions ");
                        break;
                }
            }
            prompt.append("\n");
        }

        // Difficulty requirement
        if (request.getDifficulty() != null) {
            String difficultyText = switch (request.getDifficulty()) {
                case "EASY" -> "easy";
                case "MEDIUM" -> "medium";
                case "HARD" -> "hard";
                default -> "medium";
            };
            prompt.append("- Difficulty level: ").append(difficultyText).append("\n");
        }

        // Additional requirements
        if (request.getRequirements() != null && !request.getRequirements().isEmpty()) {
            prompt.append("- Special requirements: ").append(request.getRequirements()).append("\n");
        }

        // Special requirements for true/false questions
        if (request.getTypes() != null && request.getTypes().contains("JUDGE")) {
            prompt.append("- **Special requirements for true/false questions**:\n");
            prompt.append("  * Ensure that the number of correct answers (TRUE) and incorrect answers (FALSE) among the generated true/false questions is as balanced as possible\n");
            prompt.append("  * Do not make all true/false questions correct or all incorrect\n");
            prompt.append("  * Incorrect statements should be common misconceptions or easily confused concepts\n");
            prompt.append("  * Correct statements should be important fundamental knowledge points\n");
        }

        prompt.append("\nPlease return strictly in the following JSON format, without including any other text:\n");
        prompt.append("```json\n");
        prompt.append("{\n");
        prompt.append("  \"questions\": [\n");
        prompt.append("    {\n");
        prompt.append("      \"title\": \"the question content\",\n");
        prompt.append("      \"type\": \"CHOICE|JUDGE|TEXT\",\n");
        prompt.append("      \"multi\": true/false,\n");
        prompt.append("      \"difficulty\": \"EASY|MEDIUM|HARD\",\n");
        prompt.append("      \"score\": 5,\n");
        prompt.append("      \"choices\": [\n");
        prompt.append("        {\"content\": \"the option content\", \"isCorrect\": true/false, \"sort\": 1}\n");
        prompt.append("      ],\n");
        prompt.append("      \"answer\": \"TRUE or FALSE (for true/false questions)|text answer (for short answer questions)\",\n");
        prompt.append("      \"analysis\": \"the question analysis\"\n");
        prompt.append("    }\n");
        prompt.append("  ]\n");
        prompt.append("}\n");
        prompt.append("```\n\n");

        prompt.append("Notes:\n");
        prompt.append("1. Multiple choice questions must have a choices array; true/false and short answer questions set the answer field\n");
        prompt.append("2. Set the multi field to true for multiple-answer questions and false for single-answer questions\n");
        prompt.append("3. **The answer field of a true/false question can only be \"TRUE\" or \"FALSE\"; please ensure the answers are reasonably distributed**\n");
        prompt.append("4. Every question must have a detailed analysis\n");
        prompt.append("5. Questions should have practical value and be close to real-world application scenarios\n");
        prompt.append("6. Return strictly in JSON format to ensure it can be parsed correctly\n");

        // If only true/false questions are generated, additionally emphasize answer balance
        if (request.getTypes() != null && request.getTypes().equals("JUDGE") && request.getCount() > 1) {
            prompt.append("7. **True/false answer distribution requirement**: among the ").append(request.getCount()).append(" true/false questions, ");
            int halfCount = request.getCount() / 2;
            if (request.getCount() % 2 == 0) {
                prompt.append("please generate ").append(halfCount).append(" correct (TRUE) and ").append(halfCount).append(" incorrect (FALSE) questions");
            } else {
                prompt.append("please generate about ").append(halfCount).append("-").append(halfCount + 1).append(" correct (TRUE) and about ").append(halfCount).append("-").append(halfCount + 1).append(" incorrect (FALSE) questions");
            }
        }

        return prompt.toString();
    }



    /**
     * When making a Kimi call, there are three attempts
     *  call succeeds
     *  call fails
     *  1. rate limited, the API has no credit
     *  2. data structure problem
     *  3. network problem
     * for + try
     * @return
     */
    @Override
    public String callKimiAi(String prompt) throws InterruptedException {
        int maxTry = 3;

        for(int i=1;i<=maxTry;i++){
            try {
                Map<String, Object> requestBody = new HashMap<>();
                requestBody.put("model",kimiApiProperties.getModel());
                requestBody.put("temperature", kimiApiProperties.getTemperature());
                requestBody.put("max_tokens", kimiApiProperties.getMaxTokens());
                List<Map<String, Object>> messages = new ArrayList<>();
                Map<String, Object> userMessage = new HashMap<>();
                userMessage.put("role","user");
                userMessage.put("content",prompt);
                messages.add(userMessage);

                requestBody.put("messages", messages);

                String response = webClient
                        .post()
                        .bodyValue(requestBody)
                        .retrieve()
                        .bodyToMono(String.class).block();

                JSONObject resultObject = JSONObject.parseObject(response);
                if (resultObject.containsKey("error")) {
                    /**
                     * {
                     *     "error": {
                     *         "type": "content_filter",
                     *         "message": "The request was rejected because it was considered high risk"
                     *     }
                     * }
                     */
                    String errorMessage =  resultObject.getJSONObject("error").getString("message");
                    throw new Exception(errorMessage);
                }else {
                    /**
                     {
                     "id": "cmpl-04ea926191a14749b7f2c7a48a68abc6",
                     "object": "chat.completion",
                     "created": 1698999496,
                     "model": "kimi-k2.5",
                     "choices": [
                     {
                     "index": 0,
                     "message": {
                     "role": "assistant",
                     "content": " Hello, Li Lei! 1+1 equals 2. If you have any other questions, feel free to ask!"
                     },
                     "finish_reason": "stop"
                     }
                     ],
                     "usage": {
                     "prompt_tokens": 19,
                     "completion_tokens": 21,
                     "total_tokens": 40,
                     "cached_tokens": 10  # the number of tokens that hit the cache; only models that support automatic caching return this field
                     }
                     }
                     */
                    String content = resultObject
                            .getJSONArray("choices")
                            .getJSONObject(0)
                            .getJSONObject("message")
                            .getString("content");
                    if(ObjectUtils.isEmpty(content)){
                        throw new Exception("The returned data is empty");
                    }
                    return content;
                }
            }catch (Exception e){
                log.error("Failed to call the Kimi API, attempt {}, error message: {}", i, e.getMessage());
                if(i== maxTry){
                    throw new RuntimeException("Failed to call the Kimi API, error message: " + e.getMessage());
                }
                Thread.sleep(5000); // Wait 5 seconds before retrying
            }
        }
        throw new RuntimeException("Failed to call the Kimi API: no valid response was obtained");
    }



    /**
     * Build the grading prompt
     */
    public String buildGradingPrompt(Question question, String userAnswer, Integer maxScore) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("You are a professional exam grader. Please grade the following question:\n\n");

        prompt.append("[Question Information]\n");
        prompt.append("Question type: ").append(getQuestionTypeText(question.getType())).append("\n");
        prompt.append("Question: ").append(question.getTitle()).append("\n");
        prompt.append("Standard answer: ").append(question.getAnswer().getAnswer()).append("\n");
        prompt.append("Full marks: ").append(maxScore).append(" points\n\n");

        prompt.append("[Student Answer]\n");
        prompt.append(userAnswer.trim().isEmpty() ? "(no answer)" : userAnswer).append("\n\n");

        prompt.append("[Grading Requirements]\n");
        if ("CHOICE".equals(question.getType()) || "JUDGE".equals(question.getType())) {
            prompt.append("- Objective question: full marks if the answer is completely correct, 0 points if the answer is wrong\n");
        } else if ("TEXT".equals(question.getType())) {
            prompt.append("- Subjective question: score based on the accuracy, completeness, and logic of the answer\n");
            prompt.append("- Answer points correct and complete: 80-100% of the marks\n");
            prompt.append("- Answer basically correct but not complete enough: 60-80% of the marks\n");
            prompt.append("- Answer partially correct: 30-60% of the marks\n");
            prompt.append("- Answer completely wrong or no answer: 0 points\n");
        }

        prompt.append("\nPlease return the grading result in the following JSON format:\n");
        prompt.append("{\n");
        prompt.append("  \"score\": the actual score (integer),\n");
        prompt.append("  \"feedback\": \"specific evaluation feedback (within 50 words)\",\n");
        prompt.append("  \"reason\": \"the reason for point deductions or the basis for the score (within 30 words)\"\n");
        prompt.append("}");

        return prompt.toString();
    }

    /**
     * Get the question type text
     */
    private String getQuestionTypeText(String type) {
        Map<String, String> typeMap = new HashMap<>();
        typeMap.put("CHOICE", "multiple choice question");
        typeMap.put("JUDGE", "true/false question");
        typeMap.put("TEXT", "short answer question");
        return typeMap.getOrDefault(type, "unknown question type");
    }

    public String buildSummaryPrompt(Integer totalScore, Integer maxScore, Integer questionCount, Integer correctCount) {
        double percentage = (double) totalScore / maxScore * 100;

        StringBuilder prompt = new StringBuilder();
        prompt.append("You are a senior education expert. Please provide a professional overall assessment and study suggestions for the student's exam performance:\n\n");

        prompt.append("[Exam Score]\n");
        prompt.append("Total score: ").append(totalScore).append("/").append(maxScore).append(" points\n");
        prompt.append("Score rate: ").append(String.format("%.1f", percentage)).append("%\n");
        prompt.append("Total number of questions: ").append(questionCount).append("\n");
        prompt.append("Number of correct answers: ").append(correctCount).append("\n\n");

        prompt.append("[Requirements]\n");
        prompt.append("Please provide an overall exam assessment of about 150 words, including:\n");
        prompt.append("1. An objective evaluation of the performance in this exam\n");
        prompt.append("2. Pointing out strengths and weaknesses\n");
        prompt.append("3. Providing specific study suggestions and directions for improvement\n");
        prompt.append("4. Giving encouragement and motivation\n\n");

        prompt.append("Please return the assessment content directly, without any special formatting:");

        return prompt.toString();
    }

}
