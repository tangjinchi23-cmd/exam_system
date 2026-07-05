package com.atguigu.exam.controller;


import com.atguigu.exam.common.Result;
import com.atguigu.exam.entity.VideoCategory;
import com.atguigu.exam.service.VideoCategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Video category controller
 * Handles HTTP requests related to video category management
 */
@RestController
@RequestMapping("/api/video-categories")
@Tag(name = "Video Category Management", description = "Video-category-related operations, including CRUD of categories, tree structure management, and more")
public class VideoCategoryController {

    @Autowired
    private VideoCategoryService videoCategoryService;

    /**
     * Get the category list (including video counts)
     * @return the category list data
     */
    @GetMapping
    @Operation(summary = "Get the category list", description = "Get the list of all video categories, including the video count under each category")
    public Result<List<VideoCategory>> getCategories() {
        return Result.success(videoCategoryService.getAllCategories());
    }

    /**
     * Get the category tree structure
     * @return the category tree data
     */
    @GetMapping("/tree")
    @Operation(summary = "Get the category tree structure", description = "Get the hierarchical tree structure of video categories, used for front-end components")
    public Result<List<VideoCategory>> getCategoryTree() {
        return Result.success(videoCategoryService.getCategoryTree());
    }

    /**
     * Get the top-level category list
     * @return the list of top-level categories
     */
    @GetMapping("/top")
    @Operation(summary = "Get the top-level categories", description = "Get all enabled top-level categories, used for the navigation menu")
    public Result<List<VideoCategory>> getTopCategories() {
        return Result.success(videoCategoryService.getTopCategories());
    }

    /**
     * Get child categories by parent category ID
     * @param parentId the parent category ID
     * @return the list of child categories
     */
    @GetMapping("/children/{parentId}")
    @Operation(summary = "Get child categories", description = "Get the list of child categories under a parent category by its ID")
    public Result<List<VideoCategory>> getChildCategories(
            @Parameter(description = "Parent category ID") @PathVariable Long parentId) {
        return Result.success(videoCategoryService.getChildCategories(parentId));
    }

    /**
     * Get category details by ID
     * @param id the category ID
     * @return the category details
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get category details", description = "Get the detailed information by category ID, including the video count and parent category name")
    public Result<VideoCategory> getCategoryById(
            @Parameter(description = "Category ID") @PathVariable Long id) {
        return Result.success(videoCategoryService.getCategoryById(id));
    }

    /**
     * Add a category
     * @param category the category object
     * @return the operation result
     */
    @PostMapping
    @Operation(summary = "Add a new category", description = "Create a new video category, supporting a parent category to build a hierarchical structure")
    public Result<Void> addCategory(@RequestBody VideoCategory category) {
        videoCategoryService.addCategory(category);
        return Result.success(null);
    }

    /**
     * Update a category
     * @param category the category object
     * @return the operation result
     */
    @PutMapping
    @Operation(summary = "Update category information", description = "Modify the name, description, sort order, and other information of a category")
    public Result<Void> updateCategory(@RequestBody VideoCategory category) {
        videoCategoryService.updateCategory(category);
        return Result.success(null);
    }

    /**
     * Delete a category
     * @param id the category ID
     * @return the operation result
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a category", description = "Delete the specified video category. Note: before deleting, ensure there are no videos under the category")
    public Result<Void> deleteCategory(
            @Parameter(description = "Category ID") @PathVariable Long id) {
        videoCategoryService.deleteCategory(id);
        return Result.success(null);
    }
}
