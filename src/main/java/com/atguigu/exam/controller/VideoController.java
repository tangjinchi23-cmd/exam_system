package com.atguigu.exam.controller;

import com.atguigu.exam.common.Result;
import com.atguigu.exam.entity.Video;
import com.atguigu.exam.service.VideoService;
import com.baomidou.mybatisplus.core.metadata.IPage;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

/**
 * User-side video controller
 * Handles user-side video browsing, viewing, liking, submission, and more
 */
@RestController
@RequestMapping("/api/videos")
@Tag(name = "Video Management (User Side)", description = "User-side video-related operations, including video browsing, viewing, liking, submission, and more")
public class VideoController {

    @Autowired
    private VideoService videoService;

    /**
     * Paginated retrieval of the published video list
     * @param page the page number, default 1
     * @param size the page size, default 10
     * @param categoryId the category ID (optional)
     * @param keyword the search keyword (optional)
     * @param request the HTTP request object
     * @return the paginated video data
     */
    @GetMapping
    @Operation(summary = "Get the video list", description = "Paginated retrieval of the published video list, supporting filtering by category and keyword")
    public Result<IPage<Video>> getVideos(
            @Parameter(description = "The page number, default 1") @RequestParam(defaultValue = "1") Integer page,
            @Parameter(description = "The page size, default 10") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "Category ID") @RequestParam(required = false) Long categoryId,
            @Parameter(description = "Search keyword") @RequestParam(required = false) String keyword,
            HttpServletRequest request) {
        IPage<Video> result = videoService.getPublishedVideos(page, size, categoryId, keyword, request);
        return Result.success(result);
    }

    /**
     * Get video details
     * @param id the video ID
     * @param request the HTTP request object
     * @return the video details
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get video details", description = "Get the detailed information by video ID, including the user's like status")
    public Result<Video> getVideoDetail(
            @Parameter(description = "Video ID") @PathVariable Long id,
            HttpServletRequest request) {
        Video video = videoService.getVideoDetail(id, request);
        return Result.success(video);
    }

    /**
     * Get the popular video list
     * @param limit the maximum number, default 10
     * @return the list of popular videos
     */
    @GetMapping("/popular")
    @Operation(summary = "Get popular videos", description = "Get the list of popular videos by view count")
    public Result<List<Video>> getPopularVideos(
            @Parameter(description = "The maximum number, default 10") @RequestParam(defaultValue = "10") Integer limit) {
        List<Video> videos = videoService.getPopularVideos(limit);
        return Result.success(videos);
    }

    /**
     * Get the latest video list
     * @param limit the maximum number, default 10
     * @return the list of latest videos
     */
    @GetMapping("/latest")
    @Operation(summary = "Get the latest videos", description = "Get the list of latest videos by publish time")
    public Result<List<Video>> getLatestVideos(
            @Parameter(description = "The maximum number, default 10") @RequestParam(defaultValue = "10") Integer limit) {
        List<Video> videos = videoService.getLatestVideos(limit);
        return Result.success(videos);
    }

    /**
     * Record a video view
     * @param videoId the video ID
     * @param viewDuration the view duration (seconds)
     * @param request the HTTP request object
     * @return the operation result
     */
    @PostMapping("/{videoId}/view")
    @Operation(summary = "Record a video view", description = "Record the user's video viewing behavior and duration")
    public Result<Void> recordVideoView(
            @Parameter(description = "Video ID") @PathVariable Long videoId,
            @Parameter(description = "View duration (seconds)") @RequestParam Integer viewDuration,
            HttpServletRequest request) {
        videoService.recordVideoView(videoId, viewDuration, request);
        return Result.success(null);
    }

    /**
     * Toggle the video like status
     * @param videoId the video ID
     * @param request the HTTP request object
     * @return the like status
     */
    @PostMapping("/{videoId}/like")
    @Operation(summary = "Toggle the like status", description = "Toggle the user's like status for a video and return the current status")
    public Result<Map<String, Object>> toggleVideoLike(
            @Parameter(description = "Video ID") @PathVariable Long videoId,
            HttpServletRequest request) {
        boolean isLiked = videoService.toggleVideoLike(videoId, request);
        return Result.success(Map.of(
            "isLiked", isLiked,
            "message", isLiked ? "Liked successfully" : "Like removed successfully"
        ));
    }

    /**
     * User submits a video
     * @param title the video title
     * @param description the video description
     * @param categoryId the category ID
     * @param tags the tags
     * @param uploaderName the uploader name
     * @param duration the video duration (seconds)
     * @param videoFile the video file
     * @param coverFile the cover file (optional)
     * @return the submission result
     */
    @PostMapping("/submit")
    @Operation(summary = "User submits a video", description = "The user uploads a video for submission; it must wait for review")
    public Result<Map<String, Object>> submitVideo(
            @Parameter(description = "Video title") @RequestParam String title,
            @Parameter(description = "Video description") @RequestParam(required = false) String description,
            @Parameter(description = "Category ID") @RequestParam Long categoryId,
            @Parameter(description = "Tags") @RequestParam(required = false) String tags,
            @Parameter(description = "Uploader name") @RequestParam String uploaderName,
            @Parameter(description = "Video duration (seconds)") @RequestParam Integer duration,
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

        Map<String, Object> result = videoService.submitVideo(video, videoFile, coverFile);
        return Result.success(result);
    }
}
