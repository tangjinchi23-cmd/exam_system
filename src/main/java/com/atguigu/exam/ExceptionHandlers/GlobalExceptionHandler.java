package com.atguigu.exam.ExceptionHandlers;

import com.atguigu.exam.common.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestController;

/*

 */
@Slf4j
@RestController
public class GlobalExceptionHandler {

    @ExceptionHandler(Exception.class)
    public Result handleException(Exception e){
        e.printStackTrace();
        log.error(e.getMessage());
        return Result.error(e.getMessage());
    }
}
