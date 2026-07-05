package com.atguigu.exam.mapper;


import com.atguigu.exam.entity.VideoCategory;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Result;

import java.util.List;
import java.util.Map;

/**
 * Video category Mapper interface
 * Provides video-category-related data access operations
 */
@Mapper
public interface VideoCategoryMapper extends BaseMapper<VideoCategory> {

    /**
     * Get the video count statistics for each category
     * @return the result list containing category IDs and video counts
     */
    @Select("SELECT category_id, COUNT(*) as video_count FROM videos WHERE status = 1 GROUP BY category_id")
    @Results({
        @Result(property = "categoryId", column = "category_id"),
        @Result(property = "videoCount", column = "video_count")
    })
    List<Map<String, Object>> getCategoryVideoCount();
    
    /**
     * Get all enabled top-level categories
     * @return the list of top-level categories
     */
    @Select("SELECT * FROM video_categories WHERE parent_id = 0 AND status = 1 ORDER BY sort_order ASC")
    List<VideoCategory> getTopCategories();

    /**
     * Get child categories by parent category ID
     * @param parentId the parent category ID
     * @return the list of child categories
     */
    @Select("SELECT * FROM video_categories WHERE parent_id = #{parentId} AND status = 1 ORDER BY sort_order ASC")
    List<VideoCategory> getChildCategories(Long parentId);
} 