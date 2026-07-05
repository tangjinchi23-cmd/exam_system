package com.atguigu.exam.service;

import com.atguigu.exam.entity.ExamRecord;
import com.atguigu.exam.vo.StartExamVo;
import com.atguigu.exam.vo.SubmitAnswerVo;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * Exam service interface
 */
public interface ExamService extends IService<ExamRecord> {

    ExamRecord saveExam(StartExamVo startExamVo);

    ExamRecord getExamRecodeDetail(Integer id);

    ExamRecord submit(Integer examRecordId, List<SubmitAnswerVo> answers);

    ExamRecord gradeExamRecord(Integer examRecordId) throws InterruptedException;
} 
 