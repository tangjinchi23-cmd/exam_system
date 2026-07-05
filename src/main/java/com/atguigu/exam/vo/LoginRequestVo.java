package com.atguigu.exam.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * Login request Vo - the parameters submitted when a user logs in
 */
@Data
@Schema(description = "User login request parameters")
public class LoginRequestVo {

    @Schema(description = "Username",
            example = "admin",
            requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "The username cannot be empty")
    private String username; // Username

    @Schema(description = "Login password",
            example = "123456",
            requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "The password cannot be empty")
    private String password; // Password
}
