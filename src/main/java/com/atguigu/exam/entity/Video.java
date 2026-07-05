package com.atguigu.exam.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Video information entity
 * Manages the basic information, upload information, review status, and statistics of a video
 */
@Data
@TableName("videos")
@Schema(description = "Video information")
public class Video {

    @Schema(description = "Video ID, unique identifier", example = "1")
    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "Video title", example = "Introduction to Java Basic Syntax")
    private String title;

    @Schema(description = "Video description", example = "Learn the Java programming language from scratch and master basic syntax and programming concepts")
    private String description;

    @Schema(description = "Category ID", example = "11")
    private Long categoryId;

    @Schema(description = "Video file URL", example = "http://localhost:9000/videos/original/java-basic-syntax.mp4")
    private String fileUrl;

    @Schema(description = "Cover image URL", example = "http://localhost:9000/videos/covers/java-basic-syntax.jpg")
    private String coverUrl;

    @Schema(description = "Video duration (seconds)", example = "1800")
    private Integer duration;

    @Schema(description = "File size (bytes)", example = "104857600")
    private Long fileSize;

    @Schema(description = "Uploader name", example = "Technical Instructor")
    private String uploaderName;

    @Schema(description = "Uploader type: 1 - user submission, 2 - admin upload", example = "2")
    private Integer uploaderType;

    @Schema(description = "Uploading user ID (for user submissions)", example = "123")
    private Long userId;

    @Schema(description = "Admin ID (for admin uploads)", example = "1")
    private Long adminId;

    @Schema(description = "Status: 0 - pending review, 1 - published, 2 - rejected, 3 - taken offline", example = "1")
    private Integer status;

    @Schema(description = "Reviewing admin ID", example = "1")
    private Long auditAdminId;

    @Schema(description = "Review time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime auditTime;

    @Schema(description = "Review reason (when rejected)", example = "Content does not comply with platform guidelines")
    private String auditReason;

    @Schema(description = "View count", example = "156")
    private Long viewCount;

    @Schema(description = "Like count", example = "23")
    private Long likeCount;

    @Schema(description = "Tags, comma-separated", example = "Java,basics,syntax,introduction")
    private String tags;

    @Schema(description = "Creation time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    @Schema(description = "Update time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;

    // ========== Non-database fields ==========

    @Schema(description = "Category name", example = "Java Basics")
    @TableField(exist = false)
    private String categoryName;

    @Schema(description = "Uploader type text", example = "Admin upload")
    @TableField(exist = false)
    private String uploaderTypeText;

    @Schema(description = "Status text", example = "Published")
    @TableField(exist = false)
    private String statusText;

    @Schema(description = "Reviewing admin name", example = "Administrator")
    @TableField(exist = false)
    private String auditAdminName;

    @Schema(description = "Formatted video duration text", example = "30:00")
    @TableField(exist = false)
    private String durationText;

    @Schema(description = "Formatted file size text", example = "100MB")
    @TableField(exist = false)
    private String fileSizeText;

    @Schema(description = "Whether the current user has liked it", example = "true")
    @TableField(exist = false)
    private Boolean isLiked;

    // ========== Constant definitions ==========

    // Uploader type
    public static final int UPLOADER_TYPE_USER = 1; // User submission
    public static final int UPLOADER_TYPE_ADMIN = 2; // Admin upload

    // Video status
    public static final int STATUS_PENDING = 0; // Pending review
    public static final int STATUS_PUBLISHED = 1; // Published
    public static final int STATUS_REJECTED = 2; // Rejected
    public static final int STATUS_OFFLINE = 3; // Taken offline
}
