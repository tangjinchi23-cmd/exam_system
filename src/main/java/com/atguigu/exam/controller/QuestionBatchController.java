package com.atguigu.exam.controller;


import com.atguigu.exam.common.Result;
import com.atguigu.exam.service.QuestionService;
import com.atguigu.exam.utils.ExcelUtil;
import com.atguigu.exam.vo.AiGenerateRequestVo;
import com.atguigu.exam.vo.QuestionImportVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Question batch management controller - handles HTTP requests related to batch question operations
 * Includes Excel import, AI question generation, batch validation, and more
 */
@Slf4j  // Logging annotation
@RestController  // REST controller, returns JSON data
@RequestMapping("/api/questions/batch")  // Batch question operation API path prefix
@CrossOrigin(origins = "*")  // Allow cross-origin access
@Tag(name = "Question Batch Operations", description = "Batch question management operations, including Excel import, AI question generation, batch validation, and more")  // Swagger API group
public class QuestionBatchController {

    @Autowired
    private QuestionService   questionService;
    /**
     * Download the Excel import template
     * @return the Excel template file
     */
    @GetMapping("/template")  // Handle GET requests
    @Operation(summary = "Download the Excel import template", description = "Download the Excel template file for batch question import")  // API description
    public ResponseEntity<byte[]> downloadTemplate() throws IOException {
      byte[] template =  ExcelUtil.generateTemplate();
      ResponseEntity<byte[]> responseEntity = ResponseEntity.ok()
              .header("Content-Disposition", "attachment; filename=template.xlsx")
              .contentType(MediaType.APPLICATION_OCTET_STREAM)
              .body(template);
      return responseEntity;
    }

    /**
     * Preview the Excel file content (without persisting)
     * @param file the Excel file
     * @return the parsed question list
     */
    @PostMapping("/preview-excel")  // Handle POST requests
    @Operation(summary = "Preview the Excel file content", description = "Parse and preview the question content in the Excel file, without importing it into the database")  // API description
    public Result<List<QuestionImportVo>> previewExcel(
            @Parameter(description = "The Excel file, supporting .xls and .xlsx formats") @RequestParam("file") MultipartFile file) throws IOException {
        List<QuestionImportVo> questionImportVos = questionService.previeExcel(file);
        log.info("Preview the Excel file content, parsed {} questions", questionImportVos.size());
        return Result.success(questionImportVos, "Excel file previewed successfully");
    }



    /**
     * Generate questions using AI (preview, without persisting)
     * @param request the AI generation request parameters
     * @return the generated question list
     */
    @PostMapping("/ai-generate")  // Handle POST requests
    @Operation(summary = "AI smart question generation", description = "Use AI to intelligently generate questions based on the specified topic and requirements, supporting a preview before deciding whether to import")  // API description
    public Result<List<QuestionImportVo>> generateQuestionsByAi(
            @RequestBody @Validated AiGenerateRequestVo request) throws InterruptedException {
        List<QuestionImportVo> questionImportVos = questionService.aiGenerateQuestions(request);
        log.info("Generate questions using AI, topic: {}, generated {} questions", request.getTopic(), questionImportVos.size());
        return Result.success(questionImportVos);
    }

    /**
     * Batch import questions (generic endpoint, supporting Excel import or confirmed import after AI generation)
     * @param questions the list of question import DTOs
     * @return the import result
     */
    @PostMapping("/import-questions")  // Handle POST requests
    @Operation(summary = "Batch import questions", description = "Batch import a list of questions into the database, supporting import after Excel parsing or confirmed import after AI generation")  // API description
    public Result<String> importQuestions(@RequestBody List<QuestionImportVo> questions) {

        String result = questionService.importQuestions(questions);
        log.info("Batch import questions from the Excel file, result: {}", result);
        return Result.success(result, "Excel file imported successfully");

    }

    /**
     * Validate question data
     * @param questions the question list
     * @return the validation result
     */
    @PostMapping("/validate")  // Handle POST requests
    @Operation(summary = "Validate question data", description = "Validate the completeness and format correctness of the question data, returning the validation result and error messages")  // API description
    public Result<String> validateQuestions(@RequestBody List<QuestionImportVo> questions) {

        return Result.error("Failed to validate the question data!");
    }

    /**
     * Validate a single question's data
     * @param question the question data
     * @param index the question number
     * @return the error message, or null if validation passes
     */
    private String validateSingleQuestion(QuestionImportVo question, int index) {
        // Validate the basic fields
        if (question.getTitle() == null || question.getTitle().trim().isEmpty()) {
            return String.format("Question %d: the question content cannot be empty", index);
        }

        if (question.getType() == null || question.getType().trim().isEmpty()) {
            return String.format("Question %d: the question type cannot be empty", index);
        }

        if (!"CHOICE".equals(question.getType()) && !"JUDGE".equals(question.getType()) && !"TEXT".equals(question.getType())) {
            return String.format("Question %d: the question type must be CHOICE, JUDGE, or TEXT", index);
        }

        // Validate fields specific to multiple choice questions
        if ("CHOICE".equals(question.getType())) {
            if (question.getChoices() == null || question.getChoices().isEmpty()) {
                return String.format("Question %d: a multiple choice question must have options", index);
            }

            if (question.getChoices().size() < 2) {
                return String.format("Question %d: a multiple choice question needs at least 2 options", index);
            }

            boolean hasCorrectAnswer = question.getChoices().stream()
                    .anyMatch(choice -> choice.getIsCorrect() != null && choice.getIsCorrect());

            if (!hasCorrectAnswer) {
                return String.format("Question %d: a multiple choice question must have a correct answer", index);
            }
        } else {
            // True/false and short answer questions require an answer
            if (question.getAnswer() == null || question.getAnswer().trim().isEmpty()) {
                return String.format("Question %d: a %s must have an answer", index,
                    "JUDGE".equals(question.getType()) ? "true/false question" : "short answer question");
            }
        }

        return null; // Validation passed
    }
}
