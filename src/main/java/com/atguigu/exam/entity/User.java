package com.atguigu.exam.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * User entity - the system user information model
 *
 * MyBatis Plus teaching points:
 * 1. @TableName annotation: specifies the corresponding database table name
 * 2. @TableId annotation: marks the primary key field; AUTO means database auto-increment
 * 3. @TableField annotation: handles field mapping, especially the conversion between camelCase and snake_case
 * 4. @Data annotation: Lombok automatically generates getter/setter, toString, and other methods
 *
 * Database design:
 * - Corresponding table: users
 * - Primary key: id (auto-increment)
 * - Index: username (unique index)
 *
 * @author Smart Learning Platform Development Team
 * @version 1.0
 */
@Data  // Lombok annotation: automatically generates getter, setter, toString, equals, and hashCode methods
@TableName("users")  // MyBatis Plus annotation: specifies the corresponding database table name
@Schema(description = "User information")
public class User extends BaseEntity {

    @Schema(description = "Username, used for login",
            example = "admin")
    private String username;

    @Schema(description = "User password",
            example = "******")
    private String password;

    @Schema(description = "User's real name",
            example = "John Doe")
    @TableField("real_name")  // Explicitly specify the database field name
    private String realName;

    @Schema(description = "User role",
            example = "ADMIN",
            allowableValues = {"ADMIN", "TEACHER", "STUDENT"})
    private String role;

    @Schema(description = "User status",
            example = "ACTIVE",
            allowableValues = {"ACTIVE", "INACTIVE"})
    private String status;
}
