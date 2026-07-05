package com.atguigu.exam.mapper;


import com.atguigu.exam.entity.VideoLike;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Param;

/**
 * Video like Mapper interface
 * Provides video-like-related data access operations
 */
@Mapper
public interface VideoLikeMapper extends BaseMapper<VideoLike> {

    /**
     * Check whether the user has already liked this video (based on IP)
     * @param videoId the video ID
     * @param userIp the user IP
     * @return whether it has been liked
     */
    @Select("SELECT COUNT(*) > 0 FROM video_likes WHERE video_id = #{videoId} AND user_ip = #{userIp}")
    boolean isLikedByIp(@Param("videoId") Long videoId, @Param("userIp") String userIp);

    /**
     * Get the total number of likes for a video
     * @param videoId the video ID
     * @return the total number of likes
     */
    @Select("SELECT COUNT(*) FROM video_likes WHERE video_id = #{videoId}")
    Long getLikeCountByVideoId(@Param("videoId") Long videoId);
} 