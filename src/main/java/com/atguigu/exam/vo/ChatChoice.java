package com.atguigu.exam.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * AI chat response choice Vo
 */
@Data
public class ChatChoice implements Serializable {
    /**
     * Index
     */
    private int index; // Index

    /**
     * Message
     */
    private ResponseMessage message; // Message

    /**
     * Finish reason
     */
    @JsonProperty("finish_reason")
    private String finishReason; // Finish reason

    private static final long serialVersionUID = 1L; // Serialization version UID
}
