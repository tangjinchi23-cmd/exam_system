package com.atguigu.exam.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.atguigu.exam.common.CacheConstants;
import com.atguigu.exam.entity.PaperQuestion;
import com.atguigu.exam.entity.Question;
import com.atguigu.exam.entity.QuestionAnswer;
import com.atguigu.exam.entity.QuestionChoice;
import com.atguigu.exam.mapper.PaperQuestionMapper;
import com.atguigu.exam.mapper.QuestionAnswerMapper;
import com.atguigu.exam.mapper.QuestionChoiceMapper;
import com.atguigu.exam.mapper.QuestionMapper;
import com.atguigu.exam.service.KimiAiService;
import com.atguigu.exam.service.QuestionService;
import com.atguigu.exam.utils.ExcelUtil;
import com.atguigu.exam.utils.RedisUtils;
import com.atguigu.exam.vo.AiGenerateRequestVo;
import com.atguigu.exam.vo.QuestionImportVo;
import com.atguigu.exam.vo.QuestionQueryVo;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.ObjectUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Question Service implementation class
 * Implements the business logic related to questions
 */
@Slf4j
@Service
public class QuestionServiceImpl extends ServiceImpl<QuestionMapper, Question> implements QuestionService {

    @Autowired
    private QuestionMapper questionMapper;

    @Autowired
    private QuestionAnswerMapper questionAnswerMapper;

    @Autowired
    private QuestionChoiceMapper questionChoiceMapper;
    @Autowired
    private KimiAiService kimiAiService;
    @Autowired
    private RedisUtils redisUtils;
    @Autowired
    private PaperQuestionMapper paperQuestionMapper;
    @Override
    public void queryQuestionPage(Page<Question> questionPage, QuestionQueryVo questionQueryVo) {
        questionMapper.selectQuestionPage(questionPage, questionQueryVo);
    }

