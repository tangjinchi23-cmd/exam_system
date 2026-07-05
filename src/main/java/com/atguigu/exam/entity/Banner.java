package com.atguigu.exam.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Banner entity - home page carousel banner display information
 */
@Data
@TableName("banners")
@Schema(description = "Banner information")
public class Banner extends BaseEntity{

    @Schema(description = "Banner title",
            example = "Introduction to the Smart Exam System")
    private String title; // Banner title

    @Schema(description = "Banner description content",
            example = "An AI-powered smart exam platform supporting online exams, smart paper composition, and more")
    private String description; // Banner description

    @Schema(description = "Banner image URL",
            example = "https://example.com/images/banner1.jpg")
    private String imageUrl; // Image URL

    @Schema(description = "Click-through link, optional",
            example = "https://example.com/about")
    private String linkUrl; // Redirect link

    @Schema(description = "Sort order; the smaller the number, the higher it ranks",
            example = "1")
    private Integer sortOrder; // Sort order

    @Schema(description = "Whether display is enabled",
            example = "true")
    private Boolean isActive; // Whether enabled

}
