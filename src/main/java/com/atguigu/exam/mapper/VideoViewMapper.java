package com.atguigu.exam.mapper;

import com.atguigu.exam.entity.VideoView;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * Video view record Mapper interface
 * Provides data access operations related to video view statistics
 */
@Mapper
public interface VideoViewMapper extends BaseMapper<VideoView> {

    /**
     * Get the total number of views for a video
     * @param videoId the video ID
     * @return the total number of views
     */
    @Select("SELECT COUNT(*) FROM video_views WHERE video_id = #{videoId}")
    Long getViewCountByVideoId(@Param("videoId") Long videoId);

    /**
     * Get the average view duration for a video
     * @param videoId the video ID
     * @return the average view duration (seconds)
     */
    @Select("SELECT AVG(view_duration) FROM video_views WHERE video_id = #{videoId} AND view_duration > 0")
    Double getAverageViewDuration(@Param("videoId") Long videoId);

    /**
     * Get view statistics (grouped by date)
     * @param videoId the video ID
     * @param days the number of days to count
     * @return the view statistics list
     */
    @Select("SELECT DATE(created_at) as view_date, COUNT(*) as view_count " +
            "FROM video_views " +
            "WHERE video_id = #{videoId} AND created_at >= DATE_SUB(NOW(), INTERVAL #{days} DAY) " +
            "GROUP BY DATE(created_at) " +
            "ORDER BY view_date DESC")
    List<Map<String, Object>> getViewStatsByDate(@Param("videoId") Long videoId, @Param("days") Integer days);
}
