package com.atguigu.exam.controller;

import com.atguigu.exam.common.Result;
import com.atguigu.exam.entity.Paper;
import com.atguigu.exam.service.PaperService;
import com.atguigu.exam.vo.AiPaperVo;
import com.atguigu.exam.vo.PaperVo;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Paper controller - handles HTTP requests related to paper management
 * Includes CRUD of papers, AI smart paper composition, status management, and more
 */
@CrossOrigin
@Slf4j
@RestController  // REST controller, returns JSON data
@RequestMapping("/api/papers")  // Paper API path prefix
@Tag(name = "Paper Management", description = "Paper-related operations, including create, query, update, delete, and the AI smart paper composition feature")  // Swagger API group
public class PaperController {

    @Autowired
    private PaperService paperService;

    /**
     * Get the list of all papers (supports fuzzy search and status filtering)
     */
    @GetMapping("/list")
    @Operation(summary = "Get the paper list", description = "Paper list query supporting fuzzy search by name and status filtering")
    public Result<List<Paper>> listPapers(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String status) {

        LambdaQueryWrapper<Paper> queryWrapper = new LambdaQueryWrapper<>();

        queryWrapper
                .eq(status != null, Paper::getStatus, status)
                .like(name != null && !name.trim().isEmpty(), Paper::getName, name)
                .orderByDesc(Paper::getCreateTime);

        List<Paper> papers = paperService.list(queryWrapper);

        log.info("Query the paper list, parameters: name={}, status={}, result count={}", name, status, papers.size());

        return Result.success(papers);
    }

    /**
     * Manually create a paper
     */
    @PostMapping  // Handle POST requests
    @Operation(summary = "Manually create a paper", description = "Create a paper by manually selecting questions")  // API description
    public Result<Paper> createPaper(@RequestBody PaperVo paperVo) {
        Paper paper = paperService.cratePaper(paperVo);
        return Result.success(paper, "Paper created successfully");
    }

    /**
     * Update a paper
     * @param id the paper ID
     * @param paperVo the paper update data
     * @return the operation result
     */
    @PutMapping("/{id}")  // Handle PUT requests
    @Operation(summary = "Update paper information", description = "Update the basic information and question configuration of a paper")  // API description
    public Result<Paper> updatePaper(
            @Parameter(description = "Paper ID") @PathVariable Integer id,
            @RequestBody PaperVo paperVo) {
        Paper paper = paperService.updatePaper(id,paperVo);
        log.info("Update paper - ID: {}, new name: {}", id, paperVo.getName());
        return Result.success(paper, "Paper updated successfully");
    }

    /**
     * AI smart paper composition (new version)
     * @param aiPaperVo the data containing the paper information and composition rules
     * @return the created paper
     */
    @PostMapping("/ai")  // Handle POST requests
    @Operation(summary = "AI smart paper composition", description = "Use AI to automatically generate a paper based on the configured rules (question type distribution, difficulty ratio, etc.)")  // API description
    public Result<Paper> createPaperWithAI(@RequestBody AiPaperVo aiPaperVo) {
        Paper paper =   paperService.aicreatePaper(aiPaperVo);
        log.info("AI smart paper composition - paper name: {}", aiPaperVo.getName());
        return Result.success(paper, "AI smart paper composition succeeded");
    }

    /**
     * Get paper details (including questions)
     */
    @GetMapping("/{id}")  // Handle GET requests
    @Operation(summary = "Get paper details", description = "Get the detailed information of a paper, including the paper's basic information and all its questions")  // API description
    public Result<Paper> getPaperById(@Parameter(description = "Paper ID") @PathVariable Integer id) {
        Paper paper = paperService.getPaperById(id);
        return Result.success(paper);
    }

    /**
     * Update the paper status (publish/stop)
     * @param id the paper ID
     * @param status the new status
     * @return the operation result
     */
    @PostMapping("/{id}/status")  // Handle POST requests
    @Operation(summary = "Update the paper status", description = "Modify the paper status: publish the paper for students to take, or stop the paper to prevent taking it")  // API description
    public Result<Void> updatePaperStatus(
            @Parameter(description = "Paper ID") @PathVariable Integer id,
            @Parameter(description = "The new status, possible values: PUBLISHED/STOPPED") @RequestParam String status) {
        LambdaUpdateWrapper<Paper> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Paper::getId, id);
        updateWrapper.set(Paper::getStatus, status);
        paperService.update(updateWrapper);
        log.info("Update paper status - ID: {}, new status: {}", id, status);
        return Result.success(null, "Status updated successfully");
    }

    /**
     * Delete a paper
     * @param id the paper ID
     * @return the operation result
     */
    @DeleteMapping("/{id}")  // Handle DELETE requests
    @Operation(summary = "Delete a paper", description = "Delete the specified paper. Note: published papers cannot be deleted")  // API description
    public Result<Void> deletePaper(@Parameter(description = "Paper ID") @PathVariable Integer id) {
        // Check whether the paper exists  // Verify the paper's existence
        paperService.removePaper(id);
        log.info("Delete paper - ID: {}", id);
        return Result.success(null, "Paper deleted successfully");
    }
}
