package com.atguigu.exam.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.atguigu.exam.entity.*;
import com.atguigu.exam.mapper.AnswerRecordMapper;
import com.atguigu.exam.mapper.ExamRecordMapper;
import com.atguigu.exam.service.AnswerRecordService;
import com.atguigu.exam.service.ExamService;
import com.atguigu.exam.service.KimiAiService;
import com.atguigu.exam.service.PaperService;
import com.atguigu.exam.vo.StartExamVo;
import com.atguigu.exam.vo.SubmitAnswerVo;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.ObjectUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


/**
 * Exam service implementation class
 */
@Service
@Slf4j
public class ExamServiceImpl extends ServiceImpl<ExamRecordMapper, ExamRecord> implements ExamService {
    @Autowired
    PaperService paperService;
    @Autowired
    private AnswerRecordMapper answerRecordMapper;
    @Autowired
    private AnswerRecordService answerRecordService;

    @Autowired
    private KimiAiService kimiAiService;

    @Override
    public ExamRecord saveExam(StartExamVo startExamVo) {
        //1 check wether the sduent has already started the exam
        //if so return the ongoing exam record
        LambdaQueryWrapper<ExamRecord> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ExamRecord::getStudentName,startExamVo.getStudentName());
        queryWrapper.eq(ExamRecord::getExamId,startExamVo.getPaperId());
        queryWrapper.eq(ExamRecord::getStatus,"IN_PROGRESS");
        ExamRecord ongoingExamRecord = this.getOne(queryWrapper);
        if(ongoingExamRecord != null){
            log.info("Student {} has already started the exam; returning the ongoing exam record", startExamVo.getStudentName());
            return ongoingExamRecord;
        }

        //2 create a new exam record and fill with properties
        ExamRecord examRecord = new ExamRecord();
        examRecord.setStudentName(startExamVo.getStudentName());
        examRecord.setExamId(startExamVo.getPaperId());
        examRecord.setStatus("IN_PROGRESS");
        examRecord.setStartTime(LocalDateTime.now());
        examRecord.setWindowSwitches(0);
        save(examRecord);

