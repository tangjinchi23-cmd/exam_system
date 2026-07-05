package com.atguigu.exam.controller;

import com.atguigu.exam.common.Result;
import com.atguigu.exam.entity.Question;
import com.atguigu.exam.service.QuestionService;
import com.atguigu.exam.vo.QuestionQueryVo;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Question controller - handles question-related HTTP requests
 *
 * Spring MVC architecture teaching points:
 * 1. Controller layer: receives HTTP requests, invokes the Service layer to handle business logic, and returns responses
 * 2. RESTful API design: uses HTTP method semantics (GET query, POST create, PUT update, DELETE delete)
 * 3. Dependency injection: injects Service and Mapper dependencies via the @Autowired annotation
 * 4. Request mapping: maps URL paths to handler methods via the @RequestMapping family of annotations
 * 5. Parameter binding: automatically binds HTTP request parameters to method parameters
 * 6. Data return: uniformly wraps returned data with Result for easy front-end handling
 *
 * Business features:
 * - CRUD operations on questions (create, query, update, delete)
 * - Multi-condition filtering and paginated queries
 * - Random question retrieval (used for automatic paper composition)
 * - Popular question display (used for home page recommendations)
 *
 * @author Smart Learning Platform Development Team
 * @version 1.0
 */
@Slf4j
@RestController  // @Controller + @ResponseBody, indicating this is a REST controller that returns JSON data
@RequestMapping("/api/questions")  // Set the base URL path; all method URLs start with this prefix
@CrossOrigin(origins = "*")  // Allow cross-origin access to solve CORS issues in front-end/back-end separated development
@Tag(name = "Question Management", description = "Question-related CRUD operations, including paginated queries, random retrieval, popular recommendations, etc.")  // Swagger tag, used to group and display APIs
public class QuestionController {
    @Autowired
    QuestionService questionService;
    /**
     * Paginated query of the question list (supports multi-condition filtering)
     *
     * RESTful API teaching:
     * - URL: GET /api/questions/list
     * - Query parameters: received from the URL query string via @RequestParam
     * - Default values: set parameter defaults via defaultValue
     * - Optional parameters: mark parameters as optional via required = false
     *
     * MyBatis Plus pagination teaching:
     * - Page object: encapsulates pagination info (page number, page size, total count, etc.)
     * - QueryWrapper: dynamically builds query conditions to avoid SQL injection
     * - Condition building: supports equality (eq), fuzzy (like), and ordering (orderBy)
     *
     * @param page the current page number, starting from 1; defaults to page 1
     * @param size the number of items per page; defaults to 10
     * @return the wrapped paginated query result, containing the question list and pagination info
     */
    @GetMapping("/list")  // Map GET requests to /api/questions/list
    @Operation(summary = "Paginated query of the question list", description = "Paginated query supporting multi-condition filtering by category, difficulty, question type, and keyword")  // Swagger endpoint description
    public Result<Page<Question>> getQuestionList(
            @Parameter(description = "The current page number, starting from 1", example = "1") @RequestParam(defaultValue = "1") Integer page,  // Parameter description
            @Parameter(description = "The number of items per page", example = "10") @RequestParam(defaultValue = "10") Integer size,
            QuestionQueryVo questionQueryVo) {
        // Return a success response in the unified format
        Page<Question> questionPage = new Page<>(page, size);
        questionService.queryQuestionPage(questionPage, questionQueryVo);
        log.info("Paginated query of the question list - page: {}, size: {}, query: {}", page, size, questionQueryVo);
        return Result.success(questionPage);
    }

