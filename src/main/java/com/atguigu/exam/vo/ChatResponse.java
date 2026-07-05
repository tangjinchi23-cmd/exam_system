package com.atguigu.exam.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * AI chat response Vo
 */
@Data
public class ChatResponse implements Serializable {
    /**
     * ID
     */
    private String id; // ID

    /**
     * Object type
     */
    private String object; // Object type

    /**
     * Creation time
     */
    private long created; // Creation time

    /**
     * Model name
     */
    private String model; // Model name

    /**
     * Choice list
     */
    private List<ChatChoice> choices; // Choice list

    /**
     * Token usage
     */
    private Usage usage; // Token usage

    private static final long serialVersionUID = 1L; // Serialization version UID
}
