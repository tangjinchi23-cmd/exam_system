package com.atguigu.exam.controller;


import com.atguigu.exam.common.Result;
import com.atguigu.exam.entity.ExamRecord;
import com.atguigu.exam.service.ExamService;
import com.atguigu.exam.vo.StartExamVo;
import com.atguigu.exam.vo.SubmitAnswerVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Exam controller - handles HTTP requests related to the exam process
 * Includes starting an exam, submitting answers, AI grading, score queries, and more
 */
@Slf4j
@RestController  // REST controller, returns JSON data
@RequestMapping("/api/exams")  // Exam API path prefix
@CrossOrigin(origins = "*")  // Allow cross-origin access
@Tag(name = "Exam Management", description = "Exam-process-related operations, including starting an exam, submitting answers, AI grading, score queries, and more")  // Swagger API group
public class ExamController {

    @Autowired
    ExamService examService;
    /**
     * Start an exam - create a new exam record
     * @param startExamVo the start-exam request DTO
     * @return the exam record
     */
    @PostMapping("/start")  // Handle POST requests
    @Operation(summary = "Start an exam", description = "The student starts the exam; creates an exam record and returns the paper content")  // API description
    public Result<ExamRecord> startExam(@RequestBody StartExamVo startExamVo) {
        // TODO: get the current logged-in user ID from the SecurityContext  // Use a fixed user ID for now
        ExamRecord examRecord = examService.saveExam(startExamVo);
        return Result.success(examRecord, "Exam started successfully");
    }

    /**
     * Submit answers - the student submits exam answers
     * @param examRecordId the exam record ID
     * @param answers      the list of answers
     */
    @PostMapping("/{examRecordId}/submit")  // Handle POST requests
    @Operation(summary = "Submit exam answers", description = "The student submits exam answers, and the system records the answering status")  // API description
    public Result<Void> submitAnswers(
            @Parameter(description = "Exam record ID") @PathVariable Integer examRecordId,
            @RequestBody List<SubmitAnswerVo> answers) {
        ExamRecord examRecord = examService.submit(examRecordId,answers);
        return Result.success("Answers submitted successfully");
    }

    /**
     * AI automatic grading - trigger intelligent grading of the paper
     * @param examRecordId the exam record ID
     */
    @PostMapping("/{examRecordId}/grade")  // Handle POST requests
    @Operation(summary = "AI automatic grading", description = "Use AI technology to automatically grade the paper, especially the intelligent scoring of short answer questions")  // API description
    public Result<ExamRecord> gradeExam(
            @Parameter(description = "Exam record ID") @PathVariable Integer examRecordId) {

        return Result.success(null, "Paper grading completed");
    }

    /**
     * Get exam record details by ID - query a specific exam result
     */
    @GetMapping("/{id}")  // Handle GET requests
    @Operation(summary = "Query exam record details", description = "Get the detailed information of the specified exam record, including the answering status and score")  // API description
    public Result<ExamRecord> getExamRecordById(
            @Parameter(description = "Exam record ID") @PathVariable Integer id) {
        ExamRecord examRecord = examService.getExamRecodeDetail(id);
        log.info("Query exam record details, exam record ID: {}, exam record: {}", id, examRecord);
        return Result.success(examRecord);
    }

    /**
     * Get the exam record list - query all exam records
     */
    @GetMapping("/records")  // Handle GET requests
    @Operation(summary = "Get the exam record list", description = "Get the list of all exam records, including basic information and scores")  // API description
    public Result<List<ExamRecord>> getMyRecords() {
        return Result.success(null);
    }
}
