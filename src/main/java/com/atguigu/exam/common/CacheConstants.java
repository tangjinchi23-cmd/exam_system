package com.atguigu.exam.common;

/**
 * Cache constants class
 * Defines the cache names and key prefixes used in the system
 */
public class CacheConstants {

    /**
     * Cache name for the question module
     */
    public static final String QUESTION_CACHE = "question";

    /**
     * Cache name for the paper module
     */
    public static final String PAPER_CACHE = "paper";

    /**
     * Cache name for the exam record module
     */
    public static final String EXAM_RECORD_CACHE = "exam_record";

    /**
     * Cache key prefix for question details
     */
    public static final String QUESTION_DETAIL_KEY = "question:detail:";

    /**
     * Cache key prefix for the question list by category
     */
    public static final String QUESTION_CATEGORY_KEY = "question:category:";

    /**
     * Cache key prefix for paper details
     */
    public static final String PAPER_DETAIL_KEY = "paper:detail:";

    /**
     * Cache key prefix for exam record details
     */
    public static final String EXAM_RECORD_DETAIL_KEY = "exam_record:detail:";

    /**
     * Cache key for popular questions
     */
    public static final String POPULAR_QUESTIONS_KEY = "question:popular";

    /**
     * Key for the question access count
     */
    public static final String QUESTION_VIEW_COUNT_KEY = "question:view_count";

    /**
     * The number of popular questions
     */
    public static final int POPULAR_QUESTIONS_COUNT = 10;

    /**
     * Cache expiration time (seconds)
     */
    public static final long DEFAULT_EXPIRE_SECONDS = 1800; // 30 minutes

    /**
     * Hot data cache expiration time (seconds)
     */
    public static final long HOT_DATA_EXPIRE_SECONDS = 3600; // 1 hour
}