    /**
     * Query question details by ID: question + answer + choice
     * @param id
     * @return
     */
    @Override
    public Question queryQustionById(Long id) {
        //1 query the question by id
        Question question  = getById(id);
        if(question == null){
            log.debug("Question with id {} not found", id);
            throw new RuntimeException("Question not found");
        }
        //2 query the answer and choice by question id

        QuestionAnswer questionAnswer = questionAnswerMapper.selectOne(new LambdaQueryWrapper<QuestionAnswer>().eq(QuestionAnswer::getQuestionId,id));
        question.setAnswer(questionAnswer);

        if("CHOICE".equals(question.getType())){
            List<QuestionChoice> questionChoices = questionChoiceMapper.selectList(new LambdaQueryWrapper<QuestionChoice>().eq(QuestionChoice::getQuestionId, id));
            question.setChoices(questionChoices);
        }

        new Thread(()->{
                incrementQuestionScore(id);

        }).start();
        return question;
    }
    /**
     * Save a question
     * @param question
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void saveQuestion(Question question) {
        //1 repeated question is not allowed
        LambdaQueryWrapper<Question> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Question::getTitle, question.getTitle());
        queryWrapper.eq(Question::getType, question.getType());
        long count = count(queryWrapper);
        if (count > 0) {
            throw new RuntimeException("Question already exists");
        }


        //2 save the question
        save(question);
        QuestionAnswer answer = question.getAnswer();
        answer.setQuestionId(question.getId());
        //3 in case of choice question, save the choices
        if ("CHOICE".equals(question.getType())) {
            log.info("Saving choices for question id {}: {}", question.getId(), question.getChoices());
            List<QuestionChoice> choices = question.getChoices();
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < choices.size(); i++) {
                QuestionChoice choice = choices.get(i);
                choice.setSort(i);
                choice.setQuestionId(question.getId());
                questionChoiceMapper.insert(choice);
                if (choice.getIsCorrect()) {
                    if (sb.length() > 0) {
                        sb.append(",");
                    }
                    sb.append((char) ('A' + i));
                }
            }
            answer.setAnswer(sb.toString());
        }
        questionAnswerMapper.insert(answer);
    }

    @Override
    public void updateQuestion(Question question) {
        //1 repeated question is not allowed
        LambdaQueryWrapper<Question> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Question::getTitle, question.getTitle());
        queryWrapper.eq(Question::getType, question.getType());
        long count = count(queryWrapper);
        if (count > 0) {
            throw new RuntimeException("Question already exists");
        }

        //2 update
        updateById(question);
        QuestionAnswer answer = question.getAnswer();
        answer.setQuestionId(question.getId());
        //3 in case of choice question, update the choices
        if ("CHOICE".equals(question.getType())) {
            List<QuestionChoice> choices = question.getChoices();
            questionChoiceMapper.delete(new LambdaQueryWrapper<QuestionChoice>().eq(QuestionChoice::getQuestionId, question.getId()));
            // delete old choices
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < choices.size(); i++) {
                QuestionChoice choice = choices.get(i);
                choice.setSort(i);
                choice.setQuestionId(question.getId());
                questionChoiceMapper.insert(choice);
                if (choice.getIsCorrect()) {
                    if (!sb.isEmpty()) {
                        sb.append(",");
                    }
                    sb.append((char) ('A' + i));
                }
            }
            answer.setAnswer(sb.toString());
        }
        questionAnswerMapper.insert(answer);
    }
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void removeQuesion(Long id) {
        //1 check whether the question is used in any paper
        LambdaQueryWrapper<PaperQuestion> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(PaperQuestion::getQuestionId, id);
        long count = paperQuestionMapper.selectCount(queryWrapper);
        if(count>0){
            throw new RuntimeException("question id = %s aready used in paper, can't be deleted".formatted(id));
        }
        //1 delete the question
        removeById(id);
        //2 delete the answer
        questionAnswerMapper.delete(new LambdaQueryWrapper<QuestionAnswer>().eq(QuestionAnswer::getQuestionId, id));
        //3 delete the choices if it's a choice question
        questionChoiceMapper.delete(new LambdaQueryWrapper<QuestionChoice>().eq(QuestionChoice::getQuestionId, id));
    }

    @Override
    public List<Question> queryPopularList(Integer size) {
        List<Question> popularQuestions = new ArrayList<>();
        //1
        Set<Object> popularIds = redisUtils.zReverseRange(CacheConstants.POPULAR_QUESTIONS_KEY, 0, size - 1);

        if (ObjectUtils.isEmpty(popularIds)) {
            List<Long> longList = popularIds.stream().map(id -> Long.valueOf(id.toString())).collect(Collectors.toList());
            for(long id:longList){
                Question question = getById(id);
                if(question!=null){
                    popularQuestions.add(question);
                }
            }

        }
        int diff = size - popularQuestions.size();
        if(diff>0){
            List<Question> latestQuestions = questionMapper.selectList(new LambdaQueryWrapper<Question>().orderByDesc(Question::getCreateTime).last("limit %d".formatted(diff)));
            popularQuestions.addAll(latestQuestions);
        }
        //6. Fill in the answers and choices for the entire collection at once
        fillQuestionChoiceAndAnswer(popularQuestions);
        //7. Just return
        return popularQuestions;

    }

    @Override
    public List<QuestionImportVo> previeExcel(MultipartFile file) throws IOException {
        //1 file validation(non-empty and endwith xlsx)
        if(file.isEmpty()){
            throw new RuntimeException("file is empty");
        }

        if(!file.getOriginalFilename().endsWith(".xlsx")){
            throw new RuntimeException("file must be xlsx format");
        }
        //2 parse the file and return the question list
        List<QuestionImportVo> questionImportVos = ExcelUtil.parseExcel(file);

        return questionImportVos;
    }

    @Override
    public String importQuestions(List<QuestionImportVo> questions) {
        // non-empty validation
        if(ObjectUtils.isEmpty(questions)){
            throw new RuntimeException("question list is empty");
        }
        //2 import the data
        int successNumber = 0;
        for(QuestionImportVo questionImportVo:questions){
            try{
                Question question = new Question();
                BeanUtils.copyProperties(questionImportVo,question);

                if("CHOICE".equals(question.getType())){
                    List<QuestionChoice> questionChoices = new ArrayList<>();
                    for(QuestionImportVo.ChoiceImportDto importVoChoice: questionImportVo.getChoices()){
                        QuestionChoice questionChoice = new QuestionChoice();
                        questionChoice.setContent(importVoChoice.getContent());
                        questionChoice.setSort(importVoChoice.getSort());
                        questionChoice.setIsCorrect(importVoChoice.getIsCorrect());
                        questionChoices.add(questionChoice);
                    }
                    question.setChoices(questionChoices);


                }
                QuestionAnswer questionAnswer = new QuestionAnswer();
                if("JUDGE".equals(question.getType())){
                    questionAnswer.setAnswer(questionImportVo.getAnswer().toUpperCase());
                }else {
                    questionAnswer.setAnswer(questionImportVo.getAnswer());
                }
                questionAnswer.setKeywords(questionImportVo.getKeywords());
                question.setAnswer(questionAnswer);
                saveQuestion(question);
                successNumber++;

            }catch (Exception e){
                log.error("failed to import question: {}, error: {}", questionImportVo, e.getMessage());
            }
        }
        String result = "Successfully imported %d records out of %s total".formatted(successNumber,questions.size());
        return result;
    }

    @Override
    public List<QuestionImportVo> aiGenerateQuestions(AiGenerateRequestVo request) throws InterruptedException {
        //1 Build the prompt
        String prompt = kimiAiService.buildPrompt(request);
        log.debug("Generated prompt for AI: {}", prompt);
        //2 Call the AI interface
        String response = kimiAiService.callKimiAi(prompt);
        //3 Parse the result
        int startIndex= response.indexOf("```json");
        int endIndex = response.lastIndexOf("```");

        if(startIndex != -1 && endIndex != -1 && startIndex < endIndex){
            // ⭐ Key 1: skip ```json (7 characters)
            String resultJson = response.substring(startIndex + 7, endIndex).trim();

            // ⭐ Key 2: as a safeguard, remove any leftover ```
            resultJson = resultJson.replace("```", "").trim();
            JSONObject jsonObject = JSONObject.parseObject(resultJson);
            JSONArray questions = jsonObject.getJSONArray("questions");
            List<QuestionImportVo> questionImportVos = new ArrayList<>();
            for (int i = 0; i < questions.size(); i++) {
                JSONObject itemObject = questions.getJSONObject(i);
                QuestionImportVo questionImportVo = new QuestionImportVo();
                questionImportVo.setTitle(itemObject.getString("title"));
                questionImportVo.setType(itemObject.getString("type"));
                questionImportVo.setMulti(itemObject.getBoolean("multi"));
                questionImportVo.setCategoryId(itemObject.getLong("categoryId"));
                questionImportVo.setDifficulty(itemObject.getString("difficulty"));
                questionImportVo.setScore(itemObject.getInteger("score"));
                questionImportVo.setAnalysis(itemObject.getString("analysis"));
                questionImportVo.setAnswer(itemObject.getString("answer"));
                if("CHOICE".equals(questionImportVo.getType())){
                    JSONArray choices = itemObject.getJSONArray("choices");
                    List<QuestionImportVo.ChoiceImportDto> choiceImportDtoList = new ArrayList<>();
                    for (int j = 0; j < choices.size(); j++) {
                        QuestionImportVo.ChoiceImportDto choiceImportDto = new QuestionImportVo.ChoiceImportDto();
                        choiceImportDto.setContent(choices.getJSONObject(j).getString("content"));
                        choiceImportDto.setIsCorrect(choices.getJSONObject(j).getBoolean("isCorrect"));
                        choiceImportDto.setSort(choices.getJSONObject(j).getInteger("sort"));
                        choiceImportDtoList.add(choiceImportDto);
                    }
                    questionImportVo.setChoices(choiceImportDtoList);
                }
                questionImportVos.add(questionImportVo);
            }
            return questionImportVos;
        }
        throw new RuntimeException("AI question generation failed; the result could not be parsed correctly");
    }

    /**
     *
     */
    private void fillQuestionChoiceAndAnswer(List<Question> questionList) {
        //1. Non-empty check
        if (questionList == null || questionList.size() == 0) {
            log.debug("No corresponding question collection data was queried!!");
            return;
        }
        //2. Query all answers and choices
        // Optimize by querying the answers and choices for this batch of questions
        // Query the id collection corresponding to the local question collection!!
        List<Long> ids = questionList.stream().map(Question::getId).collect(Collectors.toList());
        // Query the choice collection for this batch of questions
        List<QuestionChoice> questionChoiceList =
                questionChoiceMapper.selectList(new LambdaQueryWrapper<QuestionChoice>().in(QuestionChoice::getQuestionId,ids));
        // Query the answers for this batch of questions
        List<QuestionAnswer> questionAnswers =
                questionAnswerMapper.selectList(new LambdaQueryWrapper<QuestionAnswer>().in(QuestionAnswer::getQuestionId,ids));
        //3. Convert the answers and choices into maps
        Map<Long, List<QuestionChoice>> questionChoiceMap =
                questionChoiceList.stream().collect(Collectors.groupingBy(QuestionChoice::getQuestionId));
        Map<Long, QuestionAnswer> answerMap =
                questionAnswers.stream().collect(Collectors.toMap(QuestionAnswer::getQuestionId, a -> a));
        //4. Iterate over the question collection and set the choices and answers
        questionList.forEach(question -> {
            // Every question definitely has an answer
            question.setAnswer(answerMap.get(question.getId()));
            // Only multiple choice questions have choices
            if ("CHOICE".equals(question.getType())){
                List<QuestionChoice> questionChoices = questionChoiceMap.get(question.getId());
                questionChoices.sort(Comparator.comparingInt(QuestionChoice::getSort));
                question.setChoices(questionChoices);
            }
        });
    }
    /**
     *
     */
    private void incrementQuestionScore(Long questionId){
        Double score  = redisUtils.zIncrementScore(CacheConstants.POPULAR_QUESTIONS_KEY,questionId,1 );
        log.info("Question id {} score incremented, new score: {}", questionId, score);
    }
}