package com.atguigu.exam.service;

import com.atguigu.exam.entity.Question;
import com.atguigu.exam.vo.AiGenerateRequestVo;
import com.atguigu.exam.vo.QuestionImportVo;
import com.atguigu.exam.vo.QuestionQueryVo;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

/**
 * Question business service interface - defines question-related business logic
 *
 * Spring Boot three-tier architecture teaching points:
 * 1. Service layer: the business logic layer, located between the Controller and the Mapper
 * 2. Interface design: defines the specification of business methods, making it easy to switch between implementations
 * 3. Extending IService: uses the generic service interface provided by MyBatis Plus to reduce boilerplate code
 * 4. Transaction management: the Service layer is the transaction boundary; complex business operations should be annotated with @Transactional
 * 5. Business encapsulation: wraps complex data operations into methods with business meaning
 *
 * MyBatis Plus teaching:
 * - IService<T>: provides basic CRUD methods (save, update, remove, list, etc.)
 * - Custom methods: define methods for specific business needs in the interface
 * - Implementation class: extends ServiceImpl<Mapper, Entity> and implements the custom business methods
 *
 * Design principles:
 * - Single responsibility: dedicated to handling question-related business logic
 * - Open/closed principle: defined through an interface, making it easy to extend with new implementations
 * - Dependency inversion: the Controller depends on the interface rather than a concrete implementation
 *
 * @author Smart Learning Platform Development Team
 * @version 1.0
 */
public interface QuestionService extends IService<Question> {


    void queryQuestionPage(Page<Question> questionPage, QuestionQueryVo questionQueryVo);

    Question queryQustionById(Long id);

    void saveQuestion(Question question);

    void updateQuestion(Question question);

    void removeQuesion(Long id);

    List<Question> queryPopularList(Integer size);

    List<QuestionImportVo> previeExcel(MultipartFile file) throws IOException;


    String importQuestions(List<QuestionImportVo> questions);

    List<QuestionImportVo> aiGenerateQuestions(AiGenerateRequestVo request) throws InterruptedException;
}