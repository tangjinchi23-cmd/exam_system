package com.atguigu.exam.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * Question category entity
 */
@Data
@TableName("categories")
@Schema(description = "Question category information")
public class Category extends BaseEntity {

    @Schema(description = "Category name",
            example = "Java Basics")
    private String name;  // Category name

    @Schema(description = "Parent category ID; top-level categories have 0",
            example = "0")
    private Long parentId;  // Parent category ID; top-level categories have 0

    @Schema(description = "Sort order number; the smaller the number, the higher it ranks",
            example = "1")
    private Integer sort;  // Sort field

    @Schema(description = "The list of child categories, used to build the category tree structure")
    @TableField(exist = false)
    private List<Category> children;  // Child category list, not mapped to the database

    @Schema(description = "The number of questions under this category",
            example = "25")
    @TableField(exist = false)
    private Long count;  // Question count, not mapped to the database
}
