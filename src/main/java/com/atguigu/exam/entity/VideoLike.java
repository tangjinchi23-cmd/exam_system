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
 * Video like entity
 * Records a user's like action on a video; anonymous likes are based on IP
 */
@Data
@TableName("video_likes")
@Schema(description = "Video like record")
public class VideoLike {

    @Schema(description = "Like ID, unique identifier", example = "1")
    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "Video ID", example = "1")
    private Long videoId;

    @Schema(description = "User IP address (anonymous like)", example = "192.168.1.100")
    private String userIp;

    @Schema(description = "User agent information", example = "Mozilla/5.0 (Windows NT 10.0; Win64; x64)")
    private String userAgent;

    @Schema(description = "Like time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    // ========== Non-database fields ==========

    @Schema(description = "Video title", example = "Introduction to Java Basic Syntax")
    @TableField(exist = false)
    private String videoTitle;
}
