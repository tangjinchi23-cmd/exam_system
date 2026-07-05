package com.atguigu.exam.controller;


import com.atguigu.exam.common.Result;
import com.atguigu.exam.service.StatsService;
import com.atguigu.exam.vo.StatsVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Stats controller - handles HTTP requests related to system data statistics
 * Includes system overview data, various statistics, and more
 */
@RestController  // REST controller, returns JSON data
@RequestMapping("/api/stats")  // Stats API path prefix
@CrossOrigin(origins = "*")  // Allow cross-origin access
@Tag(name = "Data Statistics", description = "System-statistics-related operations, including overview data, chart statistics, and more")  // Swagger API group
public class StatsController {

    /**
     * Inject the statistics business service
     */
    @Autowired
    private StatsService statsService;

    /**
     * Get the system statistics data
     * Includes the number of questions, users, exams, etc.
     * @return the system statistics information
     */
    @GetMapping("/overview")  // Handle GET requests
    @Operation(summary = "Get the system overview statistics", description = "Get the system's overview statistics, including the counts of questions, users, exams, and more")  // API description
    public Result<StatsVo> getSystemStats() {
        StatsVo stats = statsService.getSystemStats();
        return Result.success(stats);
    }

    /**
     * Test the database connection
     * @return the test result
     */
    @GetMapping("/test")  // Handle GET requests
    @Operation(summary = "Test the database connection", description = "Test the system's database connection status, used for a system health check")  // API description
    public Result<String> testDatabase() {
        try {
            // Simply test the database connection by retrieving statistics to verify it
            StatsVo stats = statsService.getSystemStats();
            return Result.success("Database connection is normal, statistics data: " + stats.toString());
        } catch (Exception e) {
            return Result.error("Database connection test error: " + e.getMessage());
        }
    }
}
