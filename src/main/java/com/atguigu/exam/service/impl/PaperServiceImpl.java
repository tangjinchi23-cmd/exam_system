package com.atguigu.exam.service.impl;


import com.atguigu.exam.entity.ExamRecord;
import com.atguigu.exam.entity.Paper;
import com.atguigu.exam.entity.PaperQuestion;
import com.atguigu.exam.entity.Question;
import com.atguigu.exam.mapper.ExamRecordMapper;
import com.atguigu.exam.mapper.PaperMapper;
import com.atguigu.exam.mapper.QuestionMapper;
import com.atguigu.exam.service.ExamRecordService;
import com.atguigu.exam.service.ExamService;
import com.atguigu.exam.service.PaperQuestionService;
import com.atguigu.exam.service.PaperService;
import com.atguigu.exam.vo.AiPaperVo;
import com.atguigu.exam.vo.PaperVo;
import com.atguigu.exam.vo.QuestionImportVo;
import com.atguigu.exam.vo.RuleVo;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.ObjectUtils;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;


/**
 * Paper service implementation class
 */
@Slf4j
@Service
@Transactional
public class PaperServiceImpl extends ServiceImpl<PaperMapper, Paper> implements PaperService {
    @Autowired
    private PaperQuestionService paperQuestionService;
    @Autowired
    private QuestionMapper questionMapper;

    @Autowired
    private ExamRecordService examRecordService;
    @Override
    public Paper updatePaper(Integer id, PaperVo paperVo) {
        Paper paper = getById(id);
        //validation
        // published paper cannot be updated
        if("PUBLISHED".equals(paper.getStatus())) {
            throw new RuntimeException("published paper cannot be updated");
        }
        // cannot have the same paper name with others
        LambdaQueryWrapper<Paper> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.ne(Paper::getId, paper.getId());
        queryWrapper.eq(Paper::getName, paperVo.getName());
        long count = count(queryWrapper);
        if(count > 0) {
            throw new RuntimeException("paper is exist");
        }

        BeanUtils.copyProperties(paperVo, paper);

        //total number of the questions
        paper.setQuestionCount(paperVo.getQuestions().size());
        Optional<BigDecimal> totalScore = paperVo.getQuestions().values().stream().reduce(BigDecimal::add);
        // total score
        paper.setTotalScore(totalScore.orElse(BigDecimal.ZERO));
        updateById(paper);

        //handle Junction Table delete and add
        LambdaQueryWrapper<PaperQuestion> queryWrapper1 = new LambdaQueryWrapper<>();
        queryWrapper1.eq(PaperQuestion::getPaperId, paper.getId());
        paperQuestionService.remove(queryWrapper1);

        List<PaperQuestion> paperQuestionList= paperVo.getQuestions().entrySet().stream().map(entry ->
                        new PaperQuestion(paper.getId().intValue(),Long.valueOf(entry.getKey()), entry.getValue()))
                .toList();
        //    to complete batch insertion
        paperQuestionService.saveBatch(paperQuestionList);
        return paper;
    }

    @Override
    public Paper cratePaper(PaperVo paperVo) {

        // 1. First, complete the basic information of the exam paper
        //    (default status, total score, total number of questions)
        Paper paper = new Paper();
        BeanUtils.copyProperties(paperVo,paper);
        paper.setStatus("DRAFT");  // Default status: 0 (not published)
        if(ObjectUtils.isEmpty(paperVo.getQuestions())) {
            paper.setTotalScore(BigDecimal.ZERO);
            paper.setQuestionCount(0);
            save(paper);
            log.warn("Paper {} has no questions and has been saved as a draft", paper);
            return paper;

        }
        // 2. Save the exam paper information object (primary key of the paper)
        //total number of the questions
        paper.setQuestionCount(paperVo.getQuestions().size());
        Optional<BigDecimal> totalScore = paperVo.getQuestions().values().stream().reduce(BigDecimal::add);
        // total score
        paper.setTotalScore(totalScore.orElse(BigDecimal.ZERO));
        save(paper);
        log.debug("Paper basic information saved, ID: {}, question count: {}, total score: {}", paper.getId(), paper.getQuestionCount(), paper.getTotalScore());
        // 3. Determine whether the exam paper carries a question set.
        //    If yes, proceed with processing the intermediate table for paper questions

        // 4. Map the question set -> collection of exam paper question intermediate objects
        // 5. Use the batch insert method of the exam paper question intermediate table
       List<PaperQuestion> paperQuestionList= paperVo.getQuestions().entrySet().stream().map(entry ->
                new PaperQuestion(paper.getId().intValue(),Long.valueOf(entry.getKey()), entry.getValue()))
                .toList();
        //    to complete batch insertion
        paperQuestionService.saveBatch(paperQuestionList);
        // 6. Return result
        return paper;
    }

