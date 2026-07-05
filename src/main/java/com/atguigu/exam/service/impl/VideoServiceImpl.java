package com.atguigu.exam.service.impl;

import com.atguigu.exam.entity.Video;
import com.atguigu.exam.entity.VideoCategory;
import com.atguigu.exam.entity.VideoLike;
import com.atguigu.exam.entity.VideoView;
import com.atguigu.exam.mapper.VideoCategoryMapper;
import com.atguigu.exam.mapper.VideoLikeMapper;
import com.atguigu.exam.mapper.VideoMapper;
import com.atguigu.exam.mapper.VideoViewMapper;
import com.atguigu.exam.service.FileUploadService;
import com.atguigu.exam.service.VideoService;
import com.atguigu.exam.utils.IpUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Video Service implementation class
 * Provides the complete business logic implementation for video management
 */
@Service
public class VideoServiceImpl implements VideoService {

    @Autowired
    private VideoMapper videoMapper;

    @Autowired
    private VideoLikeMapper videoLikeMapper;

    @Autowired
    private VideoViewMapper videoViewMapper;

    @Autowired
    private VideoCategoryMapper videoCategoryMapper;

    @Autowired
    private FileUploadService fileUploadService;

    @Override
    public IPage<Video> getPublishedVideos(Integer page, Integer size, Long categoryId, String keyword, HttpServletRequest request) {
        Page<Video> pageObj = new Page<>(page, size);
        IPage<Video> result = videoMapper.getPublishedVideosPage(pageObj, categoryId, keyword);

        // If there is an IP, fill in the like status
        if (request != null) {
            String userIp = IpUtils.getClientIp(request);
            result.getRecords().forEach(video -> {
                boolean isLiked = videoLikeMapper.isLikedByIp(video.getId(), userIp);
                video.setIsLiked(isLiked);
                // Format the duration and file size
                formatVideoInfo(video);
            });
        }

        return result;
    }

    @Override
    public Video getVideoDetail(Long id, HttpServletRequest request) {
        Video video = videoMapper.selectById(id);
        if (video == null) {
            throw new RuntimeException("The video does not exist");
        }

        // Only published videos can have their details viewed
        if (video.getStatus() != Video.STATUS_PUBLISHED) {
            throw new RuntimeException("The video is not published or has been taken offline");
        }

        // Get the category name and assign it
        if (video.getCategoryId() != null) {
            VideoCategory category = videoCategoryMapper.selectById(video.getCategoryId()); // Query the category information
            if (category != null) {
                video.setCategoryName(category.getName()); // Set the category name
            } else {
                video.setCategoryName("Uncategorized"); // Show "Uncategorized" when the category does not exist
            }
        } else {
            video.setCategoryName("Uncategorized"); // Show "Uncategorized" when there is no category ID
        }

        // If there is an IP, fill in the like status
        if (request != null) {
            String userIp = IpUtils.getClientIp(request);
            boolean isLiked = videoLikeMapper.isLikedByIp(id, userIp);
            video.setIsLiked(isLiked);
        }

        // Format the information
        formatVideoInfo(video);

        return video;
    }

    @Override
    public List<Video> getPopularVideos(Integer limit) {
        List<Video> videos = videoMapper.getPopularVideos(limit);
        videos.forEach(this::formatVideoInfo);
        return videos;
    }

    @Override
    public List<Video> getLatestVideos(Integer limit) {
        List<Video> videos = videoMapper.getLatestVideos(limit);
        videos.forEach(this::formatVideoInfo);
        return videos;
    }

    @Override
    @Transactional
    public void recordVideoView(Long videoId, Integer viewDuration, HttpServletRequest request) {
        if (request == null) return;

        String userIp = IpUtils.getClientIp(request);
        String userAgent = request.getHeader("User-Agent");

        // Create a view record
        VideoView videoView = new VideoView();
        videoView.setVideoId(videoId);
        videoView.setUserIp(userIp);
        videoView.setUserAgent(userAgent);
        videoView.setViewDuration(viewDuration);
        videoView.setCreatedAt(LocalDateTime.now());

        videoViewMapper.insert(videoView);

        // Increment the video view count
        videoMapper.incrementViewCount(videoId);
    }

