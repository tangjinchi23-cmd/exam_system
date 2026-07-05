package com.atguigu.exam.service;

import com.atguigu.exam.entity.Category;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface CategoryService extends IService<Category> {
    /**
     * Get a list of all the categories
     * @return
     */

    List<Category> findCategoryList();

    List<Category> findCategoryTree();

    void saveCategory(Category category);

    void updateCategory(Category category);

    void removeCategory(Long id);
} 