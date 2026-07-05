package com.atguigu.exam.vo;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * AI chat message Vo
 */
@Data
@NoArgsConstructor
public class ChatMessage implements Serializable {
    /**
     * Role (system, user, assistant)
     */
    private String role; // Role

    /**
     * Message content
     */
    private String content; // Message content

    private static final long serialVersionUID = 1L; // Serialization version UID

    /**
     * Constructor
     * @param role the role
     * @param content the content
     */
    public ChatMessage(String role, String content) {
        this.role = role;
        this.content = content;
    }
}
