package com.atguigu.exam.entity;

import com.fasterxml.jackson.annotation.JsonCreator;

/**
 * Enumeration of question types
 */
public enum QuestionType {
    /**
     * Multiple choice question
     */
    CHOICE,
    /**
     * True/false question
     */
    JUDGE,
    /**
     * Short answer question
     */
    TEXT;

    /**
     * A custom creation method for Jackson deserialization.
     * This makes converting a string into an enum more robust and case-insensitive.
     * @param value the string value passed from the front end
     * @return the corresponding enum constant, or null if not found (or throws an exception)
     */
    @JsonCreator
    public static QuestionType fromString(String value) {
        if (value == null) {
            return null;
        }
        for (QuestionType type : QuestionType.values()) {
            if (type.name().equalsIgnoreCase(value)) {
                return type;
            }
        }
        // If a strict match is required, an exception can be thrown
        // throw new IllegalArgumentException("Unknown question type: " + value);
        return null; // Or return null and let the subsequent validation logic handle it
    }
}
