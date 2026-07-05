package com.atguigu.exam.service;

import com.atguigu.exam.entity.Video;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

/**
 * Video Service interface
 * Provides the complete business logic operations for video management
 */
public interface VideoService {

    // ========== User-side interface ==========

    /**
     * Paginated retrieval of the published video list
     * @param page the page number
     * @param size the page size
     * @param categoryId the category ID (optional)
     * @param keyword the search keyword (optional)
     * @param request the HTTP request (used to get the user's IP)
     * @return the paginated video result
     */
    IPage<Video> getPublishedVideos(Integer page, Integer size, Long categoryId, String keyword, HttpServletRequest request);

    /**
     * Get video details (including the user's like status)
     * @param id the video ID
     * @param request the HTTP request (used to get the user's IP)
     * @return the video details
     */
    Video getVideoDetail(Long id, HttpServletRequest request);

    /**
     * Get the popular video list
     * @param limit the maximum number to return
     * @return the list of popular videos
     */
    List<Video> getPopularVideos(Integer limit);

    /**
     * Get the latest video list
     * @param limit the maximum number to return
     * @return the list of latest videos
     */
    List<Video> getLatestVideos(Integer limit);

    /**
     * Record a video view
     * @param videoId the video ID
     * @param viewDuration the view duration (seconds)
     * @param request the HTTP request (used to get the user's IP)
     */
    void recordVideoView(Long videoId, Integer viewDuration, HttpServletRequest request);

    /**
     * Toggle the video like status
     * @param videoId the video ID
     * @param request the HTTP request (used to get the user's IP)
     * @return the like status: true - liked, false - like removed
     */
    boolean toggleVideoLike(Long videoId, HttpServletRequest request);

    /**
     * User submits a video
     * @param video the basic video information
     * @param videoFile the video file
     * @param coverFile the cover file (optional)
     * @return the upload result
     */
    Map<String, Object> submitVideo(Video video, MultipartFile videoFile, MultipartFile coverFile);

    // ========== Admin-side interface ==========

    /**
     * Admin-side paginated retrieval of the video list
     * @param page the page number
     * @param size the page size
     * @param status the status filter (optional)
     * @param uploaderType the uploader type filter (optional)
     * @param keyword the search keyword (optional)
     * @return the paginated video result
     */
    IPage<Video> getVideosForAdmin(Integer page, Integer size, Integer status, Integer uploaderType, String keyword);

    /**
     * Admin uploads a video
     * @param video the basic video information
     * @param videoFile the video file
     * @param coverFile the cover file (optional)
     * @param adminId the admin ID
     * @return the upload result
     */
    Map<String, Object> uploadVideoByAdmin(Video video, MultipartFile videoFile, MultipartFile coverFile, Long adminId);

    /**
     * Review a video
     * @param videoId the video ID
     * @param status the review status (1 - approved, 2 - rejected)
     * @param reason the review reason (required when rejecting)
     * @param adminId the reviewing admin ID
     */
    void auditVideo(Long videoId, Integer status, String reason, Long adminId);

    /**
     * Take a video offline
     * @param videoId the video ID
     * @param adminId the admin ID
     */
    void offlineVideo(Long videoId, Long adminId);

    /**
     * Delete a video
     * @param videoId the video ID
     */
    void deleteVideo(Long videoId);

    /**
     * Get video statistics
     * @return the statistics data
     */
    Map<String, Object> getVideoStatistics();

    /**
     * Get detailed video statistics (views, likes, etc.)
     * @param videoId the video ID
     * @param days the number of days to count
     * @return the detailed statistics data
     */
    Map<String, Object> getVideoDetailStats(Long videoId, Integer days);
}