    @Override
    @Transactional
    public boolean toggleVideoLike(Long videoId, HttpServletRequest request) {
        if (request == null) {
            throw new RuntimeException("The request information is empty");
        }

        String userIp = IpUtils.getClientIp(request);
        String userAgent = request.getHeader("User-Agent");

        // Check whether it has already been liked
        boolean isLiked = videoLikeMapper.isLikedByIp(videoId, userIp);

        if (isLiked) {
            // Remove the like
            videoLikeMapper.delete(
                new LambdaQueryWrapper<VideoLike>()
                    .eq(VideoLike::getVideoId, videoId)
                    .eq(VideoLike::getUserIp, userIp)
            );
            // Decrement the like count
            videoMapper.decrementLikeCount(videoId);
            return false;
        } else {
            // Add a like
            VideoLike videoLike = new VideoLike();
            videoLike.setVideoId(videoId);
            videoLike.setUserIp(userIp);
            videoLike.setUserAgent(userAgent);
            videoLike.setCreatedAt(LocalDateTime.now());

            videoLikeMapper.insert(videoLike);
            // Increment the like count
            videoMapper.incrementLikeCount(videoId);
            return true;
        }
    }

    @Override
    @Transactional
    public Map<String, Object> submitVideo(Video video, MultipartFile videoFile, MultipartFile coverFile) {
        Map<String, Object> result = new HashMap<>();

        if (videoFile == null || videoFile.isEmpty()) {
            throw new RuntimeException("The video file cannot be empty");
        }

        try {
            // Upload the video file
            Map<String, Object> videoUploadResult = null; //todo: enable once file upload is implemented!
                    // fileUploadService.uploadFile(videoFile, "videos/original/");
            video.setFileUrl(videoUploadResult.get("url").toString());
            video.setFileSize(videoFile.getSize());

            // Upload the cover file (optional)
            if (coverFile != null && !coverFile.isEmpty()) {
                Map<String, Object> coverUploadResult = null; //todo: enable once file upload is implemented
                        // fileUploadService.uploadFile(coverFile, "videos/covers/");
                video.setCoverUrl(coverUploadResult.get("url").toString());
            }

            // Set the default values for a user submission
            video.setUploaderType(Video.UPLOADER_TYPE_USER);
            video.setStatus(Video.STATUS_PENDING); // Pending review
            video.setViewCount(0L);
            video.setLikeCount(0L);
            video.setCreatedAt(LocalDateTime.now());
            video.setUpdatedAt(LocalDateTime.now());

            // Save the video information
            videoMapper.insert(video);

            result.put("success", true);
            result.put("message", "Video submitted successfully; please wait for review");
            result.put("videoId", video.getId());

        } catch (Exception e) {
            throw new RuntimeException("Video upload failed: " + e.getMessage());
        }

        return result;
    }

    @Override
    public IPage<Video> getVideosForAdmin(Integer page, Integer size, Integer status, Integer uploaderType, String keyword) {
        Page<Video> pageObj = new Page<>(page, size);
        IPage<Video> result = videoMapper.getVideosForAdmin(pageObj, status, uploaderType, keyword);

        // Format the video information
        result.getRecords().forEach(video -> {
            formatVideoInfo(video);
            formatVideoStatus(video);
        });

        return result;
    }

    @Override
    @Transactional
    public Map<String, Object> uploadVideoByAdmin(Video video, MultipartFile videoFile, MultipartFile coverFile, Long adminId) {
        Map<String, Object> result = new HashMap<>();

        if (videoFile == null || videoFile.isEmpty()) {
            throw new RuntimeException("The video file cannot be empty");
        }

        try {
            // Upload the video file todo: enable once the file upload implementation is done!
            Map<String, Object> videoUploadResult = null;
                    //fileUploadService.uploadFile(videoFile, "videos/original/");
            video.setFileUrl(videoUploadResult.get("url").toString());
            video.setFileSize(videoFile.getSize());

            // Upload the cover file (optional)
            if (coverFile != null && !coverFile.isEmpty()) {
                Map<String, Object> coverUploadResult = null;
                       // fileUploadService.uploadFile(coverFile, "videos/covers/");
                video.setCoverUrl(coverUploadResult.get("url").toString());
            }

            // Set the default values for an admin upload
            video.setUploaderType(Video.UPLOADER_TYPE_ADMIN);
            video.setAdminId(adminId);
            video.setStatus(Video.STATUS_PUBLISHED); // Admin uploads are published directly
            video.setAuditAdminId(adminId);
            video.setAuditTime(LocalDateTime.now());
            video.setViewCount(0L);
            video.setLikeCount(0L);
            video.setCreatedAt(LocalDateTime.now());
            video.setUpdatedAt(LocalDateTime.now());

            // Save the video information
            videoMapper.insert(video);

            result.put("success", true);
            result.put("message", "Video uploaded successfully");
            result.put("videoId", video.getId());

        } catch (Exception e) {
            throw new RuntimeException("Video upload failed: " + e.getMessage());
        }

        return result;
    }

