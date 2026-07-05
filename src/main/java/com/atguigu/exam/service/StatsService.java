package com.atguigu.exam.service;


import com.atguigu.exam.vo.StatsVo;

/**
 * Statistics service interface
 */
public interface StatsService {

    /**
     * Get the system statistics data
     * @return the statistics data DTO
     */
    StatsVo getSystemStats();
} 