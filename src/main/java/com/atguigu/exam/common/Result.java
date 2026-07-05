package com.atguigu.exam.common;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Unified response wrapper - standard RESTful API response format
 *
 * Design goals:
 * 1. Unify the API response format so the front end can handle it consistently
 * 2. Wrap business status codes and error messages to improve readability
 * 3. Support generics to flexibly handle different types of return data
 * 4. Provide static factory methods to simplify object creation
 * @param <T> the type of the returned data; can be any Java object
 * @author Smart Learning Platform Development Team
 * @version 1.0
 */
@Schema(description = "Unified API response result")
public class Result<T> {

    @Schema(description = "Business status code",
            example = "200",
            allowableValues = {"200", "400", "401", "403", "404", "500"})
    private Integer code;

    @Schema(description = "Response message; describes the operation result on success and the error reason on failure",
            example = "Operation successful")
    private String message;

    @Schema(description = "Response data; the actual business data content")
    private T data;

    // Manually added getter and setter methods
    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

    /**
     * Factory method for a successful response (with data)
     *
     * Use case: queries, creations, and other operations that need to return data
     *
     * Advantages of a static method:
     * - No need for the new keyword, making the code more concise
     * - The method name is semantic, improving readability
     * - Object initialization logic can be handled internally
     *
     * @param data the business data to return
     * @param <T> the data type (automatically inferred by the compiler)
     * @return a Result object wrapping the success status and data
     */
    public static <T> Result<T> success(T data) {
        Result<T> result = new Result<>();
        result.setCode(200);           // Set the success status code
        result.setMessage("Operation successful");  // Set the default success message
        result.setData(data);          // Set the returned data
        return result;
    }

    /**
     * Factory method for a successful response (with data and a custom message)
     *
     * Use case: when a custom success message is needed,
     * for example: "User created successfully", "Question saved successfully", etc.
     *
     * @param data the business data to return
     * @param message the custom success message
     * @param <T> the data type
     * @return a Result object wrapping the success status, custom message, and data
     */
    public static <T> Result<T> success(T data, String message) {
        Result<T> result = new Result<>();
        result.setCode(200);
        result.setMessage(message);    // Use the custom message
        result.setData(data);
        return result;
    }

    /**
     * Factory method for a successful response (message only, no data)
     *
     * Use case: deletions, updates, and other operations that need not return data;
     * the front end only needs to know whether the operation succeeded
     *
     * @param message the success message
     * @param <T> generic declaration (data will be null)
     * @return a Result object wrapping the success status and message (data is null)
     */
    public static <T> Result<T> success(String message) {
        Result<T> result = new Result<>();
        result.setCode(200);
        result.setMessage(message);
        // data defaults to null, indicating no returned data
        return result;
    }

    /**
     * Factory method for a failure response (using the default error code)
     *
     * Use case: general business exceptions, parameter validation failures, etc.
     * Uses the generic 500 error code to indicate an internal server error
     *
     * Exception handling best practices:
     * - Do not expose internal implementation details (such as database errors)
     * - Provide user-friendly error messages
     * - Log detailed error information for developers to analyze
     *
     * @param message the error message; should be a user-understandable description
     * @param <T> generic declaration (data is null)
     * @return a Result object wrapping the failure status and error message
     */
    public static <T> Result<T> error(String message) {
        Result<T> result = new Result<>();
        result.setCode(500);           // Default internal server error code
        result.setMessage(message);
        // data is null; usually no data is returned on error
        return result;
    }

    /**
     * Factory method for a failure response (with a custom error code)
     *
     * Use case: when a specific error code is needed,
     * for example:
     * - 400: bad request parameters
     * - 401: not logged in
     * - 403: no permission
     * - 404: resource not found
     *
     * Error code design principles:
     * - Keep consistent with HTTP status codes
     * - Error codes should carry clear business meaning
     * - The front end can handle different error codes differently
     *
     * @param code the custom error code
     * @param message the error message
     * @param <T> generic declaration
     * @return a Result object wrapping the custom error code and message
     */
    public static <T> Result<T> error(Integer code, String message) {
        Result<T> result = new Result<>();
        result.setCode(code);
        result.setMessage(message);
        return result;
    }
}
