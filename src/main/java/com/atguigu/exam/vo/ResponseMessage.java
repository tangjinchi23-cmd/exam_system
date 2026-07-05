package com.atguigu.exam.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * AI chat response message Vo
 */
@Data
public class ResponseMessage implements Serializable {
    /**
     * Role
     */
    private String role; // Role

    /**
     * Content
     */
    private String content; // Content

    private static final long serialVersionUID = 1L; // Serialization version UID
}