    /**
     * Query the details of a single question by ID
     *
     * RESTful API teaching:
     * - URL pattern: GET /api/questions/{id}
     * - Path parameter: obtained from the URL via @PathVariable
     * - Semantics: the URL intuitively expresses the resource and operation
     *
     * @param id the question primary key ID, passed via the URL path
     * @return the detailed question information, including options and answer
     */
    @GetMapping("/{id}")  // {id} is a path variable that maps to the method parameter
    @Operation(summary = "Query question details by ID", description = "Retrieve the complete information of the question with the specified ID, including content, options, answer, and other details")  // API description
    public Result<Question> getQuestionById(
            @Parameter(description = "Question ID", example = "1") @PathVariable Long id) {
        Question question = questionService.queryQustionById(id);
        log.info("Query question details by ID - id: {}, question: {}", id, question);
        return Result.success(question);
    }

    /**
     * Create a new question
     *
     * RESTful API teaching:
     * - HTTP method: POST indicates a create operation
     * - Request body: receive a JSON request body via @RequestBody
     * - Data binding: Spring automatically converts JSON into a Java object
     *
     * Transaction handling:
     * - Question creation involves multiple tables (question, options, answer)
     * - The Service layer method should use @Transactional to guarantee data consistency
     *
     * @param question the question data submitted by the front end (JSON format)
     * @return the question information after successful creation
     */
    @PostMapping  // Map POST requests to /api/questions
    @Operation(summary = "Create a new question", description = "Add a new exam question, supporting multiple types such as multiple choice, true/false, and short answer")  // API description
    public Result<Question> createQuestion(@RequestBody Question question) {
        questionService.saveQuestion(question);
        return Result.success(null);
    }

    /**
     * Update question information
     *
     * RESTful API teaching:
     * - HTTP method: PUT indicates an update operation
     * - URL design: PUT /api/questions/{id} has clear semantics
     * - Parameter combination: path parameter (ID) + request body (data)
     *
     * @param id the ID of the question to update
     * @param question the updated question data
     * @return the question information after the update
     */
    @PutMapping("/{id}")  // Handle PUT requests
    @Operation(summary = "Update question information", description = "Modify the content, options, answer, and other information of the specified question")  // API description
    public Result<Question> updateQuestion(
            @Parameter(description = "Question ID") @PathVariable Long id,
            @RequestBody Question question) {
        questionService.updateQuestion(question);
        log.info("Update question information - id: {}, question: {}", id, question);
        return Result.success(null);
    }

    /**
     * Delete a question
     *
     * RESTful API teaching:
     * - HTTP method: DELETE indicates a delete operation
     * - Response design: return a confirmation message on success and error info on failure
     *
     * Notes:
     * - Before deletion, check whether the question is referenced by any paper
     * - Consider logical deletion rather than physical deletion to preserve data integrity
     *
     * @param id the ID of the question to delete
     * @return the result of the delete operation
     */
    @DeleteMapping("/{id}")  // Handle DELETE requests
    @Operation(summary = "Delete a question", description = "Delete the specified question by ID, including its associated options and answer data")  // API description
    public Result<String> deleteQuestion(
            @Parameter(description = "Question ID") @PathVariable Long id) {
        // Return different responses based on the operation result
        questionService.removeQuesion(id);
        log.info("Delete a question - id: {}", id);
        return Result.success("Question deleted successfully");
    }

    /**
     * Query the question list by category
     *
     * Business scenario: browse by category when managing questions, and select questions by category when composing papers
     *
     * @param categoryId the category ID
     * @return all questions under this category
     */
    @GetMapping("/category/{categoryId}")  // Handle GET requests
    @Operation(summary = "Query questions by category", description = "Retrieve the list of all questions under the specified category")  // API description
    public Result<List<Question>> getQuestionsByCategory(
            @Parameter(description = "Category ID") @PathVariable Long categoryId) {

        return Result.success(null);
    }

    /**
     * Query the question list by difficulty
     *
     * Business scenario: filter questions by difficulty to support tiered teaching
     *
     * @param difficulty the difficulty level (EASY/MEDIUM/HARD)
     * @return the list of questions of the specified difficulty
     */
    @GetMapping("/difficulty/{difficulty}")  // Handle GET requests
    @Operation(summary = "Query questions by difficulty", description = "Retrieve the list of questions of the specified difficulty level")  // API description
    public Result<List<Question>> getQuestionsByDifficulty(
            @Parameter(description = "Difficulty level, possible values: EASY (easy)/MEDIUM (medium)/HARD (hard)") @PathVariable String difficulty) {
        return Result.success(null);
    }

