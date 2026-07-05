package com.atguigu.exam.service;

import com.atguigu.exam.entity.VideoCategory;

import java.util.List;

/**
 * Video category Service interface
 * Provides the business logic operations for video category management
 */
public interface VideoCategoryService {

    /**
     * Get the category tree (including video count statistics)
     * @return the category tree list
     */
    List<VideoCategory> getCategoryTree();

    /**
     * Get the list of all categories
     * @return the category list
     */
    List<VideoCategory> getAllCategories();

    /**
     * Get the enabled top-level categories
     * @return the list of top-level categories
     */
    List<VideoCategory> getTopCategories();

    /**
     * Get child categories by parent category ID
     * @param parentId the parent category ID
     * @return the list of child categories
     */
    List<VideoCategory> getChildCategories(Long parentId);

    /**
     * Get category details by ID
     * @param id the category ID
     * @return the category information
     */
    VideoCategory getCategoryById(Long id);

    /**
     * Add a category
     * @param category the category information
     */
    void addCategory(VideoCategory category);

    /**
     * Update a category
     * @param category the category information
     */
    void updateCategory(VideoCategory category);

    /**
     * Delete a category
     * @param id the category ID
     */
    void deleteCategory(Long id);
}
