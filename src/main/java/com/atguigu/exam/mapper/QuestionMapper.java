package com.atguigu.exam.mapper;


import com.atguigu.exam.entity.Question;
import com.atguigu.exam.vo.QuestionQueryVo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * Question Mapper interface
 * Extends MyBatis Plus's BaseMapper to provide basic CRUD operations
 */
public interface QuestionMapper extends BaseMapper<Question> {

    @Select("SELECT category_id, COUNT(*) AS question_count FROM questions GROUP BY category_id")
    List<Map<String,Long>> selectCategoryQuestionCount();

    // use MyBatis-Plus pagination plugin
    // rules: return value must be IPage<Question>, and the method must have a Page<Question> parameter as its first parameter
    IPage<Question> selectQuestionPage(IPage<Question> page,@Param("queryVo") QuestionQueryVo questionQueryVo);

    List<Question> selectQuestionByPaperId(Long paperId);
} 