    /**
     * Randomly retrieve questions - core feature of smart paper composition
     *
     * Algorithm idea:
     * 1. Filter the candidate question pool based on conditions
     * 2. Use the database RAND() function or a Java random algorithm
     * 3. Ensure questions are not duplicated
     *
     * Business value:
     * - Automatic paper composition: reduces teachers' workload
     * - Anti-cheating: different questions for each exam
     * - Personalization: customized by difficulty and category
     *
     * @param count the number of questions needed; defaults to 10
     * @param categoryId restrict to a category, optional
     * @param difficulty restrict to a difficulty, optional
     * @return the list of randomly selected questions
     */
    @GetMapping("/random")  // Handle GET requests
    @Operation(summary = "Randomly retrieve questions", description = "Randomly draw questions by specified conditions, used for the smart paper composition feature")  // API description
    public Result<List<Question>> getRandomQuestions(
            @Parameter(description = "The number of questions to retrieve", example = "10") @RequestParam(defaultValue = "10") Integer count,
            @Parameter(description = "Category ID filter condition, optional") @RequestParam(required = false) Long categoryId,
            @Parameter(description = "Difficulty filter condition, optional values: EASY/MEDIUM/HARD") @RequestParam(required = false) String difficulty) {

        return Result.success(null);
    }

    /**
     * Get popular questions - recommended questions displayed on the home page
     *
     * Business logic:
     * - Popularity definition: sorted by creation time in descending order, displaying the newest questions
     * - Extensible: in the future, questions can be sorted by answer count, accuracy rate, etc.
     *
     * SQL optimization teaching:
     * - Use LIMIT to restrict the result set size and improve query performance
     * - It is recommended to build an index on the create_time field
     *
     * @param size the number of questions to return; defaults to 6 (suitable for home page display)
     * @return the list of popular questions
     */
    /**
     * Get popular questions - recommendation based on access count
     *
     * Business logic:
     * - Popularity definition: sorted by the number of times a question has been accessed
     * - Implementation: use a Redis Sorted Set to record access counts
     * - Data source: automatically recorded when a user views question details
     *
     * Technical highlights:
     * - Use a Redis Sorted Set for efficient storage and sorting
     * - Increment the access count asynchronously without affecting the user experience
     * - Cache the popular question list to improve query performance
     *
     * @param size the number of questions to return; defaults to 10
     * @return the list of popular questions
     */
    @GetMapping("/popular")  // Handle GET requests
    @Operation(summary = "Get popular questions", description = "Retrieve the most-accessed popular questions, used for home page recommendation display")  // API description
    public Result<List<Question>> getPopularQuestions(
            @Parameter(description = "The number of questions to return", example = "10") @RequestParam(defaultValue = "10") Integer size) {
        List<Question> popularQuestion = questionService.queryPopularList(size);
        log.info("Get popular questions - size: {}, popularQuestion: {}", size, popularQuestion);
        return Result.success(popularQuestion);

    }

    /**
     * Refresh the popular questions cache - administrator feature
     *
     * Business scenarios:
     * - System initialization: initialize popular question data on first deployment
     * - Data reset: clear historical access records and restart statistics
     * - Manual intervention: administrators can force an update of the popular question ranking
     *
     * Technical implementation:
     * - Clear cache: delete the access count data in Redis
     * - Rebuild cache: set an initial access count for all questions
     * - Access control: only administrators can operate (enforced by the front end)
     *
     * @return the refresh result, including the number of questions processed
     */
    @PostMapping("/popular/refresh")
    @Operation(summary = "Refresh the popular questions cache", description = "Administrator feature to reset or initialize the access count of popular questions")
    public Result<Integer> refreshPopularQuestions() {

        return Result.error("Failed to refresh the popular questions cache");
    }

}
