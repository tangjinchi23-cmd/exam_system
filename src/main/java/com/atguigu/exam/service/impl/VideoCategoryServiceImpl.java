package com.atguigu.exam.service.impl;

import com.atguigu.exam.entity.Video;
import com.atguigu.exam.entity.VideoCategory;
import com.atguigu.exam.mapper.VideoCategoryMapper;
import com.atguigu.exam.mapper.VideoMapper;
import com.atguigu.exam.service.VideoCategoryService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Video category Service implementation class
 * Provides the business logic implementation for video category management
 */
@Service
public class VideoCategoryServiceImpl implements VideoCategoryService {

    @Autowired
    private VideoCategoryMapper videoCategoryMapper;

    @Autowired
    private VideoMapper videoMapper;

    @Override
    public List<VideoCategory> getCategoryTree() {
        // Get all enabled categories
        List<VideoCategory> allCategories = videoCategoryMapper.selectList(
            new LambdaQueryWrapper<VideoCategory>()
                .eq(VideoCategory::getStatus, 1)
                .orderByAsc(VideoCategory::getSortOrder)
        );

        // Get and fill in the video count for each category
        fillVideoCount(allCategories);

        // Build the tree structure
        return buildTree(allCategories);
    }

    @Override
    public List<VideoCategory> getAllCategories() {
        // Get all categories
        List<VideoCategory> categories = videoCategoryMapper.selectList(
            new LambdaQueryWrapper<VideoCategory>()
                .orderByAsc(VideoCategory::getSortOrder)
        );

        // Get and fill in the video count for each category
        fillVideoCount(categories);

        return categories;
    }

    @Override
    public List<VideoCategory> getTopCategories() {
        return videoCategoryMapper.getTopCategories();
    }

    @Override
    public List<VideoCategory> getChildCategories(Long parentId) {
        return videoCategoryMapper.getChildCategories(parentId);
    }

    @Override
    public VideoCategory getCategoryById(Long id) {
        VideoCategory category = videoCategoryMapper.selectById(id);
        if (category != null) {
            // Get the video count
            Long videoCount = videoMapper.selectCount(
                new LambdaQueryWrapper<Video>()
                    .eq(Video::getCategoryId, id)
                    .eq(Video::getStatus, Video.STATUS_PUBLISHED)
            );
            category.setVideoCount(videoCount);

            // If there is a parent category, get the parent category name
            if (category.getParentId() != null && category.getParentId() > 0) {
                VideoCategory parentCategory = videoCategoryMapper.selectById(category.getParentId());
                if (parentCategory != null) {
                    category.setParentName(parentCategory.getName());
                }
            }
        }
        return category;
    }

    @Override
    public void addCategory(VideoCategory category) {
        // Validate whether the parent category exists
        if (category.getParentId() != null && category.getParentId() > 0) {
            VideoCategory parentCategory = videoCategoryMapper.selectById(category.getParentId());
            if (parentCategory == null) {
                throw new RuntimeException("The parent category does not exist");
            }
            if (parentCategory.getStatus() == 0) {
                throw new RuntimeException("The parent category has been disabled");
            }
        }

        // Check whether a category with the same name exists at the same level
        Long count = videoCategoryMapper.selectCount(
            new LambdaQueryWrapper<VideoCategory>()
                .eq(VideoCategory::getName, category.getName())
                .eq(VideoCategory::getParentId, category.getParentId() == null ? 0 : category.getParentId())
        );
        if (count > 0) {
            throw new RuntimeException("A category with the same name already exists at the same level");
        }

        // Set default values
        if (category.getParentId() == null) {
            category.setParentId(0L);
        }
        if (category.getSortOrder() == null) {
            category.setSortOrder(0);
        }
        if (category.getStatus() == null) {
            category.setStatus(1);
        }

        videoCategoryMapper.insert(category);
    }

    @Override
    public void updateCategory(VideoCategory category) {
        VideoCategory existingCategory = videoCategoryMapper.selectById(category.getId());
        if (existingCategory == null) {
            throw new RuntimeException("The category does not exist");
        }

        // Validate the parent category
        if (category.getParentId() != null && category.getParentId() > 0) {
            // Cannot set itself as its own parent category
            if (category.getParentId().equals(category.getId())) {
                throw new RuntimeException("Cannot set itself as its own parent category");
            }

            // Validate whether the parent category exists
            VideoCategory parentCategory = videoCategoryMapper.selectById(category.getParentId());
            if (parentCategory == null) {
                throw new RuntimeException("The parent category does not exist");
            }
        }

        // Check whether a category with the same name exists at the same level
        Long count = videoCategoryMapper.selectCount(
            new LambdaQueryWrapper<VideoCategory>()
                .eq(VideoCategory::getName, category.getName())
                .eq(VideoCategory::getParentId, category.getParentId() == null ? 0 : category.getParentId())
                .ne(VideoCategory::getId, category.getId())
        );
        if (count > 0) {
            throw new RuntimeException("A category with the same name already exists at the same level");
        }

        videoCategoryMapper.updateById(category);
    }

    @Override
    public void deleteCategory(Long id) {
        VideoCategory category = videoCategoryMapper.selectById(id);
        if (category == null) {
            throw new RuntimeException("The category does not exist");
        }

        // Check whether there are child categories
        Long childCount = videoCategoryMapper.selectCount(
            new LambdaQueryWrapper<VideoCategory>()
                .eq(VideoCategory::getParentId, id)
        );
        if (childCount > 0) {
            throw new RuntimeException("This category has child categories and cannot be deleted");
        }

        // Check whether there are videos
        Long videoCount = videoMapper.selectCount(
            new LambdaQueryWrapper<Video>()
                .eq(Video::getCategoryId, id)
        );
        if (videoCount > 0) {
            throw new RuntimeException("This category has videos and cannot be deleted");
        }

        videoCategoryMapper.deleteById(id);
    }

    /**
     * Fill in the video count for the categories
     */
    private void fillVideoCount(List<VideoCategory> categories) {
        // Get the video count for each category
        List<Map<String, Object>> videoCountList = videoCategoryMapper.getCategoryVideoCount();

        // Convert the result into a Map<Long, Long> format
        Map<Long, Long> videoCountMap = videoCountList.stream()
            .collect(Collectors.toMap(
                map -> Long.valueOf(map.get("categoryId").toString()),
                map -> Long.valueOf(map.get("videoCount").toString())
            ));

        // Set the video count
        categories.forEach(category ->
            category.setVideoCount(videoCountMap.getOrDefault(category.getId(), 0L))
        );
    }

    /**
     * Build the tree structure
     */
    private List<VideoCategory> buildTree(List<VideoCategory> categories) {
        // Group by parentId
        Map<Long, List<VideoCategory>> childrenMap = categories.stream()
            .collect(Collectors.groupingBy(VideoCategory::getParentId));

        // Set the children property and aggregate the video count from bottom to top
        categories.forEach(category -> {
            List<VideoCategory> children = childrenMap.getOrDefault(category.getId(), new ArrayList<>());
            category.setChildren(children);

            // Aggregate the child categories' video counts into the parent category
            long childrenCount = children.stream()
                .mapToLong(c -> c.getVideoCount() != null ? c.getVideoCount() : 0L)
                .sum();
            long selfCount = category.getVideoCount() != null ? category.getVideoCount() : 0L;
            category.setVideoCount(selfCount + childrenCount);
        });

        // Return the top-level categories (parentId = 0)
        return categories.stream()
            .filter(c -> c.getParentId() == 0)
            .collect(Collectors.toList());
    }
}
