package com.atguigu.exam.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * Login response VO - the data returned after a user logs in successfully
 */
@Data
@Schema(description = "Successful login response data")
public class LoginResponseVo {

    @Schema(description = "User ID",
            example = "1")
    private Long userId; // User ID

    @Schema(description = "Username",
            example = "admin")
    private String username; // Username

    @Schema(description = "User's real name",
            example = "Administrator")
    private String realName; // Real name

    @Schema(description = "User role",
            example = "ADMIN",
            allowableValues = {"ADMIN", "TEACHER", "STUDENT"})
    private String role; // User role

    @Schema(description = "Login token, used for authentication in subsequent API calls",
            example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")
    private String token; // Login token
}
