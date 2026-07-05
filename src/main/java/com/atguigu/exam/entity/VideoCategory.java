package com.atguigu.exam.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Video category entity
 * Supports a hierarchical category structure, used to organize video content
 */
@Data
@TableName("video_categories")
@Schema(description = "Video category information")
public class VideoCategory {

    @Schema(description = "Category ID, unique identifier", example = "1")
    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "Category name", example = "Java Basics")
    private String name;

    @Schema(description = "Category description", example = "Explanation of the basics of the Java programming language")
    private String description;

    @Schema(description = "Parent category ID; 0 for a top-level category", example = "0")
    private Long parentId;

    @Schema(description = "Sort weight; the smaller the number, the higher it ranks", example = "1")
    private Integer sortOrder;

    @Schema(description = "Status: 1 - enabled, 0 - disabled", example = "1")
    private Integer status;

    @Schema(description = "Creation time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    @Schema(description = "Update time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;

    // ========== Non-database fields ==========

    @Schema(description = "The list of child categories, used to build the category tree structure")
    @TableField(exist = false)
    private List<VideoCategory> children;

    @Schema(description = "The number of videos under this category", example = "15")
    @TableField(exist = false)
    private Long videoCount;

    @Schema(description = "Parent category name", example = "Programming Technology")
    @TableField(exist = false)
    private String parentName;
}
