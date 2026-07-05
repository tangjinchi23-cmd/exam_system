package com.atguigu.exam.vo;

import lombok.Data;

import java.util.List;

/**
 * Pagination result wrapper class
 */
@Data
public class PageResult<T> {
    /** Data list */
    private List<T> records;
    /** Total number of records */
    private long total;
    /** Current page number */
    private long current;
    /** Page size */
    private long size;
    /** Total number of pages */
    private long pages;

    /**
     * Constructor
     */
    public PageResult() {}

    /**
     * Constructor
     * @param records the data list
     * @param total the total number of records
     * @param current the current page number
     * @param size the page size
     */
    public PageResult(List<T> records, long total, long current, long size) {
        this.records = records;
        this.total = total;
        this.current = current;
        this.size = size;
        this.pages = size > 0 ? (total + size - 1) / size : 0;  // Calculate the total number of pages
    }
}
