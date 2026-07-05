package com.atguigu.exam.controller;

import com.atguigu.exam.common.Result;
import com.atguigu.exam.entity.Notice;
import com.atguigu.exam.service.NoticeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Notice controller - handles HTTP requests related to system announcement management
 * Includes CRUD of notices, status management, front-end display, and more
 */
@RestController  // REST controller, returns JSON data
@RequestMapping("/api/notices")  // Notice API path prefix
@CrossOrigin  // Allow cross-origin access
@Tag(name = "Notice Management", description = "System-announcement-related operations, including publishing, editing, deleting, and status management")  // Swagger API group
public class NoticeController {

    /**
     * Inject the notice business service
     */
    @Autowired
    private NoticeService noticeService;

    /**
     * Get the enabled notices (used by the front-end home page)
     * @return the notice list
     */
    @GetMapping("/active")  // Handle GET requests
    @Operation(summary = "Get the enabled notices", description = "Get the list of notices whose status is enabled, for display on the front-end home page")  // API description
    public Result<List<Notice>> getActiveNotices() {
        return noticeService.getActiveNotices();
    }

    /**
     * Get the latest few notices (used by the front-end home page)
     * @param limit the maximum number, default 5
     * @return the notice list
     */
    @GetMapping("/latest")  // Handle GET requests
    @Operation(summary = "Get the latest notices", description = "Get the list of the most recently published notices, used for home page recommendation display")  // API description
    public Result<List<Notice>> getLatestNotices(
            @Parameter(description = "The maximum number to return", example = "5") @RequestParam(defaultValue = "5") int limit) {
        return noticeService.getLatestNotices(limit);
    }

    /**
     * Get all notices (used by the admin backend)
     * @return the notice list
     */
    @GetMapping("/list")  // Handle GET requests
    @Operation(summary = "Get all notices", description = "Get the list of all notices, including enabled and disabled ones, for the admin backend")  // API description
    public Result<List<Notice>> getAllNotices() {
        return noticeService.getAllNotices();
    }

    /**
     * Get a notice by ID
     * @param id the notice ID
     * @return the notice details
     */
    @GetMapping("/{id}")  // Handle GET requests
    @Operation(summary = "Get a notice by ID", description = "Get the detailed information of a single notice by notice ID")  // API description
    public Result<Notice> getNoticeById(
            @Parameter(description = "Notice ID") @PathVariable Long id) {
        Notice notice = noticeService.getById(id);
        if (notice != null) {
            return Result.success(notice);
        } else {
            return Result.error("The notice does not exist");
        }
    }

    /**
     * Add a notice
     * @param notice the notice object
     * @return the operation result
     */
    @PostMapping("/add")  // Handle POST requests
    @Operation(summary = "Publish a new notice", description = "Create and publish a new system announcement")  // API description
    public Result<String> addNotice(@RequestBody Notice notice) {
        return noticeService.addNotice(notice);
    }

    /**
     * Update a notice
     * @param notice the notice object
     * @return the operation result
     */
    @PutMapping("/update")  // Handle PUT requests
    @Operation(summary = "Update notice information", description = "Modify the content, title, type, and other information of a notice")  // API description
    public Result<String> updateNotice(@RequestBody Notice notice) {
        return noticeService.updateNotice(notice);
    }

    /**
     * Delete a notice
     * @param id the notice ID
     * @return the operation result
     */
    @DeleteMapping("/delete/{id}")  // Handle DELETE requests
    @Operation(summary = "Delete a notice", description = "Delete the specified notice by ID")  // API description
    public Result<String> deleteNotice(
            @Parameter(description = "Notice ID") @PathVariable Long id) {
        return noticeService.deleteNotice(id);
    }

    /**
     * Enable/disable a notice
     * @param id the notice ID
     * @param isActive whether to enable it
     * @return the operation result
     */
    @PutMapping("/toggle/{id}")  // Handle PUT requests
    @Operation(summary = "Toggle the notice status", description = "Enable or disable the specified notice; once disabled it will not be shown on the front end")  // API description
    public Result<String> toggleNoticeStatus(
            @Parameter(description = "Notice ID") @PathVariable Long id,
            @Parameter(description = "Whether to enable it; true to enable, false to disable") @RequestParam Boolean isActive) {
        return noticeService.toggleNoticeStatus(id, isActive);
    }
}
