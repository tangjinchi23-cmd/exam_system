package com.atguigu.exam.mapper;

import com.atguigu.exam.entity.Exam;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * Exam Mapper interface
 * Extends MyBatis Plus's BaseMapper to provide basic CRUD operations
 */
@Mapper
public interface ExamMapper extends BaseMapper<Exam> {
    // Custom query methods can be added here
} 