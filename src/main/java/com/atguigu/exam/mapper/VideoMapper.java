package com.atguigu.exam.mapper;

import com.atguigu.exam.entity.Video;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

/**
 * Video information Mapper interface
 * Provides complex video-related data access operations
 */
@Mapper
public interface VideoMapper extends BaseMapper<Video> {

    /**
     * Paginated query of the published video list (including the category name)
     * @param page the pagination object
     * @param categoryId the category ID (optional)
     * @param keyword the search keyword (optional)
     * @return the paginated video result
     */
    @Select("<script>" +
            "SELECT v.*, vc.name as category_name " +
            "FROM videos v " +
            "LEFT JOIN video_categories vc ON v.category_id = vc.id " +
            "WHERE v.status = 1 " +
            "<if test='categoryId != null'> AND v.category_id = #{categoryId} </if>" +
            "<if test='keyword != null and keyword != \"\"'> " +
            "AND (v.title LIKE CONCAT('%', #{keyword}, '%') " +
            "OR v.tags LIKE CONCAT('%', #{keyword}, '%')) " +
            "</if>" +
            "ORDER BY v.created_at DESC" +
            "</script>")
    IPage<Video> getPublishedVideosPage(Page<?> page,
                                       @Param("categoryId") Long categoryId,
                                       @Param("keyword") String keyword);

    /**
     * Admin-side paginated query of the video list (including the category name and reviewing admin info)
     * @param page the pagination object
     * @param status the status filter (optional)
     * @param uploaderType the uploader type filter (optional)
     * @param keyword the search keyword (optional)
     * @return the paginated video result
     */
    @Select("<script>" +
            "SELECT v.*, vc.name as category_name, u.real_name as audit_admin_name " +
            "FROM videos v " +
            "LEFT JOIN video_categories vc ON v.category_id = vc.id " +
            "LEFT JOIN users u ON v.audit_admin_id = u.id " +
            "WHERE 1=1 " +
            "<if test='status != null'> AND v.status = #{status} </if>" +
            "<if test='uploaderType != null'> AND v.uploader_type = #{uploaderType} </if>" +
            "<if test='keyword != null and keyword != \"\"'> " +
            "AND (v.title LIKE CONCAT('%', #{keyword}, '%') " +
            "OR v.uploader_name LIKE CONCAT('%', #{keyword}, '%')) " +
            "</if>" +
            "ORDER BY v.created_at DESC" +
            "</script>")
    IPage<Video> getVideosForAdmin(Page<?> page,
                                  @Param("status") Integer status,
                                  @Param("uploaderType") Integer uploaderType,
                                  @Param("keyword") String keyword);

    /**
     * Get the popular video list (sorted by view count)
     * @param limit the maximum number to return
     * @return the list of popular videos
     */
    @Select("SELECT v.*, vc.name as category_name " +
            "FROM videos v " +
            "LEFT JOIN video_categories vc ON v.category_id = vc.id " +
            "WHERE v.status = 1 " +
            "ORDER BY v.view_count DESC " +
            "LIMIT #{limit}")
    List<Video> getPopularVideos(@Param("limit") Integer limit);

    /**
     * Get the latest video list
     * @param limit the maximum number to return
     * @return the list of latest videos
     */
    @Select("SELECT v.*, vc.name as category_name " +
            "FROM videos v " +
            "LEFT JOIN video_categories vc ON v.category_id = vc.id " +
            "WHERE v.status = 1 " +
            "ORDER BY v.created_at DESC " +
            "LIMIT #{limit}")
    List<Video> getLatestVideos(@Param("limit") Integer limit);

    /**
     * Get video statistics
     * @return the statistics data
     */
    @Select("SELECT " +
            "COUNT(*) as total_count, " +
            "COUNT(CASE WHEN status = 0 THEN 1 END) as pending_count, " +
            "COUNT(CASE WHEN status = 1 THEN 1 END) as published_count, " +
            "COUNT(CASE WHEN status = 2 THEN 1 END) as rejected_count, " +
            "COUNT(CASE WHEN uploader_type = 1 THEN 1 END) as user_upload_count, " +
            "COUNT(CASE WHEN uploader_type = 2 THEN 1 END) as admin_upload_count " +
            "FROM videos")
    Map<String, Object> getVideoStatistics();

    /**
     * Increment the video view count
     * @param videoId the video ID
     * @return the number of updated rows
     */
    @Update("UPDATE videos SET view_count = view_count + 1 WHERE id = #{videoId}")
    int incrementViewCount(@Param("videoId") Long videoId);

    /**
     * Increment the video like count
     * @param videoId the video ID
     * @return the number of updated rows
     */
    @Update("UPDATE videos SET like_count = like_count + 1 WHERE id = #{videoId}")
    int incrementLikeCount(@Param("videoId") Long videoId);

    /**
     * Decrement the video like count
     * @param videoId the video ID
     * @return the number of updated rows
     */
    @Update("UPDATE videos SET like_count = like_count - 1 WHERE id = #{videoId} AND like_count > 0")
    int decrementLikeCount(@Param("videoId") Long videoId);
}
