package com.atguigu.exam.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * AI token usage Vo
 */
@Data
public class Usage implements Serializable {
    /**
     * Number of prompt tokens
     */
    @JsonProperty("prompt_tokens")
    private int promptTokens; // Number of prompt tokens

    /**
     * Number of completion tokens
     */
    @JsonProperty("completion_tokens")
    private int completionTokens; // Number of completion tokens

    /**
     * Total number of tokens
     */
    @JsonProperty("total_tokens")
    private int totalTokens; // Total number of tokens

    private static final long serialVersionUID = 1L; // Serialization version UID
}