    @Override
    public Paper aicreatePaper(AiPaperVo aiPaperVo) {
        Paper paper = new Paper();
        BeanUtils.copyProperties(aiPaperVo,paper);
        paper.setStatus("DRAFT");
        save(paper);

        int questionCount = 0;
        BigDecimal totalScore = BigDecimal.ZERO;
        for(RuleVo ruleVo : aiPaperVo.getRules()) {
            if(ruleVo.getCount() == 0){
                log.debug("The question count of rule {} for paper {} is 0; skipping this rule", ruleVo, paper.getId());
                continue;
            }
            //3 Convert the randomly obtained questions into paperQuestion objects and save them
            // Query the question objects that meet the requirements
            LambdaQueryWrapper<Question> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(Question::getType, ruleVo.getType());
            queryWrapper.in(!ObjectUtils.isEmpty(ruleVo.getCategoryIds()), Question::getCategoryId, ruleVo.getCategoryIds());
            List<Question> questions = questionMapper.selectList(queryWrapper);
            int realNumber = Math.min(ruleVo.getCount(), questions.size());

            questionCount += realNumber;
            totalScore = totalScore.add(BigDecimal.valueOf((long)realNumber*ruleVo.getScore()));


            Collections.shuffle(questions);
            List<Question> questionList = questions.subList(0, realNumber);
            List<PaperQuestion> paperQuestionList = questions.stream().map(q ->
                    new PaperQuestion(paper.getId().intValue(),
                            q.getId(),
                            BigDecimal.valueOf(ruleVo.getScore()))).toList();
            paperQuestionService.saveBatch(paperQuestionList);
        }
        paper.setTotalScore(totalScore);
        paper.setQuestionCount(questionCount);
        updateById(paper);
        return paper;
    }

    @Override
    public void removePaper(Integer id) {
        // 1. Check if the paper exists
        Paper paper = getById(id);
        if (paper == null) {
            throw new RuntimeException("Paper not found");
        }

        // 2. Check if the paper is published
        if ("PUBLISHED".equals(paper.getStatus())) {
            throw new RuntimeException("Published paper cannot be deleted");
        }
        //check if junction exam record exist
        LambdaQueryWrapper<ExamRecord> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(ExamRecord::getExamId, paper.getId());
        long count = examRecordService.count(lambdaQueryWrapper);
        if(count > 0) {
            throw new RuntimeException("Paper has associated exam records and cannot be deleted");
        }

        // 3. Remove associated paper-question relationships

        LambdaQueryWrapper<PaperQuestion> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(PaperQuestion::getPaperId, id);
        paperQuestionService.remove(queryWrapper);

        // 4. Remove the paper itself
        removeById(id);
    }

    @Override
    public Paper getPaperById(Integer id) {
        Paper  paper = getById(id);
        // Query the corresponding questions, question options, and question answers by the paper ID
        List<Question> questionList = questionMapper.selectQuestionByPaperId(id.longValue());
        questionList.sort((q1, q2) -> Integer.compare(type2Int(q1.getType()), type2Int(q2.getType())) );
        paper.setQuestions(questionList);

        return paper;
    }

    private int type2Int(String type) {
        return switch (type) {
            case "CHOICE" -> 1;
            case "JUDGE" -> 2;
            case "TEXT" -> 3;
            default -> throw new IllegalArgumentException("Unknown question type: " + type);
        };
    }
}