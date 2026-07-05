package com.atguigu.exam.service;

import com.atguigu.exam.common.Result;
import com.atguigu.exam.entity.Notice;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * Notice service interface
 */
public interface NoticeService extends IService<Notice> {
    /**
     * Get all enabled notices
     * @return the notice list
     */
    Result<List<Notice>> getActiveNotices();

    /**
     * Get the latest few notices
     * @param limit the maximum number to return
     * @return the notice list
     */
    Result<List<Notice>> getLatestNotices(int limit);

    /**
     * Get all notices (used by the admin page)
     * @return the notice list
     */
    Result<List<Notice>> getAllNotices();

    /**
     * Add a notice
     * @param notice the notice object
     * @return the operation result
     */
    Result<String> addNotice(Notice notice);

    /**
     * Update a notice
     * @param notice the notice object
     * @return the operation result
     */
    Result<String> updateNotice(Notice notice);

    /**
     * Delete a notice
     * @param id the notice ID
     * @return the operation result
     */
    Result<String> deleteNotice(Long id);

    /**
     * Enable/disable a notice
     * @param id the notice ID
     * @param isActive whether to enable it
     * @return the operation result
     */
    Result<String> toggleNoticeStatus(Long id, Boolean isActive);

}
