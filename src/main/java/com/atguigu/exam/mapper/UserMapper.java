package com.atguigu.exam.mapper;

import com.atguigu.exam.entity.User;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * User Mapper interface
 * Extends MyBatis Plus's BaseMapper to provide basic CRUD operations
 */
public interface UserMapper extends BaseMapper<User> {
    // Custom query methods can be added here
} 