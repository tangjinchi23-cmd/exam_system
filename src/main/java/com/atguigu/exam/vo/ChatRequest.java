package com.atguigu.exam.vo;

import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * AI chat request Vo
 */
@Data
@Builder
public class ChatRequest implements Serializable {
    /**
     * Model name
     */
    private String model; // Model name

    /**
     * Message list
     */
    private List<ChatMessage> messages; // Message list

    /**
     * Whether to use streaming
     */
    private boolean stream = false; // Whether to use streaming

    /**
     * The randomness of the generated text, between 0 and 1
     */
    private double temperature = 0.3; // Temperature parameter

    /**
     * The maximum number of tokens to generate
     */
    private Integer maxTokens; // The maximum number of tokens to generate

    private static final long serialVersionUID = 1L; // Serialization version UID
}
