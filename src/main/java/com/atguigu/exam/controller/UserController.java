package com.atguigu.exam.controller;


import com.atguigu.exam.common.Result;
import com.atguigu.exam.vo.LoginRequestVo;
import com.atguigu.exam.vo.LoginResponseVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;


/**
 * User controller - handles HTTP requests related to user authentication and permission management
 * Includes user login, permission verification, and more
 */
@RestController  // REST controller, returns JSON data
@RequestMapping("/api/user")  // User API path prefix
@CrossOrigin(origins = "*")  // Allow cross-origin access
@Tag(name = "User Management", description = "User-related operations, including login authentication, permission verification, and more")  // Swagger API group
public class UserController {


    /**
     * User login
     * @param loginRequestVo the login request
     * @return the login result
     */
    @PostMapping("/login")  // Handle POST requests
    @Operation(summary = "User login", description = "The user logs in with a username and password, and receives user information and a token")  // API description
    public Result<LoginResponseVo> login(@RequestBody LoginRequestVo loginRequestVo) {
        return Result.success(null);
    }

    /**
     * Check user permissions
     * @param userId the user ID
     * @return the permission check result
     */
    @GetMapping("/check-admin/{userId}")  // Handle GET requests
    @Operation(summary = "Check admin permission", description = "Verify whether the specified user has admin permission")  // API description
    public Result<Boolean> checkAdmin(
            @Parameter(description = "User ID") @PathVariable Long userId) {

        return Result.success(true);
    }
}
