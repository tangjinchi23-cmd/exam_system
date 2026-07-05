package com.atguigu.exam.controller;

import com.atguigu.exam.common.Result;
import com.atguigu.exam.entity.Video;
import com.atguigu.exam.service.VideoService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

/**
 * Admin-side video controller
 * Handles admin-related video features
 */
@RestController
@RequestMapping("/api/admin/videos")
@Tag(name = "Video Management (Admin Side)", description = "Admin-side video-related operations, including video management, review, statistics, and more")
public class VideoAdminController {

    @Autowired
    private VideoService videoService;

    /**
     * Admin-side paginated retrieval of the video list
     * @param page the page number, default 1
     * @param size the page size, default 10
     * @param status the status filter (optional)
     * @param uploaderType the uploader type filter (optional)
     * @param keyword the search keyword (optional)
     * @return the paginated video data
     */
    @GetMapping
    @Operation(summary = "Get the video list (admin side)", description = "Admin-side paginated retrieval of the video list, supporting multi-condition filtering")
    public Result<IPage<Video>> getVideosForAdmin(
            @Parameter(description = "The page number, default 1") @RequestParam(defaultValue = "1") Integer page,
            @Parameter(description = "The page size, default 10") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "Status: 0 - pending review, 1 - published, 2 - rejected, 3 - taken offline") @RequestParam(required = false) Integer status,
            @Parameter(description = "Uploader type: 1 - user submission, 2 - admin upload") @RequestParam(required = false) Integer uploaderType,
            @Parameter(description = "Search keyword") @RequestParam(required = false) String keyword) {
        IPage<Video> result = videoService.getVideosForAdmin(page, size, status, uploaderType, keyword);
        return Result.success(result);
    }

    /**
     * Admin uploads a video
     * @param title the video title
     * @param description the video description
     * @param categoryId the category ID
     * @param tags the tags
     * @param uploaderName the uploader name
     * @param duration the video duration (seconds)
     * @param videoFile the video file
     * @param coverFile the cover file (optional)
     * @return the upload result
     */
    @PostMapping("/upload")
    @Operation(summary = "Admin uploads a video", description = "The admin uploads a video directly; it is published without review")
    public Result<Map<String, Object>> uploadVideoByAdmin(
            @Parameter(description = "Video title") @RequestParam String title,
            @Parameter(description = "Video description") @RequestParam(required = false) String description,
            @Parameter(description = "Category ID") @RequestParam Long categoryId,
            @Parameter(description = "Tags") @RequestParam(required = false) String tags,
            @Parameter(description = "Uploader name") @RequestParam String uploaderName,
            @Parameter(description = "Video duration (seconds)") @RequestParam(required = false) Integer duration,
            @Parameter(description = "Video file") @RequestParam MultipartFile videoFile,
            @Parameter(description = "Cover file") @RequestParam(required = false) MultipartFile coverFile) {

        // Build the video object
        Video video = new Video();
        video.setTitle(title);
        video.setDescription(description);
        video.setCategoryId(categoryId);
        video.setTags(tags);
        video.setUploaderName(uploaderName);
        video.setDuration(duration);

        // TODO: get the admin ID from the current logged-in user; a fixed value is used here for now
        Long adminId = 1L;

        Map<String, Object> result = videoService.uploadVideoByAdmin(video, videoFile, coverFile, adminId);
        return Result.success(result);
    }

    /**
     * Review a video
     * @param videoId the video ID
     * @param status the review status (1 - approved, 2 - rejected)
     * @param reason the review reason (required when rejecting)
     * @return the operation result
     */
    @PostMapping("/{videoId}/audit")
    @Operation(summary = "Review a video", description = "The admin reviews a user-submitted video and can approve or reject it")
    public Result<Void> auditVideo(
            @Parameter(description = "Video ID") @PathVariable Long videoId,
            @Parameter(description = "Review status: 1 - approved, 2 - rejected") @RequestParam Integer status,
            @Parameter(description = "Review reason (required when rejecting)") @RequestParam(required = false) String reason) {

        // TODO: get the admin ID from the current logged-in user; a fixed value is used here for now
        Long adminId = 1L;

        videoService.auditVideo(videoId, status, reason, adminId);
        return Result.success(null);
    }

    /**
     * Take a video offline
     * @param videoId the video ID
     * @return the operation result
     */
    @PostMapping("/{videoId}/offline")
    @Operation(summary = "Take a video offline", description = "The admin takes a published video offline")
    public Result<Void> offlineVideo(
            @Parameter(description = "Video ID") @PathVariable Long videoId) {

        // TODO: get the admin ID from the current logged-in user; a fixed value is used here for now
        Long adminId = 1L;

        videoService.offlineVideo(videoId, adminId);
        return Result.success(null);
    }

    /**
     * Delete a video
     * @param videoId the video ID
     * @return the operation result
     */
    @DeleteMapping("/{videoId}")
    @Operation(summary = "Delete a video", description = "The admin deletes a video (a dangerous operation that deletes all related data)")
    public Result<Void> deleteVideo(
            @Parameter(description = "Video ID") @PathVariable Long videoId) {

        videoService.deleteVideo(videoId);
        return Result.success(null);
    }

    /**
     * Get video statistics
     * @return the statistics data
     */
    @GetMapping("/statistics")
    @Operation(summary = "Get video statistics", description = "Get video-related statistics, used for dashboard display")
    public Result<Map<String, Object>> getVideoStatistics() {
        Map<String, Object> statistics = videoService.getVideoStatistics();
        return Result.success(statistics);
    }

    /**
     * Get detailed video statistics
     * @param videoId the video ID
     * @param days the number of days to count, default 30
     * @return the detailed statistics data
     */
    @GetMapping("/{videoId}/stats")
    @Operation(summary = "Get detailed video statistics", description = "Get the detailed statistics of the specified video, including view and like trends")
    public Result<Map<String, Object>> getVideoDetailStats(
            @Parameter(description = "Video ID") @PathVariable Long videoId,
            @Parameter(description = "The number of days to count, default 30") @RequestParam(defaultValue = "30") Integer days) {

        Map<String, Object> stats = videoService.getVideoDetailStats(videoId, days);
        return Result.success(stats);
    }
}
