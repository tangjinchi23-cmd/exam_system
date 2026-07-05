package com.atguigu.exam.service.impl;

import com.atguigu.exam.common.Result;
import com.atguigu.exam.entity.Notice;
import com.atguigu.exam.mapper.NoticeMapper;
import com.atguigu.exam.service.NoticeService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * Notice service implementation class
 */
@Service
public class NoticeServiceImpl extends ServiceImpl<NoticeMapper, Notice> implements NoticeService {

    @Override
    public Result<List<Notice>> getActiveNotices() {
        try {
            List<Notice> notices = baseMapper.selectActiveNotices();
            return Result.success(notices);
        } catch (Exception e) {
            return Result.error("Failed to get notices: " + e.getMessage());
        }
    }

    @Override
    public Result<List<Notice>> getLatestNotices(int limit) {
        try {
            List<Notice> notices = baseMapper.selectLatestNotices(limit);
            return Result.success(notices);
        } catch (Exception e) {
            return Result.error("Failed to get the latest notices: " + e.getMessage());
        }
    }

    @Override
    public Result<List<Notice>> getAllNotices() {
        try {
            QueryWrapper<Notice> wrapper = new QueryWrapper<>();
            wrapper.orderByDesc("priority", "create_time");
            List<Notice> notices = this.list(wrapper);
            return Result.success(notices);
        } catch (Exception e) {
            return Result.error("Failed to get the notice list: " + e.getMessage());
        }
    }

    @Override
    public Result<String> addNotice(Notice notice) {
        try {
            notice.setCreateTime(new Date());
            notice.setUpdateTime(new Date());
            if (notice.getIsActive() == null) {
                notice.setIsActive(true); // Enabled by default
            }
            if (notice.getPriority() == null) {
                notice.setPriority(0); // Normal priority by default
            }
            if (notice.getType() == null) {
                notice.setType("NOTICE"); // Notice type by default
            }

            boolean success = this.save(notice);
            if (success) {
                return Result.success("Notice added successfully");
            } else {
                return Result.error("Failed to add the notice");
            }
        } catch (Exception e) {
            return Result.error("Failed to add the notice: " + e.getMessage());
        }
    }

    @Override
    public Result<String> updateNotice(Notice notice) {
        try {
            notice.setUpdateTime(new Date());
            boolean success = this.updateById(notice);
            if (success) {
                return Result.success("Notice updated successfully");
            } else {
                return Result.error("Failed to update the notice");
            }
        } catch (Exception e) {
            return Result.error("Failed to update the notice: " + e.getMessage());
        }
    }

    @Override
    public Result<String> deleteNotice(Long id) {
        try {
            boolean success = this.removeById(id);
            if (success) {
                return Result.success("Notice deleted successfully");
            } else {
                return Result.error("Failed to delete the notice");
            }
        } catch (Exception e) {
            return Result.error("Failed to delete the notice: " + e.getMessage());
        }
    }

    @Override
    public Result<String> toggleNoticeStatus(Long id, Boolean isActive) {
        try {
            Notice notice = new Notice();
            notice.setId(id);
            notice.setIsActive(isActive);
            notice.setUpdateTime(new Date());

            boolean success = this.updateById(notice);
            if (success) {
                String status = isActive ? "enable" : "disable";
                return Result.success("Notice " + status + " succeeded");
            } else {
                return Result.error("Failed to update the notice status");
            }
        } catch (Exception e) {
            return Result.error("Failed to update the notice status: " + e.getMessage());
        }
    }
}
