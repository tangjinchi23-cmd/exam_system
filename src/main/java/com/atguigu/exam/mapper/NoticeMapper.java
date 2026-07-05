package com.atguigu.exam.mapper;

import com.atguigu.exam.entity.Notice;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * Notice Mapper interface
 */
@Mapper
public interface NoticeMapper extends BaseMapper<Notice> {

    /**
     * Get the enabled notices, ordered by priority descending and creation time descending
     * @return the notice list
     */
    @Select("SELECT * FROM notices WHERE is_active = true ORDER BY priority DESC, create_time DESC")
    List<Notice> selectActiveNotices();

    /**
     * Get the latest few notices
     * @param limit the maximum number to return
     * @return the notice list
     */
    @Select("SELECT * FROM notices WHERE is_active = true ORDER BY priority DESC, create_time DESC LIMIT #{limit}")
    List<Notice> selectLatestNotices(int limit);
    
} 