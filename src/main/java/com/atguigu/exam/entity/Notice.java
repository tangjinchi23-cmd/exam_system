package com.atguigu.exam.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Notice entity - system announcement information
 */
@Data
@TableName("notices")
@Schema(description = "System notice information")
public class Notice extends BaseEntity {


    @Schema(description = "Notice title",
            example = "System Maintenance Notice")
    private String title; // Notice title

    @Schema(description = "The detailed content of the notice",
            example = "The system will undergo maintenance and upgrades tonight from 22:00 to 24:00, during which it will be inaccessible. Please schedule your exams accordingly...")
    private String content; // Notice content

    @Schema(description = "Notice type",
            example = "SYSTEM",
            allowableValues = {"SYSTEM", "FEATURE", "NOTICE"})
    private String type; // Notice type: SYSTEM, FEATURE (new feature), NOTICE

    @Schema(description = "Priority level",
            example = "1",
            allowableValues = {"0", "1", "2"})
    private Integer priority; // Priority: 0 - normal, 1 - important, 2 - urgent

    @Schema(description = "Whether display is enabled",
            example = "true")
    private Boolean isActive; // Whether enabled

}