        return examRecord;
    }

    @Override
    public ExamRecord getExamRecodeDetail(Integer id) {
        ExamRecord examRecord = this.getById(id);
        if(examRecord == null){
            throw new RuntimeException("The exam record does not exist");
        }
        Paper paper = paperService.getPaperById(examRecord.getExamId());

        // Query the answer records by the exam record ID
        LambdaQueryWrapper<AnswerRecord> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(AnswerRecord::getExamRecordId, id);
        List<AnswerRecord> answerRecords = answerRecordMapper.selectList(queryWrapper);
        if(!ObjectUtils.isEmpty(answerRecords)){
            //ordering the data
            List<Long> questionIds = paper.getQuestions()
                    .stream()
                    .map(Question::getId)
                    .toList();
            answerRecords.sort((a1, a2) -> {
                int a1Index = questionIds.indexOf(a1.getQuestionId());
                int a2Index = questionIds.indexOf(a2.getQuestionId());
                return Integer.compare(a1Index, a2Index);
            });
            examRecord.setAnswerRecords(answerRecords);
        }
        return examRecord;
    }

    @Override
    public ExamRecord submit(Integer examRecordId, List<SubmitAnswerVo> answers) {
        if(!ObjectUtils.isEmpty(answers)){
            List<AnswerRecord> list = answers.stream().map(vo -> new AnswerRecord(
                            examRecordId,
                            vo.getQuestionId(),
                            vo.getUserAnswer()
                    )
            ).toList();
            answerRecordService.saveBatch(list);
        }
        ExamRecord examRecord = getById(examRecordId);
        examRecord.setEndTime(LocalDateTime.now());
        examRecord.setStatus("COMPLETED");
        updateById(examRecord);

        // AI intelligent grading
        return null;
    }

    @Override
    public ExamRecord gradeExamRecord(Integer examRecordId) throws InterruptedException {
        //1 Get the exam information
        ExamRecord examRecord = getExamRecodeDetail(examRecordId);

        //2 Validate whether the paper exists
        Paper paper = examRecord.getPaper();
        if(paper == null){
            examRecord.setStatus("GRADED");
            examRecord.setAnswers("The paper has been deleted; cannot grade");
            examRecord.setScore(0);
            updateById(examRecord);
            log.warn("The paper corresponding to exam record {} does not exist; cannot grade", examRecordId);
            return examRecord;
        }
        //3 Validate whether the submitted answer records are empty
        List<AnswerRecord> answerRecords = examRecord.getAnswerRecords();
        if(ObjectUtils.isEmpty(answerRecords)){
            examRecord.setStatus("GRADED");
            examRecord.setAnswers("No answer records provided; cannot grade");
            examRecord.setScore(0);
            updateById(examRecord);
            log.warn("Exam record id {} provided no answer records; cannot grade", examRecordId);
            return examRecord;
        }

        //4 Declare variables: 1 number of correct questions, 2 total score
        int correctNumber = 0;
        int totalScore = 0;
        //5 Convert the questions in the paper into a map
        Map<Long, Question> questionMap = paper.getQuestions().stream().collect(Collectors.toMap(Question::getId, q -> q));
        //6 Iterate over the student's answer records and grade each question
        for(AnswerRecord answerRecord : answerRecords){
            Question question = questionMap.get(answerRecord.getQuestionId().longValue());
            if(question == null) continue;
            String userAnswer = answerRecord.getUserAnswer();
            String systemAnser = question.getAnswer().getAnswer();
            if("JUDGE".equals(systemAnser)){
                userAnswer = judgeToTrueOrFalse(userAnswer);
            }
            try {
                // Non-short-answer question
                if(!"TEXT".equals(userAnswer)){
                    // Correct
                    if(userAnswer.equalsIgnoreCase(systemAnser)){
                        answerRecord.setIsCorrect(1);
                        answerRecord.setScore(question.getPaperScore().intValue());
                    }else {
                        answerRecord.setIsCorrect(0);
                        answerRecord.setScore(0);
                }
                // Short-answer question

                }else {
                    // Call the AI model for grading
                    //todo
                    String prompt = kimiAiService.buildGradingPrompt(question, userAnswer, question.getPaperScore().intValue());
                    String result = kimiAiService.callKimiAi(prompt);
                    JSONObject object = JSONObject.parseObject(result);
                    Integer aiscore = object.getInteger("score");
                    if(aiscore >= question.getPaperScore().intValue()){
                        // Completely correct
                        answerRecord.setScore(question.getPaperScore().intValue());
                        answerRecord.setIsCorrect(1);
                        answerRecord.setAiCorrection(object.getString("feedback"));
                    }else if(aiscore < 0){
                        // Completely correct
                        answerRecord.setScore(0);
                        answerRecord.setIsCorrect(0);
                        answerRecord.setAiCorrection(object.getString("reason"));
                    }else {
                        answerRecord.setScore(aiscore);
                        answerRecord.setIsCorrect(2);
                        answerRecord.setAiCorrection(object.getString("reason"));
                    }

                }


            }catch (Exception e){
                log.error("An error occurred while grading exam record {}, question ID {}, student answer {}, correct answer {}", examRecordId, question.getId(), userAnswer, systemAnser, e);
                answerRecord.setIsCorrect(0);
                answerRecord.setScore(0);
                answerRecord.setAiCorrection("An error occurred during grading; cannot evaluate");
            }
            totalScore += answerRecord.getScore();
            if(answerRecord.getIsCorrect() == 1){
                correctNumber++;
            }
        }
        //7 Update the grading results in the database answerRecord table
        answerRecordService.updateBatchById(answerRecords);
        //8 Modify the exam record's score and status
        String summaryPrompt = kimiAiService.buildSummaryPrompt(totalScore, paper.getTotalScore().intValue(), paper.getQuestionCount(), correctNumber);
        String summary = kimiAiService.callKimiAi(summaryPrompt);
        //9 update and return examRecord
        examRecord.setScore(totalScore);
        examRecord.setAnswers(summary);
        examRecord.setStatus("GRADED");
        updateById(examRecord);
        return examRecord;
    }
    private String judgeToTrueOrFalse(String judge){
        judge = judge.toUpperCase();
        switch (judge){
            case "TRUE":
            case "T":
            case "CORRECT":
                return "TRUE";
            case "FALSE":
                case "F":
            case "WRONG":
                return "FALSE";
            default:
                return judge;
        }
    }
}
