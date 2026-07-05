package com.atguigu.exam.service.impl;

import com.atguigu.exam.entity.ExamRecord;
import com.atguigu.exam.mapper.*;
import com.atguigu.exam.service.StatsService;
import com.atguigu.exam.vo.StatsVo;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * Statistics service implementation class
 */
@Slf4j
@Service
public class StatsServiceImpl implements StatsService {

    @Autowired
    private QuestionMapper questionMapper;  // Question Mapper

    @Autowired
    private UserMapper userMapper;  // User Mapper

    @Autowired
    private ExamRecordMapper examRecordMapper;  // Exam record Mapper

    @Autowired
    private CategoryMapper categoryMapper;  // Category Mapper

    @Autowired
    private PaperMapper paperMapper;  // Paper Mapper

    @Override
    public StatsVo getSystemStats() {
        StatsVo stats = new StatsVo();

        try {
            // Count the total number of questions  // Query the question count
            Long questionCount = questionMapper.selectCount(new QueryWrapper<>());
            stats.setQuestionCount(questionCount);
            log.info("Total number of questions: {}", questionCount);
        } catch (Exception e) {
            log.error("Failed to query the total number of questions: {}", e.getMessage());
            stats.setQuestionCount(0L);
        }

        try {
            // Count the total number of users  // Query the user count
            Long userCount = userMapper.selectCount(new QueryWrapper<>());
            stats.setUserCount(userCount);
            log.info("Total number of users: {}", userCount);
        } catch (Exception e) {
            log.error("Failed to query the total number of users: {}", e.getMessage());
            stats.setUserCount(0L);
        }

        try {
            // Count the total number of exam sessions  // Query the total number of exam records
            Long examCount = examRecordMapper.selectCount(new QueryWrapper<>());
            stats.setExamCount(examCount);
            log.info("Total number of exam sessions: {}", examCount);
        } catch (Exception e) {
            log.error("Failed to query the total number of exam sessions: {}", e.getMessage());
            stats.setExamCount(0L);
        }

        try {
            // Count the number of exams today  // Query today's exam records (using the create_time field)
            LocalDate today = LocalDate.now();
            LocalDateTime startOfDay = today.atStartOfDay();  // Today 00:00:00
            LocalDateTime endOfDay = today.atTime(LocalTime.MAX);  // Today 23:59:59

            QueryWrapper<ExamRecord> todayQueryWrapper = new QueryWrapper<>();
            todayQueryWrapper.between("create_time", startOfDay, endOfDay);  // Use the correct field name
            Long todayExamCount = examRecordMapper.selectCount(todayQueryWrapper);
            stats.setTodayExamCount(todayExamCount);
            log.info("Number of exams today: {}", todayExamCount);
        } catch (Exception e) {
            log.error("Failed to query the number of exams today: {}", e.getMessage());
            stats.setTodayExamCount(0L);
        }

        try {
            // Count the total number of categories  // Query the category count
            Long categoryCount = categoryMapper.selectCount(new QueryWrapper<>());
            stats.setCategoryCount(categoryCount);
            log.info("Total number of categories: {}", categoryCount);
        } catch (Exception e) {
            log.error("Failed to query the total number of categories: {}", e.getMessage());
            stats.setCategoryCount(0L);
        }

        try {
            // Count the total number of papers  // Query the paper count
            Long paperCount = paperMapper.selectCount(new QueryWrapper<>());
            stats.setPaperCount(paperCount);
            log.info("Total number of papers: {}", paperCount);
        } catch (Exception e) {
            log.error("Failed to query the total number of papers: {}", e.getMessage());
            stats.setPaperCount(0L);
        }

        log.info("System statistics data retrieval completed: {}", stats);
        return stats;
    }
}