    @Override
    @Transactional
    public void auditVideo(Long videoId, Integer status, String reason, Long adminId) {
        Video video = videoMapper.selectById(videoId);
        if (video == null) {
            throw new RuntimeException("The video does not exist");
        }

        if (video.getStatus() != Video.STATUS_PENDING) {
            throw new RuntimeException("Only videos in the pending-review status can be reviewed");
        }

        if (status == Video.STATUS_REJECTED && (reason == null || reason.trim().isEmpty())) {
            throw new RuntimeException("A rejection reason must be provided when rejecting");
        }

        // Update the review information
        video.setStatus(status);
        video.setAuditAdminId(adminId);
        video.setAuditTime(LocalDateTime.now());
        video.setAuditReason(reason);
        video.setUpdatedAt(LocalDateTime.now());

        videoMapper.updateById(video);
    }

    @Override
    @Transactional
    public void offlineVideo(Long videoId, Long adminId) {
        Video video = videoMapper.selectById(videoId);
        if (video == null) {
            throw new RuntimeException("The video does not exist");
        }

        if (video.getStatus() != Video.STATUS_PUBLISHED) {
            throw new RuntimeException("Only published videos can be taken offline");
        }

        video.setStatus(Video.STATUS_OFFLINE);
        video.setAuditAdminId(adminId);
        video.setAuditTime(LocalDateTime.now());
        video.setUpdatedAt(LocalDateTime.now());

        videoMapper.updateById(video);
    }

    @Override
    @Transactional
    public void deleteVideo(Long videoId) {
        Video video = videoMapper.selectById(videoId);
        if (video == null) {
            throw new RuntimeException("The video does not exist");
        }

        // Delete related data
        videoLikeMapper.delete(new LambdaQueryWrapper<VideoLike>().eq(VideoLike::getVideoId, videoId));
        videoViewMapper.delete(new LambdaQueryWrapper<VideoView>().eq(VideoView::getVideoId, videoId));

        // Delete the video record
        videoMapper.deleteById(videoId);

        // TODO: delete the video file and cover file from file storage
    }

    @Override
    public Map<String, Object> getVideoStatistics() {
        return videoMapper.getVideoStatistics();
    }

    @Override
    public Map<String, Object> getVideoDetailStats(Long videoId, Integer days) {
        Map<String, Object> stats = new HashMap<>();

        // Basic statistics
        Long viewCount = videoViewMapper.getViewCountByVideoId(videoId);
        Long likeCount = videoLikeMapper.getLikeCountByVideoId(videoId);
        Double avgDuration = videoViewMapper.getAverageViewDuration(videoId);

        stats.put("viewCount", viewCount);
        stats.put("likeCount", likeCount);
        stats.put("averageViewDuration", avgDuration);

        // Statistics by date
        List<Map<String, Object>> dailyStats = videoViewMapper.getViewStatsByDate(videoId, days);
        stats.put("dailyViewStats", dailyStats);

        return stats;
    }

    /**
     * Format the video information
     */
    private void formatVideoInfo(Video video) {
        // Format the duration
        if (video.getDuration() != null) {
            int minutes = video.getDuration() / 60;
            int seconds = video.getDuration() % 60;
            video.setDurationText(String.format("%02d:%02d", minutes, seconds));
        }

        // Format the file size
        if (video.getFileSize() != null) {
            video.setFileSizeText(formatFileSize(video.getFileSize()));
        }
    }

    /**
     * Format the video status information
     */
    private void formatVideoStatus(Video video) {
        // Uploader type text
        if (video.getUploaderType() == Video.UPLOADER_TYPE_USER) {
            video.setUploaderTypeText("User submission");
        } else if (video.getUploaderType() == Video.UPLOADER_TYPE_ADMIN) {
            video.setUploaderTypeText("Admin upload");
        }

        // Status text
        switch (video.getStatus()) {
            case 0:
                video.setStatusText("Pending review");
                break;
            case 1:
                video.setStatusText("Published");
                break;
            case 2:
                video.setStatusText("Rejected");
                break;
            case 3:
                video.setStatusText("Taken offline");
                break;
            default:
                video.setStatusText("Unknown status");
        }
    }

    /**
     * Format the file size
     */
    private String formatFileSize(Long size) {
        if (size < 1024) {
            return size + "B";
        } else if (size < 1024 * 1024) {
            return String.format("%.1fKB", size / 1024.0);
        } else if (size < 1024 * 1024 * 1024) {
            return String.format("%.1fMB", size / (1024.0 * 1024));
        } else {
            return String.format("%.1fGB", size / (1024.0 * 1024 * 1024));
        }
    }
}
